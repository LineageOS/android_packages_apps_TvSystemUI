/*
 * Copyright (C) 2024 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.systemui.tv.media.settings;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.PreferenceViewHolder;

import com.android.systemui.tv.res.R;
import com.android.tv.twopanelsettings.slices.SliceSwitchPreference;
import com.android.tv.twopanelsettings.slices.compat.core.SliceActionImpl;

import com.google.android.material.materialswitch.MaterialSwitch;

/**
 * Slice preference for one panel settings which shows a switch/toggle in addition to the
 * capabilities of the {@link BasicSlicePreference}.
 */
public class SwitchSlicePreference extends SliceSwitchPreference implements TooltipPreference {
    private ControlWidget.TooltipConfig mTooltipConfig = new ControlWidget.TooltipConfig();

    private final ColorStateList mThumbColorStateList;
    private final ColorStateList mThumbColorStateListHovered;
    private final ColorStateList mTrackColorStateList;
    private final ColorStateList mTrackColorStateListHovered;
    private final ColorStateList mTrackDecoColorStateList;
    private final ColorStateList mTrackDecoColorStateListHovered;

    public SwitchSlicePreference(Context context, SliceActionImpl action) {
        this(context, null, action);
    }

    public SwitchSlicePreference(Context context, @Nullable AttributeSet attrs,
            SliceActionImpl action) {
        super(context, attrs, action);
        setLayoutResource(R.layout.switch_slice_pref);

        mThumbColorStateList = context.getColorStateList(R.color.thumb_tint_selector);
        mThumbColorStateListHovered =
                context.getColorStateList(R.color.thumb_tint_selector_hovered);
        mTrackColorStateList =
                context.getColorStateList(
                        com.android.tv.twopanelsettings.R.color.track_tint_selector);
        mTrackColorStateListHovered =
                context.getColorStateList(
                        com.android.tv.twopanelsettings.R.color.track_tint_selector_focused);
        mTrackDecoColorStateList =
                context.getColorStateList(
                        com.android.tv.twopanelsettings.R.color.track_decoration_tint_selector);
        mTrackDecoColorStateListHovered =
                context.getColorStateList(
                        com.android.tv.twopanelsettings.R.color
                                .track_decoration_tint_selector_focused);
    }

    @Override
    public void onBindViewHolder(@NonNull PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        SwitchControlWidget widget = (SwitchControlWidget) holder.itemView;
        widget.setEnabled(this.isEnabled());
        widget.setTooltipConfig(mTooltipConfig);
        MaterialSwitch switchView = widget.findViewById(android.R.id.switch_widget);
        switchView.setTrackTintList(mTrackColorStateList);
        switchView.setThumbTintList(mThumbColorStateList);
        switchView.setTrackDecorationTintList(mTrackDecoColorStateList);
        widget.setOnHoverListener(
                (v, event) -> {
                    if (event.getAction() == MotionEvent.ACTION_HOVER_ENTER) {
                        switchView.setTrackTintList(mTrackColorStateListHovered);
                        switchView.setThumbTintList(mThumbColorStateListHovered);
                        switchView.setTrackDecorationTintList(mTrackDecoColorStateListHovered);
                    } else if (event.getAction() == MotionEvent.ACTION_HOVER_EXIT) {
                        switchView.setTrackTintList(mTrackColorStateList);
                        switchView.setThumbTintList(mThumbColorStateList);
                        switchView.setTrackDecorationTintList(mTrackDecoColorStateList);
                    }
                    return false;
                });
    }

    /** Set tool tip related attributes. */
    @Override
    public void setTooltipConfig(ControlWidget.TooltipConfig tooltipConfig) {
        if (!this.mTooltipConfig.equals(tooltipConfig)) {
            this.mTooltipConfig = tooltipConfig;
            notifyChanged();
        }
    }

    static class SwitchControlWidget extends ControlWidget {

        public SwitchControlWidget(Context context) {
            this(context, /* attrs= */ null);
        }

        public SwitchControlWidget(Context context, @Nullable AttributeSet attrs) {
            this(context, attrs, /* defStyleAttr= */ 0);
        }

        public SwitchControlWidget(Context context, @Nullable AttributeSet attrs,
                int defStyleAttr) {
            super(context, attrs, defStyleAttr);
            View.inflate(context, R.layout.switch_control_widget, /* root= */ this);
        }
    }

}

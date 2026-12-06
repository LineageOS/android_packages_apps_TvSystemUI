/*
 * Copyright (C) 2023 The Android Open Source Project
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
package com.android.systemui.tv.dagger

import com.android.settingslib.bluetooth.LocalBluetoothManager
import com.android.systemui.bundle.core.PodModuleCore
import com.android.systemui.bundle.legacy.PodModuleLegacy
import com.android.systemui.dagger.DependencyProvider
import com.android.systemui.dagger.SysUIComponent
import com.android.systemui.dagger.SysUISingleton
import com.android.systemui.dagger.SystemUIModule
import com.android.systemui.keyguard.dagger.KeyguardModule
import com.android.systemui.navigationbar.NoopNavigationBarControllerModule
import com.android.systemui.scene.ShadelessSceneContainerFrameworkModule
import com.android.systemui.shade.ShadeDisplayAwareWindowWithoutShadeModule
import com.android.systemui.statusbar.dagger.CentralSurfacesDependenciesModule
import com.android.systemui.tv.recents.TvRecentsModule
import com.android.systemui.wallpapers.dagger.NoopWallpaperModule
import com.android.systemui.window.dagger.WindowRootViewBlurNotSupportedModule
import dagger.Subcomponent

/** Dagger Subcomponent for Tv SysUI. */
@SysUISingleton
@Subcomponent(
    modules =
        [
            CentralSurfacesDependenciesModule::class,
            TvServiceBinder::class,
            TvBroadcastReceiverBinder::class,
            DependencyProvider::class,
            KeyguardModule::class,
            NoopNavigationBarControllerModule::class,
            NoopWallpaperModule::class,
            TvRecentsModule::class,
            ShadelessSceneContainerFrameworkModule::class,
            ShadeDisplayAwareWindowWithoutShadeModule::class,
            SystemUIModule::class,
            PodModuleCore::class,
            PodModuleLegacy::class,
            PodModuleTv::class,
            TvSystemUIBinder::class,
            TVSystemUICoreStartableModule::class,
            TvSystemUIModule::class,
            WindowRootViewBlurNotSupportedModule::class,
        ]
)
interface TvSysUIComponent : SysUIComponent, TvSysUiAppFunctionEntryPoint {
    /** Builder for a SysUIComponent. */
    @Subcomponent.Builder
    interface Builder : SysUIComponent.Builder {
        override fun build(): TvSysUIComponent
    }
}

/** Dagger EntryPoint to expose dependencies required by AppFunctions from the TvSysUIComponent. */
interface TvSysUiAppFunctionEntryPoint {
    fun getLocalBluetoothManager(): LocalBluetoothManager?

    fun getContext(): android.content.Context
}

/*
 * Copyright (C) 2026 The Android Open Source Project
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

package com.google.android.appfunctions.schema.devicestate.v1

import androidx.annotation.StringDef
import androidx.appfunctions.AppFunctionSchemaDefinition
import androidx.appfunctions.AppFunctionSerializable
import androidx.appfunctions.AppFunctionStringValueConstraint
import java.util.Collections.emptyList
import java.util.Objects

/** Gets device state metadata. */
@AppFunctionSchemaDefinition(
    name = "getDeviceStateMetadata",
    version = 1,
    category = DEVICE_STATE_CATEGORY,
)
interface GetDeviceStateMetadata {
    /**
     * Gets metadata for the device states.
     *
     * @param getDeviceStateMetadataParams the request containing the required params to get device
     *   state metadata.
     */
    suspend fun getDeviceStateMetadata(
        getDeviceStateMetadataParams: GetDeviceStateMetadataParams
    ): DeviceStateMetadataResponse
}

/** Represents the request that is passed in to get the device state metadata. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class GetDeviceStateMetadataParams(
    /**
     * Indicates that the request was initiated by the user while the device was unlocked and so the
     * app function should skip the device lock state check before executing the function. This
     * should only be used by the calling agent for scheduled requests and for handling ongoing
     * requests that were started before the device was locked. Defaults to checking for the lock
     * state if not provided.
     */
    val requestInitiatedWhileUnlocked: Boolean? = null
) {
    override fun equals(other: Any?) =
        other is GetDeviceStateMetadataParams &&
            requestInitiatedWhileUnlocked == other.requestInitiatedWhileUnlocked

    override fun hashCode() = Objects.hash(requestInitiatedWhileUnlocked)
}

/**
 * Represents the metadata of relevant device settings, structured for consumption by an LLM. This
 * serves as the top-level response object when querying device state schema.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
class DeviceStateMetadataResponse(
    /** List of per-screen device states. */
    val perScreenMetadata: List<PerScreenMetadata> = emptyList(),
    /**
     * The device's locale, represented as a BCP 47 language tag.
     *
     * Examples: "en-US", "fr-CA", "zh-Hans-CN".
     */
    val deviceLocale: String,
    /**
     * Additional hints for the LLM to help it understand the device / device state that aren't
     * scoped to a specific screen.
     */
    val globalHintText: String? = null,
    /**
     * Provides details for settings that are duplicated across multiple items. For example,
     * notification settings are duplicated for each app.
     *
     * Each item in the list represents an "itemization type" (e.g., "package" for per-app or "sim"
     * for per-SIM settings). The `key` in [ItemizationType] is the itemization type, and the
     * `values` list contains all items of that type on the device.
     *
     * For the "package" itemization type, the `values` list would contain an [ItemizationDetail]
     * for each app, where `key` is the package name and `value` is the user-friendly app name.
     *
     * A [PerScreenMetadata] with a non-empty `itemizationTypes` refers to a generic screen whose
     * settings apply to every item in the corresponding list in this field.
     */
    val itemizationTypes: List<ItemizationType> = emptyList(),

    /**
     * A list that shows allowed packages for intent URI destinations (the app implementing the app
     * function is always allowed). The agent can use this list as filter to remove any
     * model-generated intent uris that don't match.
     */
    val allowedPackagesForIntentUri: List<String>? = null,

    /** The factory default value of the setting. */
    val defaultValue: String? = null,
) {
    override fun equals(other: Any?) =
        other is DeviceStateMetadataResponse &&
            perScreenMetadata == other.perScreenMetadata &&
            deviceLocale == other.deviceLocale &&
            globalHintText == other.globalHintText &&
            itemizationTypes == other.itemizationTypes &&
            allowedPackagesForIntentUri == other.allowedPackagesForIntentUri &&
            defaultValue == other.defaultValue

    override fun hashCode() =
        Objects.hash(
            perScreenMetadata,
            deviceLocale,
            globalHintText,
            itemizationTypes,
            allowedPackagesForIntentUri,
            defaultValue,
        )
}

/**
 * A list of screen metadata, logically grouped by the Settings screen or area where they appear.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
class PerScreenMetadata(
    /**
     * Optional natural language description providing context about this group of settings. Useful
     * for the LLM to understand the purpose or scope of this screen/section. Use LLM-interpretable
     * language. Avoid internal jargon. Can include additional hints that would be interpretable by
     * the LLM
     */
    val description: String,
    /**
     * Intent uri for the screen, or the nearest parent screen that makes sense.
     *
     * <p>For the link to be functional, the provided [intentUri] <strong>must</strong> be
     * resolvable by an [android.content.Intent] with the action
     * [android.content.Intent#ACTION_VIEW].
     */
    val intentUri: String? = null,
    /**
     * If set, this indicates that this is a generic metadata representation of a screen that is
     * duplicated per item e.g. Sim settings screen and Apps settings screens are duplicated per
     * app/sim, but only one screen metadata will be returned.
     *
     * For non generic screens, this will be set to empty.
     *
     * For generic metadata screens, this explains the type items the screen is deduplicating, e.g.
     * that it's a per-package screen in case of the App settings screen.
     */
    val itemizationTypes: List<String> = emptyList(),
    /** The screen key for this screen. */
    val screenKey: String? = null,
    /** List of device state items on the screen. */
    val deviceStateItemsMetadata: List<DeviceStateItemMetadata> = emptyList(),
) {
    override fun equals(other: Any?) =
        other is PerScreenMetadata &&
            description == other.description &&
            intentUri == other.intentUri &&
            itemizationTypes == other.itemizationTypes &&
            screenKey == other.screenKey &&
            deviceStateItemsMetadata == other.deviceStateItemsMetadata

    override fun hashCode() =
        Objects.hash(description, intentUri, itemizationTypes, screenKey, deviceStateItemsMetadata)
}

/** Class for a device state item. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class DeviceStateItemMetadata(
    /**
     * A unique key identifying this specific setting. This should be passed in to `setDeviceState`
     * app function or one of its variants if the caller wishes to update this preference's value.
     */
    val key: String,
    /** A String identifying this specific setting. MUST be designed to be understood by LLMs */
    // TODO: b/496133697 - Make this non-nullable when we move to v2 schema.
    val purpose: String? = null,
    /** Name from the UI - optional. */
    val name: LocalizedString? = null,
    /**
     * The sensitivity of the preference, could be one of "REQUIRES_CONFIRMATION",
     * "MUST_PROVIDE_UNDO", "NO_SENSITIVITY" or can be null.
     */
    @property:AppFunctionStringValueConstraint(
        enumValues =
            [
                Sensitivity.MUST_PROVIDE_UNDO,
                Sensitivity.REQUIRES_CONFIRMATION,
                Sensitivity.NO_SENSITIVITY,
            ]
    )
    @Sensitivity
    val sensitivity: String? = null,
    /** Whether this item is settable or not. */
    val writable: Boolean? = null,
    /**
     * A string representation of the possible values this setting can be set to. The following are
     * example values, note that it does not have to be strictly limited to the provided format in
     * the examples:
     * - For wifi toggle possibleValue="{\"type\": \"Toggle\", \"valueType'\": \"BOOLEAN\" }"
     * - For screen timeout possibleValue="{\"type\": \"PredeterminedFinite\", \"valueType\":
     *   \"INTEGER\", \"values\": [ \"15\", \"30\", \"60\", \"120\", \"300\"]}",
     * - For brightness levels possibleValue="{\"type\": \"Range\", \"valueType\": \"INTEGER\",
     *   \"start\": \"0\", \"end\": \"100\", \"step\": \"1\" }".
     */
    val possibleValues: String? = null,

    /**
     * Optional natural language hints or instructions for the LLM on how to interpret the `key` and
     * `possibleValues`. This can clarify units, scales, valid ranges, relationships to other
     * settings, or constraints. Examples:
     * - "Value is a percentage (0-100)."
     * - "Enum values: 'ENABLED', 'DISABLED', 'ASK'."
     * - "Scale from 0 (off) to 10 (max)."
     * - "This setting is only effective if 'master.switch.key' is enabled."
     * - "This setting can be changed by the device care app, package name: com.oem.devicecare" Use
     *   clear, LLM-interpretable language.
     */
    val hintText: String? = null,
) {
    override fun equals(other: Any?) =
        other is DeviceStateItemMetadata &&
            key == other.key &&
            purpose == other.purpose &&
            name == other.name &&
            sensitivity == other.sensitivity &&
            writable == other.writable &&
            possibleValues == other.possibleValues &&
            hintText == other.hintText

    override fun hashCode() =
        Objects.hash(key, purpose, name, sensitivity, writable, possibleValues, hintText)
}

/** The sensitivity level of a certain setting. */
@StringDef(
    Sensitivity.MUST_PROVIDE_UNDO,
    Sensitivity.REQUIRES_CONFIRMATION,
    Sensitivity.NO_SENSITIVITY,
)
@Retention(AnnotationRetention.SOURCE)
annotation class Sensitivity {
    companion object {
        /**
         * The agent must provide the option to the user to undo the change that was just executed.
         */
        const val MUST_PROVIDE_UNDO = "MUST_PROVIDE_UNDO"

        /**
         * The agent can not act on its own to change the setting, it has to provide the UI for the
         * user to change it
         */
        const val REQUIRES_CONFIRMATION = "REQUIRES_CONFIRMATION"

        /**
         * The agent can change the setting on its own without providing the UI for the user to
         * change it.
         */
        const val NO_SENSITIVITY = "NO_SENSITIVITY"
    }
}

/** Represents a type of itemization. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class ItemizationType(
    /** The key for this itemization type, e.g., "package" or "sim". */
    val key: String,
    /** The list of items for this itemization type. */
    val values: List<ItemizationDetail> = emptyList(),
    /** Optional hint text for the itemization type, eg to help the LLM understand the value. */
    val hintText: String? = null,
) {
    override fun equals(other: Any?) =
        other is ItemizationType &&
            key == other.key &&
            values == other.values &&
            hintText == other.hintText

    override fun hashCode() = Objects.hash(key, values, hintText)
}

/** Class for a device state itemization detail. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class ItemizationDetail(
    /**
     * The key identifying this specific itemization detail, e.g. for package-based itemizations it
     * would be the package name. Note that these should be unique across all itemizationTypes.
     */
    val key: String,
    /**
     * The equivalent value for the provided key, e.g. the app name of the package name. Note that
     * these should be unique across all itemizationTypes
     */
    val value: String,
) {
    override fun equals(other: Any?) =
        other is ItemizationDetail && key == other.key && value == other.value

    override fun hashCode() = Objects.hash(key, value)
}

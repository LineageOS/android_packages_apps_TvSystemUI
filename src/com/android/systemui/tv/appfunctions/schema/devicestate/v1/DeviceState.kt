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

import androidx.appfunctions.AppFunctionSchemaDefinition
import androidx.appfunctions.AppFunctionSerializable
import java.util.Objects

const val DEVICE_STATE_CATEGORY = "device_state"

/** Gets uncategorized device states. */
@AppFunctionSchemaDefinition(
    name = "getUncategorizedDeviceState",
    version = 1,
    category = DEVICE_STATE_CATEGORY,
)
interface GetUncategorizedDeviceState {
    /**
     * Gets uncategorized device states.
     *
     * @param getUncategorizedDeviceStateParams the request containing the required params to get
     *   the device state item.
     */
    suspend fun getUncategorizedDeviceState(
        getUncategorizedDeviceStateParams: GetUncategorizedDeviceStateParams
    ): DeviceStateResponse
}

/** Gets a particular device state. */
@AppFunctionSchemaDefinition(
    name = "getDeviceStateItem",
    version = 1,
    category = DEVICE_STATE_CATEGORY,
)
interface GetDeviceStateItem {
    /**
     * Gets a particular device state based on the provided params.
     *
     * @param getDeviceStateItemParams the request containing the required params to get the device
     *   state item.
     */
    suspend fun getDeviceStateItem(
        getDeviceStateItemParams: GetDeviceStateItemParams
    ): DeviceStateItemResponse
}

/** Gets multiple device state screens. */
@AppFunctionSchemaDefinition(
    name = "getDeviceStateScreens",
    version = 1,
    category = DEVICE_STATE_CATEGORY,
)
interface GetDeviceStateScreens {
    /**
     * Gets multiple device state screens based on the provided params.
     *
     * @param getDeviceStateScreensParams the list of params for the requested screens.
     */
    suspend fun getDeviceStateScreens(
        getDeviceStateScreensParams: List<GetDeviceStateScreenParams>
    ): List<DeviceStateScreen>
}

/** Gets multiple device state items. */
@AppFunctionSchemaDefinition(
    name = "getDeviceStateItems",
    version = 1,
    category = DEVICE_STATE_CATEGORY,
)
interface GetDeviceStateItems {
    /**
     * Gets multiple device state items based on the provided params.
     *
     * @param getDeviceStateItemsParams the list of params for the requested items.
     */
    suspend fun getDeviceStateItems(
        getDeviceStateItemsParams: List<GetDeviceStateItemParams>
    ): DeviceStateItemsResponse
}

/** Gets storage device state. */
@AppFunctionSchemaDefinition(
    name = "getStorageDeviceState",
    version = 1,
    category = DEVICE_STATE_CATEGORY,
)
interface GetStorageDeviceState {
    /**
     * Gets storage device states.
     *
     * @param getStorageDeviceStateParams the request containing the required params to get the
     *   device state item.
     */
    suspend fun getStorageDeviceState(
        getStorageDeviceStateParams: GetStorageDeviceStateParams
    ): DeviceStateResponse
}

/** Gets battery device state. */
@AppFunctionSchemaDefinition(
    name = "getBatteryDeviceState",
    version = 1,
    category = DEVICE_STATE_CATEGORY,
)
interface GetBatteryDeviceState {
    /**
     * Gets battery device states.
     *
     * @param getBatteryDeviceStateParams the request containing the required params to get the
     *   device state item.
     */
    suspend fun getBatteryDeviceState(
        getBatteryDeviceStateParams: GetBatteryDeviceStateParams
    ): DeviceStateResponse
}

/** Gets mobile data usage device state. */
@AppFunctionSchemaDefinition(
    name = "getMobileDataUsageDeviceState",
    version = 1,
    category = DEVICE_STATE_CATEGORY,
)
interface GetMobileDataUsageDeviceState {
    /**
     * Gets mobile data suage device states.
     *
     * @param getMobileDataUsageDeviceStateParams the request containing the required params to get
     *   the device state item.
     */
    suspend fun getMobileDataUsageDeviceState(
        getMobileDataUsageDeviceStateParams: GetMobileDataUsageDeviceStateParams
    ): DeviceStateResponse
}

/** Gets permissions device state. */
@AppFunctionSchemaDefinition(
    name = "getPermissionsDeviceState",
    version = 1,
    category = DEVICE_STATE_CATEGORY,
)
interface GetPermissionsDeviceState {
    /**
     * Gets permissions device states.
     *
     * @param getPermissionsDeviceStateParams the request containing the required params to get the
     *   device state item.
     */
    suspend fun getPermissionsDeviceState(
        getPermissionsDeviceStateParams: GetPermissionsDeviceStateParams
    ): DeviceStateResponse
}

/** Gets notifications device state. */
@AppFunctionSchemaDefinition(
    name = "getNotificationsDeviceState",
    version = 1,
    category = DEVICE_STATE_CATEGORY,
)
interface GetNotificationsDeviceState {
    /**
     * Gets notifications device states.
     *
     * @param getNotificationsDeviceStateParams the request containing the required params to get
     *   the device state item.
     */
    suspend fun getNotificationsDeviceState(
        getNotificationsDeviceStateParams: GetNotificationsDeviceStateParams
    ): DeviceStateResponse
}

/** Gets wellbeing device state. */
@AppFunctionSchemaDefinition(
    name = "getWellbeingDeviceState",
    version = 1,
    category = DEVICE_STATE_CATEGORY,
)
interface GetWellbeingDeviceState {
    /**
     * Gets wellbeing device states.
     *
     * @param getWellbeingDeviceStateParams the request containing the required params to get the
     *   device state item.
     */
    suspend fun getWellbeingDeviceState(
        getWellbeingDeviceStateParams: GetWellbeingDeviceStateParams
    ): DeviceStateResponse
}

/** Gets apps device states. */
@AppFunctionSchemaDefinition(
    name = "getAppsDeviceState",
    version = 1,
    category = DEVICE_STATE_CATEGORY,
)
interface GetAppsDeviceState {
    /**
     * Gets apps device states.
     *
     * @param getAppsDeviceStateParams the request containing the required params to get the device
     *   state item.
     */
    suspend fun getAppsDeviceState(
        getAppsDeviceStateParams: GetAppsDeviceStateParams
    ): DeviceStateResponse
}

/** Represents the request that is passed in to get a certain device state. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class GetUncategorizedDeviceStateParams(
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
        other is GetUncategorizedDeviceStateParams &&
            requestInitiatedWhileUnlocked == other.requestInitiatedWhileUnlocked

    override fun hashCode() = Objects.hash(requestInitiatedWhileUnlocked)
}

/** Represents the request that is passed in to get a certain device state. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class GetStorageDeviceStateParams(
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
        other is GetStorageDeviceStateParams &&
            requestInitiatedWhileUnlocked == other.requestInitiatedWhileUnlocked

    override fun hashCode() = Objects.hash(requestInitiatedWhileUnlocked)
}

/** Represents the request that is passed in to get a certain device state. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class GetBatteryDeviceStateParams(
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
        other is GetBatteryDeviceStateParams &&
            requestInitiatedWhileUnlocked == other.requestInitiatedWhileUnlocked

    override fun hashCode() = Objects.hash(requestInitiatedWhileUnlocked)
}

/** Represents the request that is passed in to get a certain device state. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class GetMobileDataUsageDeviceStateParams(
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
        other is GetMobileDataUsageDeviceStateParams &&
            requestInitiatedWhileUnlocked == other.requestInitiatedWhileUnlocked

    override fun hashCode() = Objects.hash(requestInitiatedWhileUnlocked)
}

/** Represents the request that is passed in to get a certain device state. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class GetPermissionsDeviceStateParams(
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
        other is GetPermissionsDeviceStateParams &&
            requestInitiatedWhileUnlocked == other.requestInitiatedWhileUnlocked

    override fun hashCode() = Objects.hash(requestInitiatedWhileUnlocked)
}

/** Represents the request that is passed in to get a certain device state. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class GetNotificationsDeviceStateParams(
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
        other is GetNotificationsDeviceStateParams &&
            requestInitiatedWhileUnlocked == other.requestInitiatedWhileUnlocked

    override fun hashCode() = Objects.hash(requestInitiatedWhileUnlocked)
}

/** Represents the request that is passed in to get a certain device state. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class GetWellbeingDeviceStateParams(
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
        other is GetWellbeingDeviceStateParams &&
            requestInitiatedWhileUnlocked == other.requestInitiatedWhileUnlocked

    override fun hashCode() = Objects.hash(requestInitiatedWhileUnlocked)
}

/** Represents the request that is passed in to get a certain device state. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class GetAppsDeviceStateParams(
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
        other is GetAppsDeviceStateParams &&
            requestInitiatedWhileUnlocked == other.requestInitiatedWhileUnlocked

    override fun hashCode() = Objects.hash(requestInitiatedWhileUnlocked)
}

/** Represents the request that is passed in to get a certain device state. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class GetDeviceStateItemParams(
    /** The unique identifier of the setting to read. */
    val key: String,
    /** A list of itemization keys required to identify an itemized preference . */
    val itemizationKeys: List<String> = emptyList(),
) {
    override fun equals(other: Any?) =
        other is GetDeviceStateItemParams &&
            key == other.key &&
            itemizationKeys == other.itemizationKeys

    override fun hashCode() = Objects.hash(key, itemizationKeys)
}

/** Represents the request that is passed in to get a certain device state screen. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class GetDeviceStateScreenParams(
    /**
     * The unique identifier of the screen to read. (ie screenKey as returned by
     * getDeviceStateMetadata)
     */
    val screenKey: String
) {
    override fun equals(other: Any?) =
        other is GetDeviceStateScreenParams && screenKey == other.screenKey

    override fun hashCode() = Objects.hash(screenKey)
}

/**
 * Represents the overall state of relevant device settings, structured for consumption by an LLM.
 * This serves as the top-level response object when querying device state.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
class DeviceStateResponse(
    /** List of per-screen device states. */
    val perScreenDeviceStates: List<PerScreenDeviceStates> = emptyList(),
    /**
     * The device's locale, represented as a BCP 47 language tag.
     *
     * Examples: "en-US", "fr-CA", "zh-Hans-CN".
     */
    val deviceLocale: String,
    // Additional hints for the LLM to help it understand the device / device state that aren't
    // scoped
    // to a specific screen.
    val globalHintText: String? = null,
) {
    override fun equals(other: Any?) =
        other is DeviceStateResponse &&
            perScreenDeviceStates == other.perScreenDeviceStates &&
            deviceLocale == other.deviceLocale &&
            globalHintText == other.globalHintText

    override fun hashCode() = Objects.hash(perScreenDeviceStates, deviceLocale, globalHintText)
}

/** A list of device states, logically grouped by the Settings screen or area where they appear. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class PerScreenDeviceStates(
    /**
     * Optional natural language description providing context about this group of settings. Useful
     * for the LLM to understand the purpose or scope of this screen/section. Use LLM-interpretable
     * language. Avoid internal jargon. Can include additional hints that would be interpretable by
     * the LLM
     */
    val description: String,
    /**
     * Intent uri for the screen, or the nearest parent screen that makes sense. This can contain
     * "{packageName}" as a placeholder for the relevant package name for the agent to populate.
     *
     * Example:
     * intent:#Intent;action=android.settings.APP_NOTIFICATION_SETTINGS;S.android.provider.extra.APP_PACKAGE={packageName};end
     */
    val intentUri: String? = null,
    /** List of device state items on the screen. */
    val deviceStateItems: List<DeviceStateItem> = emptyList(),
) {
    override fun equals(other: Any?) =
        other is PerScreenDeviceStates &&
            description == other.description &&
            intentUri == other.intentUri &&
            deviceStateItems == other.deviceStateItems

    override fun hashCode() = Objects.hash(description, intentUri, deviceStateItems)
}

/** Represents a device state screen with its description and intent URI. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class DeviceStateScreen(
    /**
     * Optional natural language description providing context about this group of settings. Useful
     * for the LLM to understand the purpose or scope of this screen/section. Use LLM-interpretable
     * language. Avoid internal jargon. Can include additional hints that would be interpretable by
     * the LLM
     */
    val description: String,
    /**
     * Intent uri for the screen, or the nearest parent screen that makes sense. This can contain
     * "{packageName}" as a placeholder for the relevant package name for the agent to populate.
     *
     * Example:
     * intent:#Intent;action=android.settings.APP_NOTIFICATION_SETTINGS;S.android.provider.extra.APP_PACKAGE={packageName};end
     */
    val intentUri: String? = null,
    /** The unique identifier of the screen. */
    val screenKey: String,
) {
    override fun equals(other: Any?) =
        other is DeviceStateScreen &&
            description == other.description &&
            intentUri == other.intentUri &&
            screenKey == other.screenKey

    override fun hashCode() = Objects.hash(description, intentUri, screenKey)
}

/** Represents a single device state item, structured for consumption by an LLM. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class DeviceStateItemResponse(
    /** The device state item. */
    val deviceStateItem: DeviceStateItem
) {
    override fun equals(other: Any?) =
        other is DeviceStateItemResponse && deviceStateItem == other.deviceStateItem

    override fun hashCode() = Objects.hash(deviceStateItem)
}

/** Represents the response that is passed in to get multiple device states. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class DeviceStateItemsResponse(
    /** List of device state items. */
    val deviceStateItems: List<DeviceStateItem> = emptyList()
) {
    override fun equals(other: Any?) =
        other is DeviceStateItemsResponse && deviceStateItems == other.deviceStateItems

    override fun hashCode() = Objects.hash(deviceStateItems)
}

/** Class for a device state item. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class DeviceStateItem(
    /**
     * A String uniquely identifying this specific setting that matches with the key in the metadata
     * response.
     */
    val key: String? = null,
    /**
     * A String identifying what this specific setting does. MUST be designed to be understood by
     * LLMs
     */
    // TODO: b/496133697 - Make this non-nullable when we move to v2 schema.
    val purpose: String? = null,
    /**
     * The human-readable name or label for this setting as it appears *exactly* in the Settings UI,
     * localized according to `deviceStateLocale`. Example: "Wi-Fi", "Brightness level", "Show
     * notifications". Optional: Might not always be available or easily scrapable. Primarily useful
     * for display verification or showing back to the user, less critical for LLM logic than the
     * `purpose`. Assumes `LocalizedString` handles the actual localized text.
     */
    val name: LocalizedString? = null,
    /**
     * This JSON string serves as a direct pass-through to LLM It is intended only for consumption
     * by the LLM, and developers are not expected to parse it manually. This is optional - we don't
     * necessarily have the value but we still want to let Gemini know the item exists so it can
     * point the user towards the relevant screen
     */
    val jsonValue: String? = null,
    /** The last time this setting was retrieved real time (not from the cache). */
    val lastUpdatedEpochMillis: Long? = null,
    /**
     * Optional natural language hints or instructions for the LLM on how to interpret the
     * preference and its`jsonValue`. This can clarify units, scales, valid ranges, relationships to
     * other settings, or constraints. Examples:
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
        other is DeviceStateItem &&
            key == other.key &&
            purpose == other.purpose &&
            name == other.name &&
            jsonValue == other.jsonValue &&
            lastUpdatedEpochMillis == other.lastUpdatedEpochMillis &&
            hintText == other.hintText

    override fun hashCode() =
        Objects.hash(key, purpose, name, jsonValue, lastUpdatedEpochMillis, hintText)
}

/** Class for a localized string. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class LocalizedString(
    /** English version of the string. */
    val english: String,
    /** Localized version of the string. */
    val localized: String? = null,
) {
    override fun equals(other: Any?) =
        other is LocalizedString && english == other.english && localized == other.localized

    override fun hashCode() = Objects.hash(english, localized)
}

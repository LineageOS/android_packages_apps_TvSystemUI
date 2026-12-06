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

package com.android.systemui.tv.appfunctions

import android.content.Context
import android.media.MediaRoute2Info
import android.media.RoutingChangeInfo
import android.util.Log
import androidx.appfunctions.AppFunctionSerializable
import com.android.settingslib.media.InfoMediaManager
import com.android.settingslib.media.LocalMediaManager
import com.android.settingslib.media.MediaDevice
import com.android.systemui.SystemUIAppComponentFactoryBase
import com.android.systemui.tv.dagger.TvSysUIComponent
import com.android.systemui.tv.media.MediaOutputUtil
import com.android.systemui.tv.res.R
import com.google.android.appfunctions.schema.devicestate.v1.DeviceStateItem
import com.google.android.appfunctions.schema.devicestate.v1.DeviceStateItemMetadata as V1DeviceStateItemMetadata
import com.google.android.appfunctions.schema.devicestate.v1.DeviceStateItemsResponse
import com.google.android.appfunctions.schema.devicestate.v1.DeviceStateMetadataResponse
import com.google.android.appfunctions.schema.devicestate.v1.GetDeviceStateItemParams
import com.google.android.appfunctions.schema.devicestate.v1.GetDeviceStateMetadataParams
import com.google.android.appfunctions.schema.devicestate.v1.LocalizedString
import com.google.android.appfunctions.schema.devicestate.v1.PerScreenMetadata
import com.google.android.appfunctions.schema.devicestate.v1.SetDeviceStateItemParams
import com.google.android.appfunctions.schema.devicestate.v1.SetDeviceStateItemResponse as V1SetDeviceStateItemResponse
import java.util.Locale
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONArray
import org.json.JSONObject

class TvSystemUIAppFunctions() {
    private val TAG = "TvSystemUIAppFunctions"
    private val DEBUG = false

    private fun getEntryPoint(): TvSysUIComponent {
        return SystemUIAppComponentFactoryBase.systemUIInitializer?.sysUIComponent
            as? TvSysUIComponent ?: throw IllegalStateException("TvSysUIComponent not found")
    }

    private fun getContext(): Context = getEntryPoint().getContext()

    private fun getLocalMediaManager(): LocalMediaManager {
        val entryPoint = getEntryPoint()
        val context = entryPoint.getContext()
        val localBluetoothManager = entryPoint.getLocalBluetoothManager()
        val mInfoMediaManager =
            InfoMediaManager.createInstance(
                context,
                context.packageName,
                null,
                localBluetoothManager,
                null,
            )
        return LocalMediaManager(
            context,
            localBluetoothManager,
            mInfoMediaManager,
            context.packageName,
        )
    }

    // Key definitions for Audio Control
    private val KEY_AUDIO_OUTPUT_DEVICES = "google.audio.output_devices"
    private val KEY_AUDIO_OUTPUT_DEVICE_CURRENT = "google.audio.output_device.current"

    suspend fun getDeviceStateMetadata(
        getDeviceStateMetadataParams: GetDeviceStateMetadataParams
    ): DeviceStateMetadataResponse {
        if (DEBUG) {
            Log.d(TAG, "getDeviceStateMetadata called")
        }
        val context = getContext()
        val metadataList = mutableListOf<V1DeviceStateItemMetadata>()

        // Metadata for listing audio output devices
        metadataList.add(
            V1DeviceStateItemMetadata(
                key = KEY_AUDIO_OUTPUT_DEVICES,
                name =
                    LocalizedString(
                        english = "Available Audio Output Devices",
                        localized = context.getString(R.string.available_audio_output_devices),
                    ),
                purpose =
                    "Returns a list of all hardware audio outputs. Use the 'id' field from " +
                        "this list when calling KEY_AUDIO_OUTPUT_DEVICE_CURRENT.",
                possibleValues =
                    """{"type": "array", "items": { "type": "object", """ +
                        """"properties": { "id": { "type": "string" }, """ +
                        """"label": { "type": "string" }, "type": { "type": "string" }, """ +
                        """"connected": { "type": "boolean" }, """ +
                        """"selected": { "type" : "boolean" } }, """ +
                        """"required": ["id"] }}""",
                writable = false,
            )
        )

        // Metadata for the current audio output device
        metadataList.add(
            V1DeviceStateItemMetadata(
                key = KEY_AUDIO_OUTPUT_DEVICE_CURRENT,
                name =
                    LocalizedString(
                        english = "Current Audio Output Device",
                        localized = context.getString(R.string.current_audio_output_device),
                    ),
                purpose =
                    "The 'id' of the active audio output. Matches an 'id' from " +
                        "KEY_AUDIO_OUTPUT_DEVICES.",
                possibleValues =
                    """{"type": "string", "description": "Must be a valid ID string """ +
                        """from the output devices list."}""",
                writable = true,
            )
        )

        val perScreen =
            PerScreenMetadata(
                description = "Audio Settings",
                deviceStateItemsMetadata = metadataList,
            )

        return DeviceStateMetadataResponse(
            deviceLocale = Locale.getDefault().toLanguageTag(),
            perScreenMetadata = listOf(perScreen),
        )
    }

    suspend fun getDeviceStateItems(
        getDeviceStateItemsParams: List<GetDeviceStateItemParams>
    ): DeviceStateItemsResponse {
        if (DEBUG) {
            Log.d(
                TAG,
                "getDeviceStateItems called with keys: ${getDeviceStateItemsParams.map { it.key }}",
            )
        }
        val responses = mutableListOf<DeviceStateItem>()

        for (param in getDeviceStateItemsParams) {
            val key = param.key
            val item =
                when (key) {
                    KEY_AUDIO_OUTPUT_DEVICES -> {
                        DeviceStateItem(key = key, jsonValue = getAudioOutputDevices())
                    }

                    KEY_AUDIO_OUTPUT_DEVICE_CURRENT -> {
                        DeviceStateItem(key = key, jsonValue = getCurrentAudioOutputDevice())
                    }

                    else -> {
                        DeviceStateItem(key = key, jsonValue = "Unknown key")
                    }
                }
            responses.add(item)
        }
        return DeviceStateItemsResponse(deviceStateItems = responses)
    }

    suspend fun setDeviceStateItem(
        setDeviceStateItemParams: SetDeviceStateItemParams
    ): V1SetDeviceStateItemResponse {
        val key = setDeviceStateItemParams.key
        val value = setDeviceStateItemParams.value
        if (DEBUG) {
            Log.d(TAG, "setDeviceStateItem called with key: $key, value: $value")
        }
        return when (key) {
            KEY_AUDIO_OUTPUT_DEVICE_CURRENT -> {
                val result = setAudioOutputDevice(value)
                V1SetDeviceStateItemResponse(
                    isSuccessful = result.isSuccessful,
                    currentValue = result.currentValue,
                    failureReason = result.failureReason,
                )
            }

            else -> {
                V1SetDeviceStateItemResponse(
                    isSuccessful = false,
                    currentValue = "",
                    failureReason = "Unknown key",
                )
            }
        }
    }

    /** Get the metadata for all device state items. */
    suspend fun getDeviceStateMetadata(): DeviceMetadataResponse {
        if (DEBUG) {
            Log.d(TAG, "getDeviceStateMetadata called")
        }
        val context = getContext()
        val metadataList = mutableListOf<DeviceStateItemMetadata>()

        // Metadata for listing audio output devices
        metadataList.add(
            DeviceStateItemMetadata(
                key = KEY_AUDIO_OUTPUT_DEVICES,
                localizedName = context.getString(R.string.available_audio_output_devices),
                description =
                    "Returns a list of all hardware audio outputs. Use the 'id' field from " +
                        "this list when calling KEY_AUDIO_OUTPUT_DEVICE_CURRENT.",
                possibleValues =
                    """{"type": "array", "items": { "type": "object", """ +
                        """"properties": { "id": { "type": "string" }, """ +
                        """"label": { "type": "string" }, """ +
                        """"type": { "type": "string" }, """ +
                        """"connected": { "type": "boolean" }, """ +
                        """"selected": { "type" : "boolean" } }, """ +
                        """"required": ["id"] }}""",
                writable = false,
                isDeviceContext = true,
            )
        )

        // Metadata for the current audio output device
        metadataList.add(
            DeviceStateItemMetadata(
                key = KEY_AUDIO_OUTPUT_DEVICE_CURRENT,
                localizedName = context.getString(R.string.current_audio_output_device),
                description =
                    "The 'id' of the active audio output. Matches an 'id' from " +
                        "KEY_AUDIO_OUTPUT_DEVICES.",
                possibleValues =
                    """{"type": "string", "description": "Must be a valid ID string from """ +
                        """the output devices list."}""",
                writable = true,
                isDeviceContext = true,
            )
        )

        return DeviceMetadataResponse(
            deviceLocale = Locale.getDefault().toLanguageTag(),
            deviceStateMetadata = metadataList,
        )
    }

    /** Get device state items by their keys. */
    suspend fun getDeviceState(keys: List<String>): GetDeviceStateResponse {
        if (DEBUG) {
            Log.d(TAG, "getDeviceState called with keys: $keys")
        }
        val responses = mutableListOf<GetDeviceStateItemResponse>()

        for (key in keys) {
            val response =
                when (key) {
                    KEY_AUDIO_OUTPUT_DEVICES -> {
                        GetDeviceStateItemResponse(key = key, value = getAudioOutputDevices())
                    }

                    KEY_AUDIO_OUTPUT_DEVICE_CURRENT -> {
                        GetDeviceStateItemResponse(key = key, value = getCurrentAudioOutputDevice())
                    }

                    else -> {
                        GetDeviceStateItemResponse(
                            key = key,
                            value = "Unknown key",
                            deviceMetadata = null,
                        )
                    }
                }
            responses.add(response)
        }
        return GetDeviceStateResponse(responses = responses)
    }

    /** Set a single device state item by its key. */
    suspend fun setDeviceState(key: String, value: String): SetDeviceStateItemResponse {
        if (DEBUG) {
            Log.d(TAG, "setDeviceState called with key: $key, value: $value")
        }
        return when (key) {
            KEY_AUDIO_OUTPUT_DEVICE_CURRENT -> {
                val result = setAudioOutputDevice(value)
                SetDeviceStateItemResponse(
                    isSuccessful = result.isSuccessful,
                    currentValue = result.currentValue,
                    failureReason = result.failureReason,
                )
            }

            else -> {
                SetDeviceStateItemResponse(
                    isSuccessful = false,
                    currentValue = "",
                    failureReason = "Unknown key",
                )
            }
        }
    }

    private data class SetDeviceStateResult(
        val isSuccessful: Boolean,
        val currentValue: String,
        val failureReason: String? = null,
    )

    private suspend fun getAudioOutputDevices(): String {
        val devices = waitForDeviceListUpdate()
        val deviceArray = JSONArray()
        for (device in devices) {
            val deviceObject = JSONObject()
            deviceObject.put("label", device.name)
            if (!device.isConnected && device.routeType == MediaRoute2Info.TYPE_UNKNOWN) {
                deviceObject.put(
                    "type",
                    MediaOutputUtil.routeTypeToString(MediaRoute2Info.TYPE_BLUETOOTH_A2DP),
                )
            } else {
                deviceObject.put("type", MediaOutputUtil.routeTypeToString(device.routeType))
            }
            deviceObject.put("connected", device.isConnected)
            deviceObject.put("selected", device.isSelected)
            deviceObject.put("id", device.id)
            deviceArray.put(deviceObject)
        }
        if (DEBUG) {
            val jsonString = deviceArray.toString(4)
            Log.d(TAG, "getDeviceState output devices json: $jsonString")
        }
        return deviceArray.toString()
    }

    private suspend fun getCurrentAudioOutputDevice(): String {
        val currentlySelected = waitForDeviceListUpdate().find { it.isSelected }
        return if (currentlySelected == null) {
            "No device selected"
        } else {
            currentlySelected.name
        }
    }

    private suspend fun setAudioOutputDevice(value: String): SetDeviceStateResult {
        val localMediaManager = getLocalMediaManager()
        val devices = waitForDeviceListUpdate(localMediaManager)

        val currentConnectedMediaDevice = devices.find { it.isSelected }
        val mediaDevice = devices.find { it.id == value }
        if (DEBUG) {
            Log.d(
                TAG,
                "currentConnectedMediaDevice: ${currentConnectedMediaDevice?.id}, " +
                    "new mediaDevice: ${mediaDevice?.id}",
            )
        }

        if (mediaDevice == null) {
            return SetDeviceStateResult(
                isSuccessful = false,
                currentValue = value,
                failureReason = "Device not found",
            )
        }

        var isAnyDeviceTransferring = false
        for (device in devices) {
            if (device.state == LocalMediaManager.MediaDeviceState.STATE_CONNECTING) {
                isAnyDeviceTransferring = true
                break
            }
        }
        if (isAnyDeviceTransferring) {
            return SetDeviceStateResult(
                isSuccessful = false,
                currentValue = currentConnectedMediaDevice?.name ?: "",
                failureReason = "A transfer is in progress and should not be interrupted.",
            )
        }

        if (mediaDevice.id == currentConnectedMediaDevice?.id) {
            return SetDeviceStateResult(
                isSuccessful = false,
                currentValue = currentConnectedMediaDevice.name,
                failureReason = "The device is already the active one.",
            )
        }

        val success =
            localMediaManager.connectDevice(
                mediaDevice,
                RoutingChangeInfo(RoutingChangeInfo.ENTRY_POINT_TV_OUTPUT_SWITCHER, false),
            )

        return SetDeviceStateResult(isSuccessful = success, currentValue = mediaDevice.id ?: "")
    }

    suspend fun waitForDeviceListUpdate(
        localMediaManager: LocalMediaManager = getLocalMediaManager()
    ): List<MediaDevice> {
        return suspendCancellableCoroutine { continuation ->
            val callback =
                object : LocalMediaManager.DeviceCallback {
                    override fun onDeviceListUpdate(devices: List<MediaDevice>) {
                        Log.d(TAG, "onDeviceListUpdate, ${devices.size} items: $devices")
                        localMediaManager.unregisterCallback(this)
                        localMediaManager.stopScan()
                        continuation.resume(
                            devices,
                            {
                                localMediaManager.unregisterCallback(this)
                                localMediaManager.stopScan()
                            },
                        )
                    }
                }
            localMediaManager.registerCallback(callback)
            localMediaManager.startScan()
        }
    }
}

/** Metadata for a single device state item. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class DeviceStateItemMetadata(
    /** The unique key for this item. */
    val key: String,
    /** The name of the item localized to the device's current locale. */
    val localizedName: String,
    /** A description of the item. */
    val description: String,
    /** A string representation of the possible values this item can take. */
    val possibleValues: String,
    /** List of keys of other items this item depends on. */
    val dependencies: List<String> = emptyList(),
    /** Natural language description of the dependencies. */
    val dependencyDescription: String? = null,
    /** Optional hints for an LLM on how to use this item. */
    val hintText: String? = null,
    /** Whether this item can be changed. */
    val writable: Boolean = true,
    /** Whether this item represents device context. */
    val isDeviceContext: Boolean = false,
)

/** Response containing metadata for all device items. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class DeviceMetadataResponse(
    /** The device's current locale. */
    val deviceLocale: String,
    /** List of metadata for all available device state items. */
    val deviceStateMetadata: List<DeviceStateItemMetadata>,
)

/** Response for a get device state operation. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class GetDeviceStateItemResponse(
    /** The key of the item. */
    val key: String,
    /** The current value of the item. */
    val value: String,
    /** Optional metadata for the item. */
    val deviceMetadata: DeviceStateItemMetadata? = null,
)

/** Response for a batch get device state operation. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class GetDeviceStateResponse(
    /** List of individual item responses. */
    val responses: List<GetDeviceStateItemResponse>
)

/** Response for a set device state operation. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class SetDeviceStateItemResponse(
    /** Whether the operation was successful. */
    val isSuccessful: Boolean,
    /** The current value of the item after the operation. */
    val currentValue: String,
    /** The reason for failure, if any. */
    val failureReason: String? = null,
)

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

import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunction
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import com.google.android.appfunctions.schema.devicestate.v1.DeviceStateItemsResponse
import com.google.android.appfunctions.schema.devicestate.v1.DeviceStateMetadataResponse
import com.google.android.appfunctions.schema.devicestate.v1.GetDeviceStateItemParams
import com.google.android.appfunctions.schema.devicestate.v1.GetDeviceStateItems
import com.google.android.appfunctions.schema.devicestate.v1.GetDeviceStateMetadataParams
import com.google.android.appfunctions.schema.devicestate.v1.SetDeviceStateItem
import com.google.android.appfunctions.schema.devicestate.v1.SetDeviceStateItemParams
import com.google.android.appfunctions.schema.devicestate.v1.SetDeviceStateItemResponse as V1SetDeviceStateItemResponse

@RequiresApi(36)
@AppFunctionServiceEntryPoint(
    serviceName = "TvSystemUIAppFunctionServiceGenerated",
    appFunctionXmlFileName = "tv_system_ui_app_function_service",
)
abstract class TvSystemUIAppFunctionService :
    AppFunctionService(), GetDeviceStateItems, SetDeviceStateItem {

    private var functions = TvSystemUIAppFunctions()

    /** Gets metadata. */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun getDeviceStateMetadataWithParams(
        getDeviceStateMetadataParams: GetDeviceStateMetadataParams
    ): DeviceStateMetadataResponse {
        return functions.getDeviceStateMetadata(getDeviceStateMetadataParams)
    }

    /** Gets multiple device state items. */
    @AppFunction(isDescribedByKDoc = true)
    override suspend fun getDeviceStateItems(
        getDeviceStateItemsParams: List<GetDeviceStateItemParams>
    ): DeviceStateItemsResponse {
        return functions.getDeviceStateItems(getDeviceStateItemsParams)
    }

    /** setDeviceState sets the device's state given a specified key and its corresponding value. */
    @AppFunction(isDescribedByKDoc = true)
    override suspend fun setDeviceStateItem(
        setDeviceStateItemParams: SetDeviceStateItemParams
    ): V1SetDeviceStateItemResponse {
        return functions.setDeviceStateItem(setDeviceStateItemParams)
    }

    /** Get the metadata for all device state items. */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun getDeviceStateMetadata(): DeviceMetadataResponse {
        return functions.getDeviceStateMetadata()
    }

    /** Get device state items by their keys. */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun getDeviceState(keys: List<String>): GetDeviceStateResponse {
        return functions.getDeviceState(keys)
    }

    /** Set a single device state item by its key. */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun setDeviceState(key: String, value: String): SetDeviceStateItemResponse {
        return functions.setDeviceState(key, value)
    }
}

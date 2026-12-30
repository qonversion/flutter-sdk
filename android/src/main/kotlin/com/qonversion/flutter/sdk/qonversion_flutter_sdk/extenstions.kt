package com.qonversion.flutter.sdk.qonversion_flutter_sdk

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import io.flutter.plugin.common.MethodChannel
import io.qonversion.sandwich.ResultListener
import io.qonversion.sandwich.SandwichError

internal fun MethodChannel.Result.toResultListener(): ResultListener {
    return object : ResultListener {
        override fun onError(error: SandwichError) {
            sandwichError(error)
        }

        override fun onSuccess(data: Map<String, Any?>) {
            success(data)
        }
    }
}

internal fun MethodChannel.Result.toJsonResultListener(): ResultListener =
    jsonResultListener(serializeNulls = false)

// Remote Config payloads are user-defined JSON. A null member is different from an absent key.
internal fun MethodChannel.Result.toRemoteConfigResultListener(): ResultListener =
    jsonResultListener(serializeNulls = true)

private fun MethodChannel.Result.jsonResultListener(serializeNulls: Boolean): ResultListener {
    return object : ResultListener {
        override fun onError(error: SandwichError) {
            sandwichError(error)
        }

        override fun onSuccess(data: Map<String, Any?>) {
            val gson = if (serializeNulls) GsonBuilder().serializeNulls().create() else Gson()
            success(gson.toJson(data))
        }
    }
}

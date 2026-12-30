package com.qonversion.flutter.sdk.qonversion_flutter_sdk

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import io.flutter.plugin.common.MethodChannel
import io.qonversion.sandwich.SandwichError
import org.junit.Assert.*
import org.junit.Test

class RemoteConfigResultTest {
    private class Result : MethodChannel.Result {
        val successes = mutableListOf<JsonObject>()
        val errors = mutableListOf<List<Any?>>()

        override fun success(result: Any?) {
            successes.add(JsonParser.parseString(result as String).asJsonObject)
        }

        override fun error(code: String, message: String?, details: Any?) {
            errors.add(listOf(code, message, details))
        }

        override fun notImplemented() = throw AssertionError("Unexpected method")
    }

    private val config = mapOf("payload" to mapOf(
        "nullable" to null,
        "nested" to listOf(null, mapOf("value" to null, "literal" to "null"), false)
    ))

    private fun assertPayload(config: JsonObject) {
        val payload = config.getAsJsonObject("payload")
        assertTrue(payload.has("nullable"))
        assertTrue(payload["nullable"].isJsonNull)
        assertFalse(payload.has("absent"))
        val nested = payload.getAsJsonArray("nested")
        assertEquals(3, nested.size())
        assertTrue(nested[0].isJsonNull)
        assertTrue(nested[1].asJsonObject["value"].isJsonNull)
        assertEquals("null", nested[1].asJsonObject["literal"].asString)
        assertFalse(nested[2].asBoolean)
    }

    @Test
    fun singleConfigKeepsNullMembers() {
        val result = Result()
        result.toRemoteConfigResultListener().onSuccess(config)
        assertPayload(result.successes.single())
    }

    @Test
    fun configListKeepsNullMembersAndEmptyObjects() {
        val result = Result()
        val empty = mapOf("payload" to emptyMap<String, Any>())
        result.toRemoteConfigResultListener().onSuccess(mapOf("remoteConfigs" to listOf(config, empty)))
        val configs = result.successes.single().getAsJsonArray("remoteConfigs")
        assertEquals(2, configs.size())
        assertPayload(configs[0].asJsonObject)
        assertEquals(0, configs[1].asJsonObject.getAsJsonObject("payload").size())
    }

    @Test
    fun remoteConfigForwardsSandwichErrorsOnce() {
        val result = Result()
        result.toRemoteConfigResultListener().onError(SandwichError("code", "description", "details"))
        assertEquals(listOf("code", "description", "details"), result.errors.single())
        assertTrue(result.successes.isEmpty())
    }

    @Test
    fun otherJsonResultsStillOmitNullMembers() {
        val result = Result()
        result.toJsonResultListener().onSuccess(mapOf("nullable" to null, "flag" to false))
        val data = result.successes.single()
        assertFalse(data.has("nullable"))
        assertFalse(data["flag"].asBoolean)
    }
}

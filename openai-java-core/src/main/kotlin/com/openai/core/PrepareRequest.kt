@file:JvmName("PrepareRequest")

package com.openai.core

import com.openai.azure.addPathSegmentsForAzure
import com.openai.azure.replaceBearerTokenForAzure
import com.openai.core.http.HttpRequest
import java.lang.reflect.Method
import java.util.Optional
import java.util.concurrent.CompletableFuture

@JvmSynthetic
internal fun HttpRequest.prepare(clientOptions: ClientOptions, params: Params): HttpRequest =
    toBuilder()
        // Clear the path segments and add them back below after the Azure path segments.
        .pathSegments(listOf())
        .addPathSegmentsForAzure(clientOptions, params.modelNameOrNull())
        .addPathSegments(*pathSegments.toTypedArray())
        .putAllQueryParams(clientOptions.queryParams)
        .replaceAllQueryParams(params._queryParams())
        .putAllHeaders(clientOptions.headers)
        .replaceBearerTokenForAzure(clientOptions)
        .replaceAllHeaders(params._headers())
        .build()

@JvmSynthetic
internal fun HttpRequest.prepareAsync(
    clientOptions: ClientOptions,
    params: Params,
): CompletableFuture<HttpRequest> =
    // This async version exists to make it easier to add async specific preparation logic in the
    // future.
    CompletableFuture.completedFuture(prepare(clientOptions, params))

// Dummy method to cache when the `model` method doesn't exist
private val absentMethod: Method = Any::class.java.getMethod("hashCode")

private val modelMethodCache =
    object : ClassValue<Method>() {
        override fun computeValue(type: Class<*>): Method {
            return try {
                type.getMethod("model")
            } catch (_: Exception) {
                absentMethod
            }
        }
    }

@JvmSynthetic
internal fun Params.modelNameOrNull(): String? {
    val modelName =
        try {
            val method = modelMethodCache.get(this.javaClass)
            if (method !== absentMethod) {
                method.invoke(this)
            } else {
                null
            }
        } catch (_: Exception) {
            // Use `null` if `model()` is `private`, or other similar issues that
            // prevent it from being called successfully.
            null
        }

    return when (modelName) {
        is Optional<*> -> modelName.orElse(null)?.toString()
        else -> modelName?.toString()
    }
}

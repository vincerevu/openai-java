@file:JvmName("PrepareRequest")

package com.openai.core

import com.openai.azure.addPathSegmentsForAzure
import com.openai.azure.replaceBearerTokenForAzure
import com.openai.core.http.HttpRequest
import java.lang.reflect.Method
import java.lang.reflect.Modifier
import java.util.Optional
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap

// Cache to store the `model` method lookup results by class, avoiding repetitive reflection overhead.
// Using ConcurrentHashMap mapped to Optional<Method> properly caches the absence of the method as well.
private val modelMethodCache = ConcurrentHashMap<Class<*>, Optional<Method>>()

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

@JvmSynthetic
internal fun Params.modelNameOrNull(): String? {
    // Look up the "model" method from the cache or use Java reflection if not cached.
    // Standard Java reflection and this cache eliminate the GC and performance overhead of Kotlin reflection in this hot path.
    val methodOpt = modelMethodCache.computeIfAbsent(this::class.java) { clazz ->
        try {
            val method = clazz.getDeclaredMethod("model")
            if (Modifier.isPublic(method.modifiers)) {
                Optional.of(method)
            } else {
                Optional.empty()
            }
        } catch (e: NoSuchMethodException) {
            Optional.empty()
        }
    }

    val modelName = methodOpt.orElse(null)?.let { method ->
        try {
            method.invoke(this)
        } catch (_: Exception) {
            null
        }
    }

    return when (modelName) {
        is Optional<*> -> modelName.orElse(null)?.toString()
        else -> modelName?.toString()
    }
}

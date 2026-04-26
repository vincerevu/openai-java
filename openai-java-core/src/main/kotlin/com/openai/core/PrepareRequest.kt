@file:JvmName("PrepareRequest")

package com.openai.core

import com.openai.azure.addPathSegmentsForAzure
import com.openai.azure.replaceBearerTokenForAzure
import com.openai.core.http.HttpRequest
import java.lang.reflect.Method
import java.util.Optional
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap

// PERFORMANCE OPTIMIZATION:
// Replaced Kotlin reflection (this::class.declaredFunctions) with standard Java reflection cached
// in a ConcurrentHashMap to avoid significant reflection overhead and GC pressure during
// API request preparation. ClassValue is not used because it is unavailable on Android prior to API
// 34.
// Expected Impact: Eliminates repetitive reflection lookups on every request,
// reducing CPU usage and GC pressure in hot paths.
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
    val clazz = this::class.java
    val methodOpt =
        modelMethodCache.computeIfAbsent(clazz) { cls ->
            try {
                Optional.ofNullable(cls.getMethod("model"))
            } catch (_: NoSuchMethodException) {
                Optional.empty()
            } catch (_: Exception) {
                Optional.empty()
            }
        }

    val modelName =
        methodOpt.orElse(null)?.let { method ->
            try {
                method.invoke(this)
            } catch (_: Exception) {
                // Use `null` if `model()` takes parameters, is `private`, or other similar issues
                // that
                // prevent it from being called successfully.
                null
            }
        }

    return when (modelName) {
        is Optional<*> -> modelName.orElse(null)?.toString()
        else -> modelName?.toString()
    }
}

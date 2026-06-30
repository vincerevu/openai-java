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

/**
 * Cache for storing the `model` method for each `Params` class to avoid expensive reflection
 * lookups. Caches `Optional.empty()` if the method doesn't exist or isn't public, to prevent
 * repeated lookups. Uses ConcurrentHashMap for thread-safe high-performance reads.
 */
private val modelMethodCache = ConcurrentHashMap<Class<*>, Optional<Method>>()

@JvmSynthetic
internal fun Params.modelNameOrNull(): String? {
    // PERFORMANCE OPTIMIZATION: Replacing Kotlin reflection (this::class.declaredFunctions)
    // with cached Java reflection significantly reduces GC pressure and speeds up HTTP request
    // preparation.
    val clazz = this::class.java
    val methodOpt =
        modelMethodCache.getOrPut(clazz) {
            try {
                val method = clazz.getDeclaredMethod("model")
                if (Modifier.isPublic(method.modifiers)) {
                    Optional.of(method)
                } else {
                    Optional.empty()
                }
            } catch (_: NoSuchMethodException) {
                Optional.empty()
            }
        }

    val modelName =
        if (methodOpt.isPresent) {
            try {
                methodOpt.get().invoke(this)
            } catch (_: Exception) {
                // Use `null` if `model()` takes parameters, is `private`, or other similar issues
                // that
                // prevent it from being called successfully.
                null
            }
        } else {
            null
        }

    return when (modelName) {
        is Optional<*> -> modelName.orElse(null)?.toString()
        else -> modelName?.toString()
    }
}

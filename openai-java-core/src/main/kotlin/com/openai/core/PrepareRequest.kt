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

// Cache for modelNameOrNull method lookup to avoid Java reflection overhead on every request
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
    val modelName =
        try {
            // Optimization: Replaced Kotlin reflection (this::class.declaredFunctions) with
            // cached standard Java reflection. Kotlin reflection has significant performance
            // overhead and GC pressure in hot paths.
            val methodOpt =
                modelMethodCache.computeIfAbsent(this.javaClass) { clazz ->
                    try {
                        val method = clazz.getMethod("model")
                        if (Modifier.isPublic(method.modifiers)) {
                            Optional.of(method)
                        } else {
                            Optional.empty()
                        }
                    } catch (_: Exception) {
                        Optional.empty()
                    }
                }

            if (methodOpt.isPresent) {
                methodOpt.get().invoke(this)
            } else {
                null
            }
        } catch (_: Exception) {
            // Use `null` if `model()` takes parameters, is `private`, or other similar issues that
            // prevent it from being called successfully.
            null
        }

    return when (modelName) {
        is Optional<*> -> modelName.orElse(null)?.toString()
        else -> modelName?.toString()
    }
}

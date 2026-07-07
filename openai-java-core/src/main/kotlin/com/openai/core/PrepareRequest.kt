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

private val modelMethodCache = ConcurrentHashMap<Class<out Params>, Optional<Method>>()

@JvmSynthetic
internal fun Params.modelNameOrNull(): String? {
    // Performance Optimization: Use Java reflection and caching to avoid the significant overhead
    // of Kotlin reflection in hot paths. This reduces CPU usage and GC pressure during request
    // preparation.
    val methodOpt =
        modelMethodCache.computeIfAbsent(this.javaClass) { clazz ->
            try {
                val method = clazz.getDeclaredMethod("model")
                if (Modifier.isPublic(method.modifiers)) {
                    method.isAccessible = true
                    Optional.of(method)
                } else {
                    Optional.empty()
                }
            } catch (e: NoSuchMethodException) {
                Optional.empty()
            }
        }

    val modelName =
        try {
            methodOpt.orElse(null)?.invoke(this)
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

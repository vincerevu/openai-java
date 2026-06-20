@file:JvmName("PrepareRequest")

package com.openai.core

import com.openai.azure.addPathSegmentsForAzure
import com.openai.azure.replaceBearerTokenForAzure
import com.openai.core.http.HttpRequest
import java.lang.reflect.Method
import java.util.Optional
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap

// OPTIMIZATION: Kotlin reflection (`this::class.declaredFunctions`) introduces significant
// performance overhead
// and GC pressure in the hot path. Replaced with standard Java reflection and cached using
// `ConcurrentHashMap`.
// Expected impact: Substantially reduces CPU usage and memory allocations per API request.
private val modelMethodCache = ConcurrentHashMap<Class<out Params>, Optional<Method>>()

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
            val clazz = this.javaClass
            val methodOpt =
                modelMethodCache.computeIfAbsent(clazz) { cls ->
                    try {
                        val method = cls.getMethod("model")
                        if (java.lang.reflect.Modifier.isPublic(method.modifiers)) {
                            Optional.of(method)
                        } else {
                            Optional.empty()
                        }
                    } catch (e: NoSuchMethodException) {
                        Optional.empty()
                    }
                }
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

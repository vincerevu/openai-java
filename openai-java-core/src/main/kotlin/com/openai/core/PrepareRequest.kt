@file:JvmName("PrepareRequest")

package com.openai.core

import com.openai.azure.addPathSegmentsForAzure
import com.openai.azure.replaceBearerTokenForAzure
import com.openai.core.http.HttpRequest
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

// OPTIMIZATION: Replace Kotlin reflection (this::class.declaredFunctions) with standard Java
// reflection and caching.
// This significantly reduces GC pressure and method lookup overhead in the hot path of HTTP request
// preparation.
private val modelMethodCache = ConcurrentHashMap<Class<*>, Optional<java.lang.reflect.Method>>()

@JvmSynthetic
internal fun Params.modelNameOrNull(): String? {
    val clazz = this.javaClass
    val cached =
        modelMethodCache.computeIfAbsent(clazz) { c ->
            try {
                val method = c.getDeclaredMethod("model")
                if (java.lang.reflect.Modifier.isPublic(method.modifiers)) {
                    Optional.of(method)
                } else {
                    Optional.empty()
                }
            } catch (_: Exception) {
                Optional.empty()
            }
        }

    val modelName =
        try {
            cached.orElse(null)?.invoke(this)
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

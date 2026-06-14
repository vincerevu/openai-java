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

// Cache for resolved model() methods to avoid repeated reflection overhead per request.
// We use ConcurrentHashMap with Optional to safely cache missing/private methods as well.
private val modelMethodCache = ConcurrentHashMap<Class<*>, Optional<Method>>()

@JvmSynthetic
internal fun Params.modelNameOrNull(): String? {
    // ⚡ Bolt: Replaced Kotlin reflection (::class.declaredFunctions) with cached Java reflection.
    // Kotlin reflection adds significant overhead and GC pressure in hot paths.
    // Using standard java.lang.reflect combined with caching improves throughput.
    val methodOpt =
        modelMethodCache.getOrPut(this.javaClass) {
            val method =
                try {
                    this.javaClass.getDeclaredMethod("model")
                } catch (e: NoSuchMethodException) {
                    null
                }
            Optional.ofNullable(
                if (method != null && Modifier.isPublic(method.modifiers)) method else null
            )
        }

    val modelName =
        methodOpt.orElse(null)?.let {
            try {
                it.invoke(this)
            } catch (_: Exception) {
                // Use `null` if `model()` takes parameters, or other similar issues that
                // prevent it from being called successfully.
                null
            }
        }

    return when (modelName) {
        is Optional<*> -> modelName.orElse(null)?.toString()
        else -> modelName?.toString()
    }
}

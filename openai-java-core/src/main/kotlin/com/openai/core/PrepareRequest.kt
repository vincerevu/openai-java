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

// ⚡ Bolt Optimization: Cache method lookups using standard Java reflection.
// Kotlin reflection (this::class.declaredFunctions) introduces significant overhead
// and GC pressure on hot paths like this one. Standard Java reflection with a
// ConcurrentHashMap cache substantially reduces object allocations and time spent.
// Note: ClassValue is not used as it's unavailable on Android < API 34.
private val modelMethodCache = ConcurrentHashMap<Class<*>, Optional<Method>>()

@JvmSynthetic
internal fun Params.modelNameOrNull(): String? {
    val methodOpt =
        modelMethodCache.computeIfAbsent(this::class.java) { clazz ->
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

    val modelName =
        methodOpt.orElse(null)?.let { method ->
            try {
                method.invoke(this)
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

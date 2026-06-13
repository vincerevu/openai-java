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

// Cache the model() method lookup using standard Java reflection.
// We use ConcurrentHashMap instead of ClassValue because ClassValue is not available on Android
// prior to API 34.
// We use java.util.Optional to cache classes that do not have a model() method or where it is not
// public.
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
    // ⚡ Bolt Performance Optimization:
    // Replaced expensive Kotlin reflection (this::class.declaredFunctions) with cached Java
    // reflection.
    // Kotlin reflection causes high object allocation/GC pressure in hot paths.
    // We explicitly check Modifier.isPublic to adhere to visibility constraints without bypassing
    // Kotlin's strict rules.
    val methodOpt =
        modelMethodCache.computeIfAbsent(this.javaClass) { clazz ->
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

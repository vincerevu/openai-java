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

// Cache to store the `model()` method per class to avoid repetitive, expensive reflection lookups.
// Standard Java reflection + ConcurrentHashMap is preferred over Kotlin reflection and ClassValue
// for better performance and compatibility with older Android API levels (< 34).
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
    val clazz = this.javaClass
    val methodOpt =
        modelMethodCache.computeIfAbsent(clazz) { c ->
            try {
                val declaredMethod = c.getDeclaredMethod("model")
                // Explicitly check visibility because bypassing it with `isAccessible = true` can
                // cause
                // unexpected behavior if tests expect exceptions on private methods.
                if (Modifier.isPublic(declaredMethod.modifiers)) {
                    Optional.of(declaredMethod)
                } else {
                    Optional.empty()
                }
            } catch (e: Exception) {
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

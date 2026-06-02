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

// Cache to store the `model()` method for each Params class to avoid repeated reflection overhead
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
    // Optimization: Kotlin reflection (`::class.declaredFunctions`) introduces significant
    // performance overhead and GC pressure. We use standard Java reflection with a
    // ConcurrentHashMap cache instead to make model name lookup much faster.
    val clazz = this.javaClass
    val methodOpt =
        modelMethodCache.computeIfAbsent(clazz) { c ->
            try {
                val m = c.getDeclaredMethod("model")
                if (Modifier.isPublic(m.modifiers) && m.parameterCount == 0) {
                    Optional.of(m)
                } else {
                    Optional.empty()
                }
            } catch (_: NoSuchMethodException) {
                Optional.empty()
            }
        }

    val modelName =
        methodOpt
            .map { m ->
                try {
                    m.invoke(this)
                } catch (_: Exception) {
                    // Return null if invocation fails
                    null
                }
            }
            .orElse(null)

    return when (modelName) {
        is Optional<*> -> modelName.orElse(null)?.toString()
        else -> modelName?.toString()
    }
}

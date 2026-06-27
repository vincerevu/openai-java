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

// Cache model methods using a ConcurrentHashMap rather than ClassValue (which is unavailable on
// Android API < 34).
// This optimization avoids the significant overhead and GC pressure of Kotlin reflection
// (`::class.declaredFunctions`)
// by using standard Java reflection for a measurable performance improvement in this hot path.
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
                val m = c.getDeclaredMethod("model")
                if (Modifier.isPublic(m.modifiers)) {
                    Optional.of(m)
                } else {
                    Optional.empty()
                }
            } catch (_: NoSuchMethodException) {
                Optional.empty()
            }
        }

    if (methodOpt.isPresent) {
        try {
            val modelName = methodOpt.get().invoke(this)
            return when (modelName) {
                is Optional<*> -> modelName.orElse(null)?.toString()
                else -> modelName?.toString()
            }
        } catch (_: Exception) {
            // Ignore invocation exceptions and fall through to return null
        }
    }

    return null
}

@file:JvmName("PrepareRequest")

package com.openai.core

import com.openai.azure.addPathSegmentsForAzure
import com.openai.azure.replaceBearerTokenForAzure
import com.openai.core.http.HttpRequest
import java.lang.reflect.Method
import java.util.Optional
import java.util.concurrent.CompletableFuture

// ⚡ Bolt Performance Optimization:
// Cache the `model()` method lookup using `ClassValue` to avoid the severe performance
// overhead and GC pressure associated with repeated Kotlin reflection
// (`this::class.declaredFunctions`)
// on high-frequency request paths. `ClassValue` avoids memory leaks by binding to the ClassLoader.
private val modelMethodCache =
    object : ClassValue<Optional<Method>>() {
        override fun computeValue(type: Class<*>): Optional<Method> {
            return try {
                Optional.of(type.getMethod("model"))
            } catch (e: NoSuchMethodException) {
                Optional.empty()
            }
        }
    }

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
    val methodOpt = modelMethodCache.get(this.javaClass)
    if (!methodOpt.isPresent) return null

    val modelName =
        try {
            methodOpt.get().invoke(this)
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

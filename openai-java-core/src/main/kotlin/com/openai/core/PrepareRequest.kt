@file:JvmName("PrepareRequest")

package com.openai.core

import com.openai.azure.addPathSegmentsForAzure
import com.openai.azure.replaceBearerTokenForAzure
import com.openai.core.http.HttpRequest
import java.lang.reflect.Method
import java.util.Optional
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import java.lang.reflect.Modifier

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

// Cache for model method reflection to avoid Kotlin reflection overhead and reduce GC pressure.
// Uses ConcurrentHashMap and Optional as ClassValue is not available on Android prior to API 34.
private val modelMethodCache = ConcurrentHashMap<Class<*>, Optional<Method>>()

@JvmSynthetic
internal fun Params.modelNameOrNull(): String? {
    val clazz = this::class.java
    var methodOpt = modelMethodCache[clazz]
    if (methodOpt == null) {
        val method = try {
            clazz.getDeclaredMethod("model")
        } catch (e: NoSuchMethodException) {
            null
        }
        if (method != null && method.parameterCount == 0 && !Modifier.isPrivate(method.modifiers)) {
            method.isAccessible = true
            methodOpt = Optional.of(method)
        } else {
            methodOpt = Optional.empty()
        }
        modelMethodCache.putIfAbsent(clazz, methodOpt)
        methodOpt = modelMethodCache[clazz]!!
    }

    val modelName = if (methodOpt.isPresent) {
        try {
            methodOpt.get().invoke(this)
        } catch (_: Exception) {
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

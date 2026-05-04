import java.util.concurrent.ConcurrentHashMap
import java.lang.reflect.Method
import java.lang.reflect.Modifier
import java.util.Optional

class Params {
    fun model(): String = "gpt-4"
}

class ParamsPrivate {
    private fun model(): String = "gpt-4-private"
}

class ParamsNoModel {
}

private val modelMethodCache = ConcurrentHashMap<Class<*>, Optional<Method>>()

fun Any.modelNameOrNull(): String? {
    val clazz = this.javaClass
    val methodOpt = modelMethodCache.computeIfAbsent(clazz) { c ->
        try {
            val method = c.getDeclaredMethod("model")
            if (Modifier.isPublic(method.modifiers)) {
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
            if (methodOpt.isPresent) {
                methodOpt.get().invoke(this)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }

    return when (modelName) {
        is Optional<*> -> modelName.orElse(null)?.toString()
        else -> modelName?.toString()
    }
}

fun main() {
    println(Params().modelNameOrNull())
    println(ParamsPrivate().modelNameOrNull())
    println(ParamsNoModel().modelNameOrNull())
}

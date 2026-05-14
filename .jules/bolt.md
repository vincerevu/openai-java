## 2024-05-14 - Replace Kotlin Reflection with Caching Java Reflection for PrepareRequest

**Learning:** `this::class.declaredFunctions.find { it.name == "model" }` in `PrepareRequest.kt` uses Kotlin reflection, which introduces significant performance overhead and GC pressure. This is a hot path since it's called on every HTTP request.

**Action:** Replace Kotlin reflection with standard Java reflection (`java.lang.reflect.Method`) and cache the method lookup results in a `ConcurrentHashMap`. Use `Optional` to cache both found and missing methods, preventing repeated failed lookups. Check method visibility explicitly using `java.lang.reflect.Modifier.isPublic(method.modifiers)`.

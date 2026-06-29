## 2024-06-05 - Kotlin reflection performance overhead
**Learning:** Kotlin reflection (`::class.declaredFunctions`) has significant performance overhead and GC pressure when called on a hot path, such as for every HTTP request (e.g. looking up a `model` method).
**Action:** Replace Kotlin reflection with Java reflection (`java.lang.reflect`) and cache the resolved methods (e.g., in a `ConcurrentHashMap`). When doing so, use `Modifier.isPublic` to respect visibility rules just like Kotlin reflection does.

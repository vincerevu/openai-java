## 2024-05-15 - Kotlin Reflection in Hot Paths
**Learning:** Kotlin reflection (e.g., `this::class.declaredFunctions`) introduces significant performance overhead and GC pressure in hot paths.
**Action:** Use standard Java reflection (`java.lang.reflect.Method`) combined with caching. Use `ConcurrentHashMap` (with `java.util.Optional` to handle null/missing methods safely) instead of `ClassValue` for caching, as `ClassValue` is not available on Android prior to API 34.

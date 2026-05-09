
## 2024-05-09 - [Kotlin reflection caching]
**Learning:** Kotlin reflection (`this::class.declaredFunctions`) introduces significant performance overhead and GC pressure in hot paths.
**Action:** Prefer standard Java reflection (`java.lang.reflect`) combined with caching. Use `ConcurrentHashMap` (with `java.util.Optional` to handle null/missing methods safely) instead of `ClassValue` for caching, as `ClassValue` is not available on Android prior to API 34. Always check method visibility with `Modifier.isPublic` to simulate Kotlin's default visibility rules.

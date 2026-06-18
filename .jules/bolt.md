## 2026-06-18 - Replacing Kotlin Reflection with Java Reflection and Caching
**Learning:** Kotlin reflection (`this::class.declaredFunctions`) introduces significant performance overhead and GC pressure in hot paths.
**Action:** Prefer standard Java reflection (`java.lang.reflect`) combined with caching. Use `ConcurrentHashMap` (with `java.util.Optional` to handle null/missing methods safely) instead of `ClassValue` for caching, as `ClassValue` is not available on Android prior to API 34. Always explicitly verify method visibility with `Modifier.isPublic()` before invocation.

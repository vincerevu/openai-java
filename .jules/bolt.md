## 2024-04-27 - Kotlin Reflection Overhead in Android
**Learning:** Kotlin reflection (`this::class.declaredFunctions`) introduces significant performance overhead and GC pressure in hot paths.
**Action:** Prefer standard Java reflection (`java.lang.reflect`) combined with caching. Use `ConcurrentHashMap` with `java.util.Optional` (to handle null/missing methods safely) instead of `ClassValue` for caching, since `ClassValue` is not available on Android prior to API 34.

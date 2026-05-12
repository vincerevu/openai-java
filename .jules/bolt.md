## 2024-05-18 - Avoid Kotlin Reflection

**Learning:** Kotlin reflection (`this::class.declaredFunctions`) introduces significant performance overhead and GC pressure.
**Action:** Prefer standard Java reflection (`java.lang.reflect`) combined with caching. Use `ConcurrentHashMap` with `java.util.Optional` for caching instead of `ClassValue` to ensure compatibility with Android prior to API 34.
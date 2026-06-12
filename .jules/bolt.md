## 2025-02-05 - Avoid Kotlin reflection and ClassValue in hot paths
**Learning:** Kotlin reflection (`this::class.declaredFunctions`) introduces significant performance overhead and GC pressure. Additionally, `ClassValue` is not available on Android prior to API 34.
**Action:** Prefer standard Java reflection (`java.lang.reflect`) combined with caching using `ConcurrentHashMap` and `java.util.Optional` to handle null/missing methods safely in Android-compatible codebases.

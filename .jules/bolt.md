## 2024-04-26 - Kotlin Reflection Overhead in Hot Paths
**Learning:** Using Kotlin reflection (e.g., `this::class.declaredFunctions`) in hot paths like HTTP request preparation introduces significant performance overhead and GC pressure.
**Action:** Prefer standard Java reflection (`java.lang.reflect`) combined with caching. Use `ConcurrentHashMap` with `Optional` instead of `ClassValue` for caching to maintain compatibility with Android prior to API 34.

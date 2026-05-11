## 2024-05-11 - Optimize Kotlin Reflection in Hot Paths
**Learning:** Kotlin reflection (`this::class.declaredFunctions`) introduces significant performance overhead and GC pressure when invoked frequently (like in HTTP request preparation).
**Action:** Prefer standard Java reflection combined with `ConcurrentHashMap` caching for method resolution in hot paths. Use `Optional` to safely cache missing methods.

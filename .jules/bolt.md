## 2026-06-20 - Optimize Kotlin Reflection in Hot Path
**Learning:** Kotlin reflection (`this::class.declaredFunctions`) introduces significant performance overhead and GC pressure in hot paths.
**Action:** Prefer standard Java reflection (`java.lang.reflect`) combined with caching using `ConcurrentHashMap` with `java.util.Optional` to handle null/missing methods safely.


## 2026-06-02 - Optimize Params.modelNameOrNull
**Learning:** Kotlin reflection (`::class.declaredFunctions`) introduces significant performance overhead and GC pressure in hot paths.
**Action:** Prefer standard Java reflection (`java.lang.reflect`) combined with caching using `ConcurrentHashMap` instead of Kotlin reflection.

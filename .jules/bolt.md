## 2026-06-11 - [Optimize Kotlin Reflection in Hot Path]
**Learning:** [Kotlin reflection (`::class.declaredFunctions`) introduces significant performance overhead and GC pressure. Standard Java reflection combined with a `ConcurrentHashMap` caching strategy is much faster and more efficient in hot paths.]
**Action:** [Prefer using standard Java reflection with `ConcurrentHashMap` caching for performance-critical areas instead of relying on Kotlin reflection directly.]

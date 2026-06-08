## 2026-06-08 - Replaced Kotlin reflection with standard Java reflection and caching
**Learning:** Kotlin reflection (e.g., `this::class.declaredFunctions`) introduces significant performance overhead and GC pressure in hot paths.
**Action:** Prefer standard Java reflection combined with caching (using `ConcurrentHashMap` with `Optional` for safety) for method lookups.

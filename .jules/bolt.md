
## 2026-06-01 - Replace Kotlin Reflection with Cached Java Reflection
**Learning:** Kotlin reflection (`this::class.declaredFunctions`) introduces significant performance overhead and GC pressure in hot paths.
**Action:** Prefer standard Java reflection combined with caching via `ConcurrentHashMap` for high-frequency method invocations.

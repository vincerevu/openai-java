## 2026-05-19 - Replace Kotlin Reflection with Cached Java Reflection
**Learning:** Kotlin reflection (e.g., `this::class.declaredFunctions`) introduces significant performance overhead and GC pressure in hot paths.
**Action:** Prefer standard Java reflection (`java.lang.reflect`) combined with caching using `ConcurrentHashMap` (with `java.util.Optional`) for safe caching.

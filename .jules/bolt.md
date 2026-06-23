## 2026-06-23 - Avoid Kotlin Reflection in Hot Paths
**Learning:** Using Kotlin reflection (e.g., `this::class.declaredFunctions`) introduces significant performance overhead and GC pressure, especially when called repeatedly per-request.
**Action:** Prefer standard Java reflection combined with caching (using `ConcurrentHashMap` with `Optional` rather than `ClassValue` for Android compatibility) for reflection-based method discovery in core utilities.

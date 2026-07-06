## 2026-07-06 - Caching Java Reflection for Performance
## 2026-07-06 - Replacing Kotlin Reflection with Cached Java Reflection
**Learning:** Kotlin reflection (`::class.declaredFunctions`) introduces significant performance overhead and GC pressure when used in hot paths. Using standard Java reflection (`java.lang.reflect`) combined with caching via `ConcurrentHashMap` avoids this.
**Action:** Prefer `java.lang.reflect` and caching (like `ConcurrentHashMap`) over Kotlin reflection for repeated access to class metadata in performance-critical sections.

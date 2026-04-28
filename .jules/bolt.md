## 2024-06-25 - Cache Java Reflection Instead of Kotlin Reflection
**Learning:** Kotlin reflection (`::class.declaredFunctions`) causes performance overhead and GC pressure in hot paths.
**Action:** Use Java reflection with caching (`ConcurrentHashMap` and `java.util.Optional`) instead.

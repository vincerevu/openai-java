## 2024-04-16 - Initial Creation
**Learning:** Initializing journal for Bolt.
**Action:** Use this file to log critical learnings.

## 2024-04-16 - Kotlin Reflection Overhead
**Learning:** Kotlin reflection (e.g., `this::class.declaredFunctions`) introduces significant performance overhead and GC pressure in hot paths like `PrepareRequest.kt`'s `modelNameOrNull()`. `ClassValue` is an ideal caching mechanism in Java 8+, but it is not available on Android prior to API 34.
**Action:** Replaced with standard Java reflection (`java.lang.reflect`) combined with a `ConcurrentHashMap` to cache the `Method` objects, eliminating repeated lookups while preserving broad Android compatibility.

## 2024-04-22 - Replaced Kotlin Reflection with Java Reflection in Request Prep
**Learning:** Kotlin reflection (`this::class.declaredFunctions`) introduces significant performance overhead and GC pressure when used in hot paths like request preparation (`PrepareRequest.kt`). Using `ClassValue` is not an option as it is not available on Android prior to API 34.
**Action:** Always prefer standard Java reflection (`java.lang.reflect`) combined with caching. Use `ConcurrentHashMap` with `java.util.Optional` to safely handle missing methods and support older Android API versions.

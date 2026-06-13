
## 2026-06-13 - Replace Kotlin Reflection with Cached Java Reflection
**Learning:** Kotlin reflection (`::class.declaredFunctions`) introduces significant performance overhead and GC pressure in hot paths. `ClassValue` is not available on Android prior to API 34.
**Action:** Prefer standard Java reflection (`java.lang.reflect`) combined with caching using `ConcurrentHashMap` and `java.util.Optional` to handle null/missing methods safely and efficiently, while explicitly checking `java.lang.reflect.Modifier.isPublic(method.modifiers)` to adhere to visibility constraints.

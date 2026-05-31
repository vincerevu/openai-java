## 2025-05-31 - [Reflection overhead caching]
**Learning:** Kotlin reflection (`this::class.declaredFunctions`) introduces significant performance overhead and GC pressure in hot paths. `ClassValue` is a great choice for caching but is unavailable on Android API < 34.
**Action:** Use standard Java reflection (`java.lang.reflect`) combined with `ConcurrentHashMap` and `java.util.Optional` to handle thread-safety and null/missing methods safely, while ensuring method visibility checks (`Modifier.isPublic`) for correctness.

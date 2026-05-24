## 2026-05-24 - Kotlin reflection vs Java reflection
**Learning:** Kotlin reflection (`this::class.declaredFunctions`) introduces significant performance overhead and GC pressure in hot paths.
**Action:** Prefer standard Java reflection (`java.lang.reflect`) combined with caching (`ConcurrentHashMap` with `java.util.Optional`) instead of Kotlin reflection. Explicitly check method visibility (`java.lang.reflect.Modifier.isPublic(method.modifiers)`) to avoid bypassing Kotlin's strict visibility rules.

## 2026-06-24 - Cached Java Reflection over Kotlin Reflection
**Learning:** Kotlin reflection (`this::class.declaredFunctions`) introduces significant performance overhead and GC pressure when used in hot paths like HTTP request preparation.
**Action:** Replace Kotlin reflection with standard Java reflection (`java.lang.reflect.Method`) combined with a `ConcurrentHashMap` cache. Use `java.util.Optional` to safely cache missing methods and explicitly check for `Modifier.isPublic(method.modifiers)` to maintain visibility semantics without breaking tests.

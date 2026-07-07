## 2026-07-07 - Kotlin Reflection Overhead in Hot Paths
**Learning:** Using Kotlin reflection (e.g., `this::class.declaredFunctions`) introduces significant performance overhead and GC pressure when used in hot paths like HTTP request preparation.
**Action:** Replace Kotlin reflection with standard Java reflection (`java.lang.reflect.Method`) and use a static `ConcurrentHashMap` to cache the methods. Check `Modifier.isPublic(method.modifiers)` before making it accessible to bypass strict visibility checks properly without failing tests.

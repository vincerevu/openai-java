## 2024-05-13 - Kotlin Reflection Overhead
**Learning:** `this::class.declaredFunctions` involves Kotlin reflection which introduces significant performance overhead and GC pressure, particularly in hot paths like request preparation.
**Action:** Replace Kotlin reflection with standard Java reflection (`java.lang.reflect`), preferably cached via `ConcurrentHashMap` combined with `java.util.Optional` to safely handle missing properties. Ensure to use `java.lang.reflect.Modifier.isPublic(method.modifiers)` when calling `getDeclaredMethod` to avoid test failures related to visibility rules.

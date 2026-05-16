## 2024-05-16 - Replace Kotlin Reflection with standard Java reflection for model()
**Learning:** Kotlin reflection (e.g., `this::class.declaredFunctions`) introduces significant overhead and GC pressure when repeatedly called in hot paths, such as HTTP request preparation.
**Action:** Replace Kotlin reflection with standard Java reflection `java.lang.reflect.Method` and caching (e.g. `ConcurrentHashMap`) to optimize method resolution overhead. Ensure visibility rules are checked via `Modifier.isPublic(method.modifiers)`.

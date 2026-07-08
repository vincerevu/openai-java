## 2024-05-18 - Kotlin Reflection Performance
**Learning:** Kotlin reflection (`::class.declaredFunctions`) introduces significant performance overhead and GC pressure in hot paths.
**Action:** Use standard Java reflection (`java.lang.reflect`) combined with caching (e.g., `ConcurrentHashMap<Class<*>, Optional<Method>>`) for critical performance paths. Use `Modifier.isPublic(method.modifiers)` to preserve access rules.

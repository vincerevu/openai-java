
## 2024-05-08 - Use Java Reflection over Kotlin Reflection
**Learning:** Kotlin reflection (e.g., `this::class.declaredFunctions`) introduces significant performance overhead and GC pressure in hot paths like HTTP request preparation.
**Action:** Prefer standard Java reflection (`java.lang.reflect`) combined with caching (`ConcurrentHashMap<Class<*>, Optional<Method>>`) for high-frequency operations, explicitly checking modifiers for visibility.

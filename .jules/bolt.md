## YYYY-MM-DD - [Kotlin Reflection Performance Overhead]
 **Learning:** In high-frequency paths like HTTP request preparation, using Kotlin reflection (`this::class.declaredFunctions`) introduces significant performance overhead and GC pressure.
 **Action:** Prefer standard Java reflection combined with caching (using ConcurrentHashMap and Optional) to bypass Kotlin's reflection penalties safely, especially checking `java.lang.reflect.Modifier.isPublic` to prevent circumventing intended method visibility.


## 2024-05-24 - Kotlin reflection overhead in hot paths
**Learning:** `this::class.declaredFunctions` introduces significant performance overhead and GC pressure.
**Action:** Prefer standard Java reflection (`java.lang.reflect`) combined with caching. Use `ConcurrentHashMap` with `java.util.Optional` to handle null/missing methods safely (avoid `ClassValue` as it's not available on Android API < 34). Always check `Modifier.isPublic(method.modifiers)` instead of forcing `isAccessible = true` to preserve encapsulation.

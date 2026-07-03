
## 2026-07-03 - Optimizing Reflection in Request Preparation
**Learning:** Kotlin reflection (`this::class.declaredFunctions`) used per-request to dynamically locate the `model()` method introduces significant performance overhead and GC pressure.
**Action:** Replace dynamic Kotlin reflection with standard Java reflection (`java.lang.reflect.Method`) and cache the resolved methods using `ConcurrentHashMap<Class<*>, Optional<Method>>` to avoid repeated lookup penalties while maintaining compatibility with older Android versions (API < 34).

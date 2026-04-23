## 2024-12-20 - [Optimize Kotlin Reflection in Hot Paths]
**Learning:** Kotlin reflection (e.g., this::class.declaredFunctions) introduces significant performance overhead and GC pressure. ClassValue is not available on Android prior to API 34.
**Action:** Use standard Java reflection (java.lang.reflect) combined with caching via ConcurrentHashMap and java.util.Optional to safely handle method lookup in hot paths.

## 2026-06-10 - Avoid Kotlin reflection in hot paths
**Learning:** Kotlin reflection (e.g., this::class.declaredFunctions) introduces significant performance overhead and GC pressure in hot paths. Using ClassValue is problematic on Android prior to API 34.
**Action:** Prefer standard Java reflection (java.lang.reflect) combined with caching using ConcurrentHashMap and java.util.Optional to safely handle null/missing methods.

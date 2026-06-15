## 2026-06-15 - Replace Kotlin Reflection with Java Reflection with Caching
 **Learning:** Kotlin reflection (e.g., this::class.declaredFunctions) introduces significant performance overhead and GC pressure in hot paths. Prefer standard Java reflection (java.lang.reflect) combined with caching. Use ConcurrentHashMap (with java.util.Optional to handle null/missing methods safely).
 **Action:** When reflection is necessary, use standard Java reflection with a ConcurrentHashMap cache, ensuring proper accessibility checks using Modifier.isPublic to avoid test failures.

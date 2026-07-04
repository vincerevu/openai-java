## 2026-07-04 - Kotlin Reflection Overhead in Hot Paths
**Learning:** Using `this::class.declaredFunctions` introduces significant performance overhead and GC pressure, especially in hot paths like HTTP request preparation.
**Action:** Prefer standard Java reflection combined with caching (e.g., `ConcurrentHashMap`) for dynamic method invocation to improve performance and reduce allocations.

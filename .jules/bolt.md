
## 2024-11-20 - Kotlin reflection optimization
**Learning:** Kotlin reflection (e.g. this::class.declaredFunctions) introduces significant performance overhead and GC pressure. Java reflection combined with a ConcurrentHashMap cache is a much faster alternative.
**Action:** Use standard Java reflection (java.lang.reflect) with ConcurrentHashMap instead of Kotlin reflection for hot paths where method invocation is necessary.

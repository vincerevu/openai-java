## 2026-06-06 - Replacing Kotlin Reflection with Cached Java Reflection
**Learning:** Kotlin reflection (`::class.declaredFunctions`) adds significant GC pressure and performance overhead in hot paths. Standard Java reflection (`java.lang.reflect`) combined with a `ConcurrentHashMap` cache avoids this overhead.
**Action:** Always prefer cached Java reflection over Kotlin reflection when executing reflection in frequently invoked, performance-critical loops or paths (e.g., preparing HTTP requests).

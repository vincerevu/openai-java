## 2024-05-24 - Kotlin reflection overhead in request hot-paths
**Learning:** `this::class.declaredFunctions` (kotlin-reflect) causes significant performance overhead and creates GC pressure in high-throughput loops compared to `java.lang.reflect` methods. In `Params.modelNameOrNull()`, this cost is paid on every request.
**Action:** Use Java reflection backed by `ClassValue<Method>` cache in request hot-paths to lookup methods (like `.model()`) instead of using Kotlin reflection extensions.

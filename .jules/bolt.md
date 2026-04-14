## 2025-04-14 - Kotlin Reflection Overhead in Request Hot Path
**Learning:** `this::class.declaredFunctions` introduces significant performance overhead and GC pressure when used in high-frequency operations, such as identifying the model for HTTP request preparation. Standard Java reflection provides better performance and memory characteristics for routine method lookups.
**Action:** Replace Kotlin reflection with standard Java reflection (`java.lang.reflect.Method`) paired with `java.lang.ClassValue` to cache method lookups whenever repeated introspection is required on a hot path.

## 2025-04-15 - Cached Java Reflection replaces Kotlin reflection for `Params.modelNameOrNull()`
**Learning:** Calling `this::class.declaredFunctions` introduces significant performance overhead and GC pressure when repeatedly executed in a hot path like request preparation in an API client.
**Action:** Replace Kotlin reflection with Java reflection, caching the `Method` objects using `ClassValue<Optional<Method>>` to avoid repeated reflective lookups and preventing `ClassLoader` memory leaks.

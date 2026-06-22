## 2026-06-01 - Optimizing Reflection in Kotlin

**Learning:** Kotlin reflection (`::class.declaredFunctions`) introduces significant performance overhead and GC pressure in hot paths. This is especially true when it's used inside core utility functions like `PrepareRequest.modelNameOrNull()`, which is called for every single HTTP request.

**Action:** Prefer standard Java reflection (`java.lang.reflect`) combined with caching. Use `ConcurrentHashMap` (with `java.util.Optional` to handle null/missing methods safely) instead of `ClassValue` for caching, as `ClassValue` is not available on Android prior to API 34. Also, explicitly check method visibility using `java.lang.reflect.Modifier.isPublic(method.modifiers)` when migrating away from Kotlin's more strict reflection API to maintain security semantics.

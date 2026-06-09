## 2026-06-09 - Cache Java Reflection in PrepareRequest
**Learning:** Kotlin reflection (`this::class.declaredFunctions`) introduces significant performance overhead and GC pressure in hot paths like HTTP request preparation.
**Action:** Prefer standard Java reflection (`java.lang.reflect`) combined with caching using `ConcurrentHashMap` and `Optional` to handle null/missing methods safely.

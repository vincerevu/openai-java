## 2026-06-21 - [Kotlin Reflection Overhead]
**Learning:** [Kotlin reflection (`this::class.declaredFunctions`) introduces significant performance overhead and GC pressure in hot paths, and caching via standard Java reflection dramatically improves performance without breaking functionality.]
**Action:** [Use `java.lang.reflect` methods combined with a `ConcurrentHashMap` for caching method lookups instead of Kotlin reflection in hot code paths, utilizing explicit `Modifier.isPublic` checks to ensure standard Java visibility constraints apply.]

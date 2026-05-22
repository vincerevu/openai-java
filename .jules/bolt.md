## 2026-05-22 - [Replace Kotlin reflection with cached Java reflection]
**Learning:** [Kotlin reflection introduces significant performance overhead and GC pressure in hot paths. Prefer standard Java reflection combined with caching. Use ConcurrentHashMap instead of ClassValue for Android API < 34 compatibility, and verify visibility with Modifier.isPublic.]
**Action:** [Use standard Java reflection with ConcurrentHashMap and Modifier.isPublic check instead of Kotlin reflection in hot paths.]

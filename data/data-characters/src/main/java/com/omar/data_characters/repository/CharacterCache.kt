package com.omar.data_characters.repository

class CharacterCache<T>(
    private val ttlMillis: Long,
    private val nowMillis: () -> Long = { System.currentTimeMillis() }
) {
    private data class CacheEntry<V>(
        val data: V,
        val expireAtMillis: Long
    )

    private val entries = mutableMapOf<String, CacheEntry<T>>()

    @Synchronized
    fun get(key: String): T? {
        val entry = entries[key] ?: return null
        if (nowMillis() > entry.expireAtMillis) {
            entries.remove(key)
            return null
        }
        return entry.data
    }

    @Synchronized
    fun put(key: String, value: T) {
        entries[key] = CacheEntry(
            data = value,
            expireAtMillis = nowMillis() + ttlMillis
        )
    }

    @Synchronized
    fun clear() {
        entries.clear()
    }
}
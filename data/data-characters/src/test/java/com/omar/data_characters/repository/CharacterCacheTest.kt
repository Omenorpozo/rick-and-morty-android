package com.omar.data_characters.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CharacterCacheTest {

    @Test
    fun `get returns stored value before ttl expires`() {
        var currentTime = 1_000L
        val cache = CharacterCache<String>(ttlMillis = 5_000L, nowMillis = { currentTime })

        cache.put("key1", "Rick")
        currentTime = 6_000L // Exactly at the limit (not > expireAtMillis)

        assertEquals("Rick", cache.get("key1"))
    }

    @Test
    fun `get returns null and evicts entry after ttl expires`() {
        var currentTime = 1_000L
        val cache = CharacterCache<String>(ttlMillis = 5_000L, nowMillis = { currentTime })

        cache.put("key1", "Rick")
        currentTime = 6_001L // Override expireAtMillis

        assertNull(cache.get("key1"))
    }

    @Test
    fun `clear removes all stored entries`() {
        val cache = CharacterCache<String>(ttlMillis = 10_000L, nowMillis = { 1_000L })
        cache.put("k1", "Rick")
        cache.put("k2", "Morty")

        cache.clear()

        assertNull(cache.get("k1"))
        assertNull(cache.get("k2"))
    }
}
package com.ananthrajan.cameraengine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class TimestampCaptureMetadataStoreTest {
    @Test fun metadataIsRetrievedOnlyForExactTimestamp() {
        val store = TimestampCaptureMetadataStore<String>(maxEntries = 4)
        store.put(100L, "frame-100")

        assertNull(store.take(101L))
        assertEquals("frame-100", store.take(100L))
        assertNull(store.take(100L))
    }

    @Test fun oldestEntryIsEvictedWhenCapacityIsExceeded() {
        val store = TimestampCaptureMetadataStore<String>(maxEntries = 2)
        store.put(100L, "first")
        store.put(200L, "second")
        store.put(300L, "third")

        assertEquals(2, store.size())
        assertNull(store.take(100L))
        assertEquals("second", store.take(200L))
        assertEquals("third", store.take(300L))
    }

    @Test fun replacingTimestampMovesEntryToNewestPosition() {
        val store = TimestampCaptureMetadataStore<String>(maxEntries = 2)
        val replacement = String(charArrayOf('r', 'e', 'p', 'l', 'a', 'c', 'e', 'd'))
        store.put(100L, "old")
        store.put(200L, "second")
        store.put(100L, replacement)
        store.put(300L, "third")

        assertSame(replacement, store.take(100L))
        assertNull(store.take(200L))
        assertEquals("third", store.take(300L))
    }

    @Test(expected = IllegalArgumentException::class)
    fun capacityMustBePositive() {
        TimestampCaptureMetadataStore<String>(maxEntries = 0)
    }
}

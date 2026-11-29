package com.ananthrajan.cameraengine

/**
 * Small, thread-safe, exact-key metadata bridge for asynchronous camera callbacks.
 *
 * Entries are consumed once by timestamp and the oldest inserted entry is
 * evicted when the bounded capacity is exceeded. No nearest-timestamp fallback
 * is performed: a mismatched frame must never inherit another frame's metadata.
 */
internal class TimestampCaptureMetadataStore<T>(
    private val maxEntries: Int
) {
    private val entries = LinkedHashMap<Long, T>()

    init {
        require(maxEntries > 0) { "maxEntries must be positive" }
    }

    @Synchronized
    fun put(timestampNs: Long, value: T) {
        entries.remove(timestampNs)
        entries[timestampNs] = value
        while (entries.size > maxEntries) {
            val oldestKey = entries.entries.iterator().next().key
            entries.remove(oldestKey)
        }
    }

    @Synchronized
    fun take(timestampNs: Long): T? = entries.remove(timestampNs)

    @Synchronized
    fun size(): Int = entries.size
}

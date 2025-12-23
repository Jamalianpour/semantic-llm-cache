package io.github.jamalianpour.semanticcache.core;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Statistics for cache operations.
 */
public record CacheStats(
        long hits,
        long misses,
        long l1Hits,
        long l2Hits,
        long puts,
        long evictions,
        long size,
        Instant startTime,
        double estimatedCostSaved
) {
    /**
     * Calculates the cache hit rate as a ratio of hits to total requests.
     *
     * @return The hit rate between 0.0 and 1.0, or 0.0 if no requests have been made
     */
    public double hitRate() {
        long total = hits + misses;
        return total == 0 ? 0.0 : (double) hits / total;
    }

    /**
     * Returns the total number of cache requests (hits + misses).
     *
     * @return The total request count
     */
    public long totalRequests() {
        return hits + misses;
    }

    /**
     * Calculates the duration since the cache was started.
     *
     * @return The uptime duration
     */
    public Duration uptime() {
        return Duration.between(startTime, Instant.now());
    }

    /**
     * Creates an empty CacheStats instance with all counters set to zero.
     *
     * @return A new empty CacheStats instance
     */
    public static CacheStats empty() {
        return new CacheStats(0, 0, 0, 0, 0, 0, 0, Instant.now(), 0.0);
    }

    /**
     * Mutable stats collector for internal use.
     */
    public static class Collector {
        private final AtomicLong hits = new AtomicLong();
        private final AtomicLong misses = new AtomicLong();
        private final AtomicLong l1Hits = new AtomicLong();
        private final AtomicLong l2Hits = new AtomicLong();
        private final AtomicLong puts = new AtomicLong();
        private final AtomicLong evictions = new AtomicLong();
        private final Instant startTime = Instant.now();
        private final double costPerCall;

        /**
         * Creates a new Collector with the specified cost per API call.
         *
         * @param costPerCall The estimated cost per API call for savings calculation
         */
        public Collector(double costPerCall) {
            this.costPerCall = costPerCall;
        }

        /**
         * Records a cache hit event.
         *
         * @param isL1 true if the hit was from L1 cache, false if from L2
         */
        public void recordHit(boolean isL1) {
            hits.incrementAndGet();
            if (isL1) l1Hits.incrementAndGet();
            else l2Hits.incrementAndGet();
        }

        /** Records a cache miss event. */
        public void recordMiss() { misses.incrementAndGet(); }
        /** Records a cache put event. */
        public void recordPut() { puts.incrementAndGet(); }
        /** Records a cache eviction event. */
        public void recordEviction() { evictions.incrementAndGet(); }

        /**
         * Creates a snapshot of the current statistics.
         *
         * @param size The current cache size to include in the snapshot
         * @return A new CacheStats instance with current values
         */
        public CacheStats snapshot(long size) {
            return new CacheStats(
                    hits.get(), misses.get(), l1Hits.get(), l2Hits.get(),
                    puts.get(), evictions.get(), size, startTime,
                    hits.get() * costPerCall
            );
        }
    }
}
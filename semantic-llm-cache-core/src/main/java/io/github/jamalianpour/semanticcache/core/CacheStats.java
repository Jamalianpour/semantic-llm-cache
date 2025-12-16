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
    public double hitRate() {
        long total = hits + misses;
        return total == 0 ? 0.0 : (double) hits / total;
    }

    public long totalRequests() {
        return hits + misses;
    }

    public Duration uptime() {
        return Duration.between(startTime, Instant.now());
    }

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

        public Collector(double costPerCall) {
            this.costPerCall = costPerCall;
        }

        public void recordHit(boolean isL1) {
            hits.incrementAndGet();
            if (isL1) l1Hits.incrementAndGet();
            else l2Hits.incrementAndGet();
        }

        public void recordMiss() { misses.incrementAndGet(); }
        public void recordPut() { puts.incrementAndGet(); }
        public void recordEviction() { evictions.incrementAndGet(); }

        public CacheStats snapshot(long size) {
            return new CacheStats(
                    hits.get(), misses.get(), l1Hits.get(), l2Hits.get(),
                    puts.get(), evictions.get(), size, startTime,
                    hits.get() * costPerCall
            );
        }
    }
}
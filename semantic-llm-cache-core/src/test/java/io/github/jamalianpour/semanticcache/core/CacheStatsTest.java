package io.github.jamalianpour.semanticcache.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Cache Stats Tests")
class CacheStatsTest {

    @Test
    @DisplayName("Should create empty stats")
    void shouldCreateEmptyStats() {
        CacheStats stats = CacheStats.empty();

        assertEquals(0, stats.hits());
        assertEquals(0, stats.misses());
        assertEquals(0, stats.l1Hits());
        assertEquals(0, stats.l2Hits());
        assertEquals(0, stats.puts());
        assertEquals(0, stats.evictions());
        assertEquals(0, stats.size());
        assertEquals(0.0, stats.estimatedCostSaved());
        assertNotNull(stats.startTime());
    }

    @Test
    @DisplayName("Should calculate hit rate correctly")
    void shouldCalculateHitRate() {
        CacheStats stats = new CacheStats(
            80, 20, 40, 40, 100, 5, 500, Instant.now(), 1.6
        );

        assertEquals(0.8, stats.hitRate(), 0.0001);
    }

    @Test
    @DisplayName("Should return 0 hit rate when no requests")
    void shouldReturnZeroHitRateWhenNoRequests() {
        CacheStats stats = CacheStats.empty();

        assertEquals(0.0, stats.hitRate());
    }

    @Test
    @DisplayName("Should calculate total requests")
    void shouldCalculateTotalRequests() {
        CacheStats stats = new CacheStats(
            80, 20, 40, 40, 100, 5, 500, Instant.now(), 1.6
        );

        assertEquals(100, stats.totalRequests());
    }

    @Test
    @DisplayName("Should calculate uptime")
    void shouldCalculateUptime() throws InterruptedException {
        Instant startTime = Instant.now().minus(Duration.ofSeconds(10));
        CacheStats stats = new CacheStats(0, 0, 0, 0, 0, 0, 0, startTime, 0.0);

        Duration uptime = stats.uptime();

        assertTrue(uptime.getSeconds() >= 10);
    }

    @Test
    @DisplayName("Collector should record hits correctly")
    void collectorShouldRecordHits() {
        CacheStats.Collector collector = new CacheStats.Collector(0.02);

        collector.recordHit(true);  // L1 hit
        collector.recordHit(true);  // L1 hit
        collector.recordHit(false); // L2 hit

        CacheStats stats = collector.snapshot(100);

        assertEquals(3, stats.hits());
        assertEquals(2, stats.l1Hits());
        assertEquals(1, stats.l2Hits());
    }

    @Test
    @DisplayName("Collector should record misses correctly")
    void collectorShouldRecordMisses() {
        CacheStats.Collector collector = new CacheStats.Collector(0.02);

        collector.recordMiss();
        collector.recordMiss();

        CacheStats stats = collector.snapshot(100);

        assertEquals(2, stats.misses());
    }

    @Test
    @DisplayName("Collector should record puts correctly")
    void collectorShouldRecordPuts() {
        CacheStats.Collector collector = new CacheStats.Collector(0.02);

        collector.recordPut();
        collector.recordPut();
        collector.recordPut();

        CacheStats stats = collector.snapshot(100);

        assertEquals(3, stats.puts());
    }

    @Test
    @DisplayName("Collector should record evictions correctly")
    void collectorShouldRecordEvictions() {
        CacheStats.Collector collector = new CacheStats.Collector(0.02);

        collector.recordEviction();

        CacheStats stats = collector.snapshot(100);

        assertEquals(1, stats.evictions());
    }

    @Test
    @DisplayName("Collector should calculate cost saved correctly")
    void collectorShouldCalculateCostSaved() {
        CacheStats.Collector collector = new CacheStats.Collector(0.02);

        collector.recordHit(true);
        collector.recordHit(false);
        collector.recordHit(true);

        CacheStats stats = collector.snapshot(100);

        assertEquals(0.06, stats.estimatedCostSaved(), 0.0001);
    }

    @Test
    @DisplayName("Collector should include size from snapshot")
    void collectorShouldIncludeSize() {
        CacheStats.Collector collector = new CacheStats.Collector(0.02);

        CacheStats stats = collector.snapshot(500);

        assertEquals(500, stats.size());
    }

    @Test
    @DisplayName("Collector should be thread-safe")
    void collectorShouldBeThreadSafe() throws InterruptedException {
        CacheStats.Collector collector = new CacheStats.Collector(0.02);
        int threadCount = 10;
        int hitsPerThread = 1000;

        Thread[] threads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < hitsPerThread; j++) {
                    collector.recordHit(j % 2 == 0);
                }
            });
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        CacheStats stats = collector.snapshot(0);
        assertEquals(threadCount * hitsPerThread, stats.hits());
    }
}

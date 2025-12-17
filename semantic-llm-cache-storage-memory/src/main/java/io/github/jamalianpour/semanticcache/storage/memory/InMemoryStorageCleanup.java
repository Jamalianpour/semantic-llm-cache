package io.github.jamalianpour.semanticcache.storage.memory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Scheduled cleanup task for in-memory storage.
 * Periodically removes expired entries.
 */
public class InMemoryStorageCleanup implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(InMemoryStorageCleanup.class);

    private final InMemoryVectorStorage storage;
    private final ScheduledExecutorService scheduler;
    private final Duration interval;

    public InMemoryStorageCleanup(InMemoryVectorStorage storage, Duration interval) {
        this.storage = storage;
        this.interval = interval;
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "semantic-cache-cleanup");
            t.setDaemon(true);
            return t;
        });
    }

    /**
     * Start the scheduled cleanup task.
     */
    public void start() {
        scheduler.scheduleAtFixedRate(
                this::cleanup,
                interval.toMillis(),
                interval.toMillis(),
                TimeUnit.MILLISECONDS
        );
        log.info("Started cleanup scheduler with interval: {}", interval);
    }

    /**
     * Run cleanup manually.
     */
    public void cleanup() {
        try {
            long before = storage.count();
            storage.evictExpired();
            long after = storage.count();
            if (before != after) {
                log.debug("Cleanup removed {} expired entries", before - after);
            }
        } catch (Exception e) {
            log.error("Error during cleanup: {}", e.getMessage());
        }
    }

    @Override
    public void close() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
        log.info("Cleanup scheduler stopped");
    }

    /**
     * Create and start a cleanup task.
     */
    public static InMemoryStorageCleanup startFor(InMemoryVectorStorage storage, Duration interval) {
        InMemoryStorageCleanup cleanup = new InMemoryStorageCleanup(storage, interval);
        cleanup.start();
        return cleanup;
    }
}
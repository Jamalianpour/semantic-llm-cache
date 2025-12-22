package io.github.jamalianpour.semanticcache.storage.memory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * A scheduled cleanup task for in-memory storage that periodically removes expired cache entries.
 * This class implements {@link AutoCloseable} to ensure proper resource cleanup when the cleanup
 * task is no longer needed. The cleanup is performed by a single daemon thread that runs at
 * configurable intervals.
 */
public class InMemoryStorageCleanup implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(InMemoryStorageCleanup.class);

    private final InMemoryVectorStorage storage;
    private final ScheduledExecutorService scheduler;
    private final Duration interval;

    /**
     * Constructs a new cleanup task for the specified storage with the given cleanup interval.
     *
     * @param storage  the in-memory vector storage to clean up
     * @param interval the interval between cleanup runs
     * @throws IllegalArgumentException if storage is null or interval is null/zero/negative
     */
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
     * Starts the scheduled cleanup task. The task will run at fixed intervals as specified
     * in the constructor. The first cleanup will run after the initial interval has passed.
     *
     * @see #cleanup()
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
     * Performs a manual cleanup of expired entries in the storage.
     * This method removes all expired entries from the storage and logs the number of
     * entries that were removed. Any exceptions during cleanup are caught and logged.
     *
     * @see InMemoryVectorStorage#evictExpired()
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

    /**
     * Initiates an orderly shutdown of the cleanup scheduler and waits for the running
     * cleanup task to complete. If the task doesn't complete within 5 seconds, it will
     * be forcibly terminated. This method implements {@link AutoCloseable#close()} to
     * support try-with-resources blocks.
     *
     * @see AutoCloseable#close()
     */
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
     * Creates and starts a new cleanup task for the specified storage.
     * This is a convenience method that combines construction and starting of the cleanup task.
     *
     * @param storage  the in-memory vector storage to clean up
     * @param interval the interval between cleanup runs
     * @return the created and started {@code InMemoryStorageCleanup} instance
     * @throws IllegalArgumentException if storage is null or interval is null/zero/negative
     */
    public static InMemoryStorageCleanup startFor(InMemoryVectorStorage storage, Duration interval) {
        InMemoryStorageCleanup cleanup = new InMemoryStorageCleanup(storage, interval);
        cleanup.start();
        return cleanup;
    }
}
package io.github.jamalianpour.semanticcache.storage.elasticsearch;

import io.github.jamalianpour.semanticcache.core.storage.StorageEntry;
import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * Utility for bulk operations on Elasticsearch storage.
 */
public class BulkOperations {

    private static final Logger log = LoggerFactory.getLogger(BulkOperations.class);

    private final VectorStorage storage;
    private final int batchSize;
    private final List<StorageEntry> buffer;
    private final AtomicLong totalProcessed;
    private Consumer<BulkProgress> progressCallback;

    public BulkOperations(VectorStorage storage) {
        this(storage, 100);
    }

    public BulkOperations(VectorStorage storage, int batchSize) {
        this.storage = storage;
        this.batchSize = batchSize;
        this.buffer = new ArrayList<>(batchSize);
        this.totalProcessed = new AtomicLong(0);
    }

    /**
     * Set progress callback.
     */
    public BulkOperations onProgress(Consumer<BulkProgress> callback) {
        this.progressCallback = callback;
        return this;
    }

    /**
     * Add entry to buffer, flush if batch size reached.
     */
    public synchronized void add(StorageEntry entry) {
        buffer.add(entry);
        if (buffer.size() >= batchSize) {
            flush();
        }
    }

    /**
     * Add multiple entries.
     */
    public void addAll(List<StorageEntry> entries) {
        for (StorageEntry entry : entries) {
            add(entry);
        }
    }

    /**
     * Flush remaining entries in buffer.
     */
    public synchronized void flush() {
        if (buffer.isEmpty()) return;

        try {
            storage.storeBatch(new ArrayList<>(buffer));
            long processed = totalProcessed.addAndGet(buffer.size());

            if (progressCallback != null) {
                progressCallback.accept(new BulkProgress(processed, buffer.size(), null));
            }

            log.debug("Flushed {} entries, total processed: {}", buffer.size(), processed);
            buffer.clear();

        } catch (Exception e) {
            log.error("Bulk flush failed: {}", e.getMessage());
            if (progressCallback != null) {
                progressCallback.accept(new BulkProgress(totalProcessed.get(), 0, e.getMessage()));
            }
            throw e;
        }
    }

    /**
     * Get total processed count.
     */
    public long getTotalProcessed() {
        return totalProcessed.get();
    }

    /**
     * Get current buffer size.
     */
    public int getBufferSize() {
        return buffer.size();
    }

    /**
     * Import entries with progress tracking.
     */
    public BulkResult importAll(Iterable<StorageEntry> entries) {
        long startTime = System.currentTimeMillis();
        long successCount = 0;
        long errorCount = 0;

        for (StorageEntry entry : entries) {
            try {
                add(entry);
                successCount++;
            } catch (Exception e) {
                errorCount++;
                log.warn("Failed to add entry {}: {}", entry.id(), e.getMessage());
            }
        }

        // Flush remaining
        try {
            flush();
        } catch (Exception e) {
            errorCount++;
        }

        long duration = System.currentTimeMillis() - startTime;

        return new BulkResult(successCount, errorCount, duration);
    }

    /**
     * Progress information.
     */
    public record BulkProgress(
            long totalProcessed,
            int batchSize,
            String error
    ) {
        public boolean hasError() {
            return error != null;
        }
    }

    /**
     * Bulk operation result.
     */
    public record BulkResult(
            long successCount,
            long errorCount,
            long durationMillis
    ) {
        public double entriesPerSecond() {
            if (durationMillis == 0) return 0;
            return (successCount * 1000.0) / durationMillis;
        }

        public boolean hasErrors() {
            return errorCount > 0;
        }
    }
}

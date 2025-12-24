package io.github.jamalianpour.semanticcache.storage.elasticsearch;

import io.github.jamalianpour.semanticcache.core.exception.StorageException;
import io.github.jamalianpour.semanticcache.core.storage.StorageEntry;
import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * A utility class for performing bulk operations on Elasticsearch storage with batching
 * and progress tracking capabilities. This class helps in efficiently processing large
 * numbers of {@link StorageEntry} objects by batching them together and handling
 * progress reporting.
 *
 * <p>Example usage:
 * <pre>{@code
 * BulkOperations bulkOps = new BulkOperations(storage, 100);
 * bulkOps.onProgress(progress -> {
 *     System.out.printf("Processed: %d%n", progress.totalProcessed());
 * });
 * bulkOps.importAll(entries);
 * }</pre>
 * </p>
 */
public class BulkOperations {

    private static final Logger log = LoggerFactory.getLogger(BulkOperations.class);

    private final VectorStorage storage;
    private final int batchSize;
    private final List<StorageEntry> buffer;
    private final AtomicLong totalProcessed;
    private Consumer<BulkProgress> progressCallback;

    /**
     * Creates a new BulkOperations instance with the specified storage and default batch size (100).
     *
     * @param storage the VectorStorage implementation to use for storing entries
     * @throws IllegalArgumentException if storage is null
     */
    public BulkOperations(VectorStorage storage) {
        this(storage, 100);
    }

    /**
     * Creates a new BulkOperations instance with the specified storage and batch size.
     *
     * @param storage the VectorStorage implementation to use for storing entries
     * @param batchSize the number of entries to process in each batch (must be positive)
     * @throws IllegalArgumentException if storage is null or batchSize is not positive
     */
    public BulkOperations(VectorStorage storage, int batchSize) {
        if (storage == null) {
            throw new IllegalArgumentException("Storage cannot be null");
        }
        if (batchSize <= 0) {
            throw new IllegalArgumentException("Batch size must be positive");
        }
        this.storage = storage;
        this.batchSize = batchSize;
        this.buffer = new ArrayList<>(batchSize);
        this.totalProcessed = new AtomicLong(0);
    }

    /**
     * Sets a callback to receive progress updates during bulk operations.
     * The callback will be invoked after each successful batch operation.
     *
     * @param callback the callback to receive progress updates
     * @return this BulkOperations instance for method chaining
     */
    public BulkOperations onProgress(Consumer<BulkProgress> callback) {
        this.progressCallback = callback;
        return this;
    }

    /**
     * Adds a single entry to the buffer. If the buffer reaches the configured batch size,
     * it will be automatically flushed to storage.
     *
     * @param entry the StorageEntry to add
     * @throws IllegalArgumentException if entry is null
     */
    public synchronized void add(StorageEntry entry) {
        buffer.add(entry);
        if (buffer.size() >= batchSize) {
            flush();
        }
    }

    /**
     * Adds multiple entries to the buffer. This is equivalent to calling {@link #add(StorageEntry)}
     * for each entry in the list.
     *
     * @param entries the list of StorageEntry objects to add
     * @throws IllegalArgumentException if entries is null or contains null elements
     */
    public void addAll(List<StorageEntry> entries) {
        for (StorageEntry entry : entries) {
            add(entry);
        }
    }

    /**
     * Forces a flush of any remaining entries in the buffer to storage.
     * This method is called automatically when the buffer reaches the batch size,
     * but can also be called manually to ensure all entries are persisted.
     *
     * @throws StorageException if there is an error writing to storage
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
     * Gets the total number of entries processed so far.
     *
     * @return the total number of entries processed
     */
    public long getTotalProcessed() {
        return totalProcessed.get();
    }

    /**
     * Gets the current number of entries in the buffer that have not yet been flushed.
     *
     * @return the current buffer size
     */
    public int getBufferSize() {
        return buffer.size();
    }

    /**
     * Imports all entries from the provided iterable, processing them in batches.
     * Progress can be tracked using the {@link #onProgress(Consumer)} method.
     *
     * @param entries the entries to import
     * @return a BulkResult containing statistics about the import operation
     * @throws IllegalArgumentException if entries is null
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
     * Represents the progress of a bulk operation, including the total number of
     * entries processed so far, the size of the last batch, and any error that occurred.
     */
    public record BulkProgress(
            /**
             * The total number of entries processed so far.
             */
            long totalProcessed,

            /**
             * The number of entries in the last processed batch.
             */
            int batchSize,

            /**
             * An error message if the last batch failed, or null if successful.
             */
            String error
    ) {
        /**
         * Returns whether the last batch operation resulted in an error.
         *
         * @return true if there was an error, false otherwise
         */
        public boolean hasError() {
            return error != null;
        }
    }

    /**
     * Represents the result of a bulk import operation, including success/error counts
     * and performance metrics.
     */
    public record BulkResult(
            /**
             * The number of entries successfully processed.
             */
            long successCount,

            /**
             * The number of entries that failed to process.
             */
            long errorCount,

            /**
             * The total time taken for the operation in milliseconds.
             */
            long durationMillis
    ) {
        /**
         * Calculates the processing rate in entries per second.
         *
         * @return the number of entries processed per second
         */
        public double entriesPerSecond() {
            if (durationMillis == 0) return 0;
            return (successCount * 1000.0) / durationMillis;
        }

        /**
         * Returns whether any errors occurred during processing.
         *
         * @return true if there were any errors, false otherwise
         */
        public boolean hasErrors() {
            return errorCount > 0;
        }
    }
}

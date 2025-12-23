package io.github.jamalianpour.semanticcache.storage.memory;


import io.github.jamalianpour.semanticcache.core.similarity.CosineSimilarity;
import io.github.jamalianpour.semanticcache.core.similarity.SimilarityEngine;
import io.github.jamalianpour.semanticcache.core.similarity.SimilarityResult;
import io.github.jamalianpour.semanticcache.core.storage.IndexConfig;
import io.github.jamalianpour.semanticcache.core.storage.StorageEntry;
import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory implementation of VectorStorage.
 * Suitable for development, testing, and small-scale deployments.
 */
public class InMemoryVectorStorage implements VectorStorage {

    private static final Logger log = LoggerFactory.getLogger(InMemoryVectorStorage.class);

    private final Map<String, StorageEntry> storage = new ConcurrentHashMap<>();
    private final SimilarityEngine similarityEngine;
    private final InMemoryStorageConfig config;

    /**
     * Creates an InMemoryVectorStorage with default configuration.
     */
    public InMemoryVectorStorage() {
        this(InMemoryStorageConfig.defaults());
    }

    /**
     * Creates an InMemoryVectorStorage with the specified configuration.
     *
     * @param config The storage configuration
     */
    public InMemoryVectorStorage(InMemoryStorageConfig config) {
        this.config = config;
        this.similarityEngine = CosineSimilarity.INSTANCE;
        log.info("Initialized in-memory vector storage with max entries: {}", config.maxEntries());
    }

    @Override
    public void store(StorageEntry entry) {
        Objects.requireNonNull(entry, "entry must not be null");

        // Check capacity and evict if necessary
        if (storage.size() >= config.maxEntries()) {
            evictOldest();
        }

        storage.put(entry.id(), entry);
        log.debug("Stored entry: {}", entry.id());
    }

    @Override
    public void storeBatch(List<StorageEntry> entries) {
        for (StorageEntry entry : entries) {
            store(entry);
        }
    }

    @Override
    public List<SimilarityResult> search(float[] queryVector, int topK, double minSimilarity) {
        return search(queryVector, topK, minSimilarity, null, null);
    }

    @Override
    public List<SimilarityResult> search(float[] queryVector, int topK, double minSimilarity, String namespace) {
        return search(queryVector, topK, minSimilarity, namespace, null);
    }

    @Override
    public List<SimilarityResult> search(float[] queryVector, int topK, double minSimilarity, String namespace, String contextHash) {
        Objects.requireNonNull(queryVector, "queryVector must not be null");

        Instant now = Instant.now();

        return storage.values().stream()
                // Filter by namespace
                .filter(entry -> namespace == null || namespace.equals(entry.namespace()))
                // Filter by context
                .filter(entry -> contextHash == null || contextHash.isEmpty() ||
                        contextHash.equals(entry.contextHash()) || entry.contextHash().isEmpty())
                // Filter expired entries
                .filter(entry -> entry.expiresAt() == null || entry.expiresAt().isAfter(now))
                // Calculate similarity
                .map(entry -> {
                    double similarity = similarityEngine.similarity(queryVector, entry.vector());
                    return new ScoredEntry(entry, similarity);
                })
                // Filter by minimum similarity
                .filter(scored -> scored.similarity >= minSimilarity)
                // Sort by similarity descending
                .sorted((a, b) -> Double.compare(b.similarity, a.similarity))
                // Take top K
                .limit(topK)
                // Map to SimilarityResult
                .map(scored -> new SimilarityResult(
                        scored.entry.id(),
                        scored.entry.query(),
                        scored.entry.response(),
                        scored.similarity,
                        scored.entry.metadata()
                ))
                .toList();
    }

    @Override
    public Optional<StorageEntry> get(String id) {
        StorageEntry entry = storage.get(id);
        if (entry != null && entry.expiresAt() != null && entry.expiresAt().isBefore(Instant.now())) {
            storage.remove(id);
            return Optional.empty();
        }
        return Optional.ofNullable(entry);
    }

    @Override
    public void delete(String id) {
        storage.remove(id);
        log.debug("Deleted entry: {}", id);
    }

    @Override
    public void deleteAll(Collection<String> ids) {
        ids.forEach(storage::remove);
        log.debug("Deleted {} entries", ids.size());
    }

    @Override
    public void deleteNamespace(String namespace) {
        List<String> idsToDelete = storage.values().stream()
                .filter(entry -> namespace.equals(entry.namespace()))
                .map(StorageEntry::id)
                .toList();

        deleteAll(idsToDelete);
        log.info("Deleted {} entries from namespace: {}", idsToDelete.size(), namespace);
    }

    @Override
    public void clear() {
        storage.clear();
        log.info("Cleared all entries from storage");
    }

    @Override
    public long count() {
        return storage.size();
    }

    @Override
    public long count(String namespace) {
        return storage.values().stream()
                .filter(entry -> namespace.equals(entry.namespace()))
                .count();
    }

    @Override
    public void createIndex(IndexConfig config) {
        // No-op for in-memory storage (brute-force search)
        log.debug("Index creation not required for in-memory storage");
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    /**
     * Removes all expired entries from storage.
     */
    public void evictExpired() {
        Instant now = Instant.now();
        List<String> expired = storage.values().stream()
                .filter(entry -> entry.expiresAt() != null && entry.expiresAt().isBefore(now))
                .map(StorageEntry::id)
                .toList();

        deleteAll(expired);
        if (!expired.isEmpty()) {
            log.info("Evicted {} expired entries", expired.size());
        }
    }

    private void evictOldest() {
        // Find and remove the oldest entry
        storage.values().stream()
                .min(Comparator.comparing(StorageEntry::createdAt))
                .ifPresent(oldest -> {
                    storage.remove(oldest.id());
                    log.debug("Evicted oldest entry: {}", oldest.id());
                });
    }

    /**
     * Returns all entries in storage (for debugging/testing).
     *
     * @return An unmodifiable collection of all entries
     */
    public Collection<StorageEntry> getAllEntries() {
        return Collections.unmodifiableCollection(storage.values());
    }

    private record ScoredEntry(StorageEntry entry, double similarity) {
    }
}

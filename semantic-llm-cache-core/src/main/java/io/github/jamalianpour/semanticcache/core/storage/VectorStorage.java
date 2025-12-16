package io.github.jamalianpour.semanticcache.core.storage;

import io.github.jamalianpour.semanticcache.core.similarity.SimilarityResult;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Storage backend for vector embeddings.
 */
public interface VectorStorage {

    /**
     * Store a vector entry.
     */
    void store(StorageEntry entry);

    /**
     * Store multiple entries in batch.
     */
    void storeBatch(List<StorageEntry> entries);

    /**
     * Search for similar vectors.
     */
    List<SimilarityResult> search(float[] queryVector, int topK, double minSimilarity);

    /**
     * Search within a namespace.
     */
    List<SimilarityResult> search(float[] queryVector, int topK, double minSimilarity, String namespace);

    /**
     * Search within a namespace and context.
     */
    List<SimilarityResult> search(float[] queryVector, int topK, double minSimilarity, String namespace, String contextHash);

    /**
     * Get entry by ID.
     */
    Optional<StorageEntry> get(String id);

    /**
     * Delete entry by ID.
     */
    void delete(String id);

    /**
     * Delete multiple entries.
     */
    void deleteAll(Collection<String> ids);

    /**
     * Delete all entries in a namespace.
     */
    void deleteNamespace(String namespace);

    /**
     * Clear all entries.
     */
    void clear();

    /**
     * Get total entry count.
     */
    long count();

    /**
     * Get entry count in namespace.
     */
    long count(String namespace);

    /**
     * Create or update vector index.
     */
    void createIndex(IndexConfig config);

    /**
     * Check if storage is available.
     */
    boolean isAvailable();
}

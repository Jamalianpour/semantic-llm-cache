package io.github.jamalianpour.semanticcache.core.storage;

import io.github.jamalianpour.semanticcache.core.exception.StorageException;
import io.github.jamalianpour.semanticcache.core.similarity.SimilarityResult;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Storage backend for vector embeddings.
 */
public interface VectorStorage {

    /**
     * Stores a single vector entry in the storage.
     *
     * @param entry The storage entry containing the vector and associated metadata.
     *              Must not be null and must have a valid vector and ID.
     * @throws IllegalArgumentException if the entry is null, or if required fields are missing
     * @throws StorageException if there is an error storing the entry
     */
    void store(StorageEntry entry);

    /**
     * Stores multiple vector entries in a single batch operation, which is typically more efficient
     * than storing entries individually.
     *
     * @param entries The list of storage entries to store. The list must not be null,
     *                but may be empty. Each entry must be valid.
     * @throws IllegalArgumentException if entries list is null or contains invalid entries
     * @throws StorageException if there is an error during batch storage
     */
    void storeBatch(List<StorageEntry> entries);

    /**
     * Searches for vectors that are semantically similar to the query vector across all namespaces.
     *
     * @param queryVector The query vector to compare against stored vectors. Must not be null
     *                   and must match the expected dimensionality of stored vectors.
     * @param topK The maximum number of similar results to return. Must be a positive integer.
     * @param minSimilarity The minimum similarity score (0.0 to 1.0) for results to be included.
     * @return A list of similarity results, ordered by descending similarity score.
     *         Returns an empty list if no matches meet the minimum similarity threshold.
     * @throws IllegalArgumentException if queryVector is null or empty, or if topK is not positive,
     *                                  or if minSimilarity is not in range [0.0, 1.0]
     * @throws StorageException if there is an error during the search operation
     */
    List<SimilarityResult> search(float[] queryVector, int topK, double minSimilarity);

    /**
     * Searches for similar vectors within a specific namespace.
     *
     * @param queryVector The query vector to compare against stored vectors.
     * @param topK The maximum number of similar results to return.
     * @param minSimilarity The minimum similarity score (0.0 to 1.0) for results.
     * @param namespace The namespace to search within. Must not be null or empty.
     * @return A list of similarity results from the specified namespace, ordered by score.
     * @throws IllegalArgumentException if namespace is null or empty, or other parameters are invalid
     * @throws StorageException if there is an error during the search operation
     */
    List<SimilarityResult> search(float[] queryVector, int topK, double minSimilarity, String namespace);

    /**
     * Performs a context-aware similarity search within a specific namespace.
     * The context hash is used to filter results to only those that share the same context.
     *
     * @param queryVector The query vector to compare against stored vectors.
     * @param topK The maximum number of similar results to return.
     * @param minSimilarity The minimum similarity score (0.0 to 1.0) for results.
     * @param namespace The namespace to search within. Must not be null or empty.
     * @param contextHash The context hash to filter results by. Must not be null.
     * @return A list of similarity results matching the context, ordered by score.
     * @throws IllegalArgumentException if any parameter is invalid
     * @throws StorageException if there is an error during the search operation
     */
    List<SimilarityResult> search(float[] queryVector, int topK, double minSimilarity, String namespace, String contextHash);

    /**
     * Retrieves a storage entry by its unique identifier.
     *
     * @param id The unique identifier of the entry to retrieve.
     * @return An Optional containing the StorageEntry if found, or empty if no entry exists with the given ID.
     * @throws IllegalArgumentException if id is null or empty
     * @throws StorageException if there is an error retrieving the entry
     */
    Optional<StorageEntry> get(String id);

    /**
     * Deletes a single entry from the storage by its ID.
     *
     * @param id The unique identifier of the entry to delete.
     * @throws IllegalArgumentException if id is null or empty
     * @throws StorageException if there is an error during deletion
     */
    void delete(String id);

    /**
     * Deletes multiple entries in a batch operation.
     *
     * @param ids The collection of entry IDs to delete. The collection must not be null,
     *            but may be empty. Null values within the collection are not allowed.
     * @throws IllegalArgumentException if ids is null or contains null values
     * @throws StorageException if there is an error during batch deletion
     */
    void deleteAll(Collection<String> ids);

    /**
     * Deletes all entries within a specific namespace.
     *
     * @param namespace The namespace to clear. Must not be null or empty.
     * @throws IllegalArgumentException if namespace is null or empty
     * @throws StorageException if there is an error during namespace deletion
     */
    void deleteNamespace(String namespace);

    /**
     * Removes all entries from the storage, effectively resetting it to its initial state.
     * Use with caution as this operation cannot be undone.
     *
     * @throws StorageException if there is an error during the clear operation
     */
    void clear();

    /**
     * Returns the total number of entries currently stored across all namespaces.
     *
     * @return The total entry count, or 0 if the storage is empty.
     * @throws StorageException if the count cannot be determined
     */
    long count();

    /**
     * Returns the number of entries in a specific namespace.
     *
     * @param namespace The namespace to count entries in. Must not be null or empty.
     * @return The number of entries in the namespace, or 0 if the namespace doesn't exist.
     * @throws IllegalArgumentException if namespace is null or empty
     * @throws StorageException if the count cannot be determined
     */
    long count(String namespace);

    /**
     * Creates or updates the vector index with the specified configuration.
     * This operation may be resource-intensive and could block other operations.
     *
     * @param config The index configuration containing parameters for index creation.
     *               Must not be null.
     * @throws IllegalArgumentException if config is null or contains invalid parameters
     * @throws UnsupportedOperationException if the storage implementation doesn't support indexing
     * @throws StorageException if there is an error creating or updating the index
     */
    void createIndex(IndexConfig config);

    /**
     * Checks if the storage backend is available and ready to accept operations.
     * This should verify connectivity and any required resources.
     *
     * @return true if the storage is available and ready, false otherwise
     */
    boolean isAvailable();
}

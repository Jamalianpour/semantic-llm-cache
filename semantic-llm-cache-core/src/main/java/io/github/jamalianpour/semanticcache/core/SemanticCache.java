package io.github.jamalianpour.semanticcache.core;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Main interface for semantic caching operations.
 *
 * <p>This interface defines the contract for a semantic cache that can store and retrieve
 * responses based on semantic similarity of queries, in addition to exact matches.
 * It supports both single and batch operations, as well as cache management features.
 */
public interface SemanticCache {

    /**
     * Retrieves a cached response for the given query using semantic similarity.
     * If no semantically similar match is found above the configured threshold,
     * returns an empty Optional.
     *
     * @param query The input query to search for in the cache
     * @return An Optional containing the cache hit if a match is found, empty otherwise
     * @throws NullPointerException if the query is null
     */
    Optional<CacheHit> get(String query);

    /**
     * Retrieves a cached response for the given key, which may include additional
     * context for the query.
     *
     * @param key The cache key containing the query and optional context
     * @return An Optional containing the cache hit if a match is found, empty otherwise
     * @throws NullPointerException if the key is null
     */
    Optional<CacheHit> get(CacheKey key);

    /**
     * Performs batch lookup of multiple queries in a single operation.
     * The results will be returned in the same order as the input collection.
     *
     * @param queries Collection of queries to look up
     * @return A map where each key is a query from the input and the value is
     *         an Optional containing the cache hit if found
     * @throws NullPointerException if the queries collection is null or contains null elements
     */
    Map<String, Optional<CacheHit>> getAll(Collection<String> queries);

    /**
     * Stores a query-response pair in the cache with default metadata.
     *
     * @param query The query to cache
     * @param response The response to cache
     * @throws NullPointerException if either query or response is null
     */
    void put(String query, String response);

    /**
     * Stores a query-response pair with additional context in the cache.
     *
     * @param key The cache key containing the query and optional context
     * @param response The response to cache
     * @throws NullPointerException if either key or response is null
     */
    void put(CacheKey key, String response);

    /**
     * Stores a query-response pair with custom metadata in the cache.
     *
     * @param query The query to cache
     * @param response The response to cache
     * @param metadata Additional metadata to store with the cache entry
     * @throws NullPointerException if any parameter is null
     */
    void put(String query, String response, Map<String, String> metadata);

    /**
     * Stores multiple query-response pairs in the cache in a batch operation.
     *
     * @param entries Map of queries to their corresponding responses
     * @throws NullPointerException if the entries map is null or contains null keys/values
     */
    void putAll(Map<String, String> entries);

    /**
     * Removes the exact match for the given query from the cache.
     * Has no effect if the query is not found in the cache.
     *
     * @param query The query to remove from the cache
     * @throws NullPointerException if the query is null
     */
    void evict(String query);

    /**
     * Removes all entries that are semantically similar to the given query
     * above the specified similarity threshold.
     *
     * @param query The query to find similar entries for
     * @param threshold The minimum similarity score (0.0 to 1.0) for entries to be removed
     * @throws NullPointerException if the query is null
     * @throws IllegalArgumentException if threshold is not between 0.0 and 1.0
     */
    void evictSimilar(String query, double threshold);

    /**
     * Removes all entries from this cache.
     * The cache will be empty after this call returns.
     */
    void clear();

    /**
     * Triggers eviction of expired entries from the cache.
     * The exact behavior depends on the implementation and underlying storage.
     */
    void evictExpired();

    /**
     * Returns the current number of entries in the cache.
     * This count may be an estimate depending on the implementation.
     *
     * @return The number of entries in the cache
     */
    long size();

    /**
     * Returns statistics about the cache's performance and usage.
     *
     * @return A CacheStats object containing various cache statistics
     */
    CacheStats getStats();

    /**
     * Pre-populates the cache with the provided entries.
     * This is typically used during application startup to warm up the cache.
     *
     * @param entries Collection of cache entries to pre-load
     * @throws NullPointerException if the entries collection is null or contains null elements
     */
    void warmup(Collection<CacheEntry> entries);

    /**
     * Returns a view of this cache that operates within the specified namespace.
     * If a cache with the given namespace doesn't exist, it will be created.
     *
     * @param namespace The namespace for the cache view
     * @return A SemanticCache instance scoped to the specified namespace
     * @throws NullPointerException if the namespace is null
     * @throws IllegalArgumentException if the namespace is empty
     */
    SemanticCache namespace(String namespace);

    /**
     * Returns the namespace of this cache instance.
     *
     * @return The namespace of this cache, never null
     */
    String getNamespace();

    /**
     * Wraps a function with caching behavior. The function will only be called
     * if the result is not found in the cache.
     *
     * @param <T> The type of the function's result
     * @param function The function to wrap with caching
     * @param serializer Function to convert the result to a string for caching
     * @param deserializer Function to convert a cached string back to the result type
     * @return A new function that caches results of the original function
     * @throws NullPointerException if any parameter is null
     */
    default <T> Function<String, T> wrap(Function<String, T> function, Function<T, String> serializer, Function<String, T> deserializer) {
        return query -> {
            Optional<CacheHit> hit = get(query);
            if (hit.isPresent()) {
                return deserializer.apply(hit.get().response());
            }
            T result = function.apply(query);
            put(query, serializer.apply(result));
            return result;
        };
    }

    /**
     * Creates a new builder for constructing a SemanticCache instance.
     *
     * @return A new Builder instance
     */
    static Builder builder() {
        return new DefaultSemanticCacheBuilder();
    }
}

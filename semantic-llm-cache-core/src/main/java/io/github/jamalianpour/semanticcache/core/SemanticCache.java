package io.github.jamalianpour.semanticcache.core;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Main interface for semantic caching operations.
 */
public interface SemanticCache {

    /**
     * Get cached response for a query using semantic similarity.
     */
    Optional<CacheHit> get(String query);

    /**
     * Get cached response for a key with context.
     */
    Optional<CacheHit> get(CacheKey key);

    /**
     * Batch get for multiple queries.
     */
    Map<String, Optional<CacheHit>> getAll(Collection<String> queries);

    /**
     * Store a query-response pair.
     */
    void put(String query, String response);

    /**
     * Store a query-response pair with context.
     */
    void put(CacheKey key, String response);

    /**
     * Store a query-response pair with metadata.
     */
    void put(String query, String response, Map<String, String> metadata);

    /**
     * Batch store multiple entries.
     */
    void putAll(Map<String, String> entries);

    /**
     * Remove exact match for query.
     */
    void evict(String query);

    /**
     * Remove all entries similar to query above threshold.
     */
    void evictSimilar(String query, double threshold);

    /**
     * Clear all entries in this cache.
     */
    void clear();

    /**
     * Remove expired entries.
     */
    void evictExpired();

    /**
     * Get current cache size.
     */
    long size();

    /**
     * Get cache statistics.
     */
    CacheStats getStats();

    /**
     * Pre-warm cache with entries.
     */
    void warmup(Collection<CacheEntry> entries);

    /**
     * Get or create a namespace-scoped cache.
     */
    SemanticCache namespace(String namespace);

    /**
     * Get the namespace of this cache.
     */
    String getNamespace();

    /**
     * Wrap a function with caching.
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
     * Builder for creating SemanticCache instances.
     */
    static Builder builder() {
        return new DefaultSemanticCacheBuilder();
    }
}

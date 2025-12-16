package io.github.jamalianpour.semanticcache.core;

import java.util.Collection;

/**
 * Manager for creating and accessing semantic caches.
 */
public interface SemanticCacheManager {

    /**
     * Get or create a cache with default configuration.
     */
    SemanticCache getCache(String namespace);

    /**
     * Get or create a cache with specific configuration.
     */
    SemanticCache getCache(String namespace, CacheConfig config);

    /**
     * Get the default cache.
     */
    SemanticCache getDefaultCache();

    /**
     * Get all managed cache namespaces.
     */
    Collection<String> getCacheNames();

    /**
     * Remove a cache by namespace.
     */
    void destroyCache(String namespace);

    /**
     * Get aggregated stats across all caches.
     */
    CacheStats getAggregatedStats();
}

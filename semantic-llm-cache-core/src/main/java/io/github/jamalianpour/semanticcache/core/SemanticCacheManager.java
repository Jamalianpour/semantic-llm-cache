package io.github.jamalianpour.semanticcache.core;

import java.util.Collection;

/**
 * Manager for creating, accessing, and managing multiple {@link SemanticCache} instances.
 * This interface provides a way to manage caches with different namespaces and configurations.
 */
public interface SemanticCacheManager {

    /**
     * Gets an existing cache with the specified namespace or creates a new one
     * using the default configuration if it doesn't exist.
     *
     * @param namespace The namespace of the cache to retrieve or create
     * @return The existing or newly created cache instance
     * @throws IllegalArgumentException if the namespace is null or empty
     */
    SemanticCache getCache(String namespace);

    /**
     * Gets an existing cache with the specified namespace or creates a new one
     * with the provided configuration if it doesn't exist.
     *
     * @param namespace The namespace of the cache to retrieve or create
     * @param config The configuration to use if a new cache needs to be created
     * @return The existing or newly created cache instance
     * @throws IllegalArgumentException if the namespace is null or empty
     * @throws NullPointerException if the config parameter is null
     */
    SemanticCache getCache(String namespace, CacheConfig config);

    /**
     * Gets the default cache instance. The default cache uses the default namespace
     * and configuration.
     *
     * @return The default cache instance
     */
    SemanticCache getDefaultCache();

    /**
     * Returns a collection of names of all currently managed caches.
     * The collection is a snapshot and will not reflect subsequent changes.
     *
     * @return An unmodifiable collection of cache names
     */
    Collection<String> getCacheNames();

    /**
     * Removes and destroys the cache with the specified namespace.
     * If the cache doesn't exist, this method has no effect.
     *
     * @param namespace The namespace of the cache to destroy
     * @throws IllegalArgumentException if the namespace is null or empty
     */
    void destroyCache(String namespace);

    /**
     * Returns aggregated statistics across all managed caches.
     * The statistics include combined metrics such as hit/miss rates,
     * total size, and cost savings.
     *
     * @return Aggregated cache statistics
     */
    CacheStats getAggregatedStats();
}
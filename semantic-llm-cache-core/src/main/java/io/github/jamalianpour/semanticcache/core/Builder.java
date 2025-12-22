package io.github.jamalianpour.semanticcache.core;

import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;
import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;

/**
 * Builder interface for SemanticCache.
 */
public interface Builder {

    /**
     * Sets the embedding provider to be used for generating vector embeddings of cache keys.
     *
     * @param provider The embedding provider implementation
     * @return This builder instance for method chaining
     */
    Builder embeddingProvider(EmbeddingProvider provider);

    /**
     * Sets the vector storage to be used for storing and querying vector embeddings.
     *
     * @param storage The vector storage implementation
     * @return This builder instance for method chaining
     */
    Builder storage(VectorStorage storage);

    /**
     * Sets the cache configuration.
     *
     * @param config The cache configuration containing settings like TTL, eviction policy, etc.
     * @return This builder instance for method chaining
     */
    Builder config(CacheConfig config);

    /**
     * Sets the namespace for the cache. This can be used to isolate different caches
     * within the same application.
     *
     * @param namespace The namespace identifier
     * @return This builder instance for method chaining
     */
    Builder namespace(String namespace);

    /**
     * Builds and returns a new instance of SemanticCache with the configured settings.
     *
     * @return A new instance of SemanticCache
     * @throws IllegalStateException if required components (like embedding provider or storage) are not configured
     */
    SemanticCache build();
}

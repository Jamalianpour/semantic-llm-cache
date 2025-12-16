package io.github.jamalianpour.semanticcache.core;


import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;
import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;

import java.util.Objects;

/**
 * Default builder implementation for SemanticCache.
 */
public class DefaultSemanticCacheBuilder implements Builder {

    private EmbeddingProvider embeddingProvider;
    private VectorStorage storage;
    private CacheConfig config = CacheConfig.defaults();
    private String namespace = "default";

    @Override
    public Builder embeddingProvider(EmbeddingProvider provider) {
        this.embeddingProvider = provider;
        return this;
    }

    @Override
    public Builder storage(VectorStorage storage) {
        this.storage = storage;
        return this;
    }

    @Override
    public Builder config(CacheConfig config) {
        this.config = config;
        return this;
    }

    @Override
    public Builder namespace(String namespace) {
        this.namespace = namespace;
        return this;
    }

    @Override
    public SemanticCache build() {
        Objects.requireNonNull(embeddingProvider, "embeddingProvider is required");
        Objects.requireNonNull(storage, "storage is required");
        return new DefaultSemanticCache(embeddingProvider, storage, config, namespace);
    }
}
package io.github.jamalianpour.semanticcache.core;

import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;
import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;

/**
 * Builder interface for SemanticCache.
 */
public interface Builder {

    Builder embeddingProvider(EmbeddingProvider provider);

    Builder storage(VectorStorage storage);

    Builder config(CacheConfig config);

    Builder namespace(String namespace);

    SemanticCache build();
}

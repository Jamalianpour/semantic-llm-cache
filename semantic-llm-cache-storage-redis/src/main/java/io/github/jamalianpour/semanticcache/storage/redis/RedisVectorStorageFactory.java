package io.github.jamalianpour.semanticcache.storage.redis;

import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;

/**
 * Factory for creating Redis vector storage instances.
 */
public final class RedisVectorStorageFactory {

    private RedisVectorStorageFactory() {
    }

    /**
     * Create with default configuration (localhost:6379).
     */
    public static VectorStorage create() {
        return new RedisVectorStorage(RedisStorageConfig.builder().build());
    }

    /**
     * Create with Redis URI.
     */
    public static VectorStorage create(String uri) {
        return new RedisVectorStorage(
                RedisStorageConfig.builder()
                        .uri(uri)
                        .build()
        );
    }

    /**
     * Create with URI and dimensions.
     */
    public static VectorStorage create(String uri, int dimensions) {
        return new RedisVectorStorage(
                RedisStorageConfig.builder()
                        .uri(uri)
                        .dimensions(dimensions)
                        .build()
        );
    }

    /**
     * Create with URI, index name, and dimensions.
     */
    public static VectorStorage create(String uri, String indexName, int dimensions) {
        return new RedisVectorStorage(
                RedisStorageConfig.builder()
                        .uri(uri)
                        .indexName(indexName)
                        .dimensions(dimensions)
                        .build()
        );
    }

    /**
     * Create with custom configuration.
     */
    public static VectorStorage create(RedisStorageConfig config) {
        return new RedisVectorStorage(config);
    }

    /**
     * Create optimized for high throughput (FLAT index).
     */
    public static VectorStorage createHighThroughput(String uri, int dimensions) {
        return new RedisVectorStorage(
                RedisStorageConfig.builder()
                        .uri(uri)
                        .dimensions(dimensions)
                        .indexAlgorithm(RedisStorageConfig.IndexAlgorithm.FLAT)
                        .build()
        );
    }

    /**
     * Create optimized for large datasets (HNSW index with tuned parameters).
     */
    public static VectorStorage createLargeScale(String uri, int dimensions) {
        return new RedisVectorStorage(
                RedisStorageConfig.builder()
                        .uri(uri)
                        .dimensions(dimensions)
                        .indexAlgorithm(RedisStorageConfig.IndexAlgorithm.HNSW)
                        .hnswM(32)
                        .hnswEfConstruction(400)
                        .hnswEfRuntime(20)
                        .build()
        );
    }
}

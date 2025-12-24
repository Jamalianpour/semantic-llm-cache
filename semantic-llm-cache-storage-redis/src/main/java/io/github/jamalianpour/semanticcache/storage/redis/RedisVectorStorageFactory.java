package io.github.jamalianpour.semanticcache.storage.redis;

import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;

/**
 * Factory class for creating and configuring {@link RedisVectorStorage} instances.
 * This factory provides various convenience methods to create Redis vector storage
 * with different configurations, including default settings, custom URIs, and
 * performance-optimized presets.
 *
 * <p>Example usage:
 * <pre>{@code
 * // Basic usage with default settings
 * VectorStorage storage1 = RedisVectorStorageFactory.create();
 *
 * // With custom Redis URI
 * VectorStorage storage2 = RedisVectorStorageFactory.create("redis://localhost:6379");
 *
 * // With custom dimensions
 * VectorStorage storage3 = RedisVectorStorageFactory.create("redis://localhost:6379", 768);
 * }</pre>
 *
 * @see RedisVectorStorage
 * @see RedisStorageConfig
 */
public final class RedisVectorStorageFactory {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private RedisVectorStorageFactory() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * Creates a new {@link VectorStorage} instance with default configuration.
     * Uses Redis server at localhost:6379 with default settings.
     *
     * @return a new VectorStorage instance with default configuration
     * @see RedisStorageConfig#builder()
     */
    public static VectorStorage create() {
        return new RedisVectorStorage(RedisStorageConfig.builder().build());
    }

    /**
     * Creates a new {@link VectorStorage} instance with the specified Redis URI.
     *
     * @param uri the Redis connection URI (e.g., "redis://localhost:6379")
     * @return a new VectorStorage instance connected to the specified Redis server
     * @throws IllegalArgumentException if the provided URI is invalid
     */
    public static VectorStorage create(String uri) {
        return new RedisVectorStorage(
                RedisStorageConfig.builder()
                        .uri(uri)
                        .build()
        );
    }

    /**
     * Creates a new {@link VectorStorage} instance with the specified Redis URI and vector dimensions.
     *
     * @param uri the Redis connection URI (e.g., "redis://localhost:6379")
     * @param dimensions the number of dimensions for the vector space
     * @return a new VectorStorage instance with the specified configuration
     * @throws IllegalArgumentException if the provided URI is invalid or dimensions are not positive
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
     * Creates a new {@link VectorStorage} instance with the specified Redis URI, index name, and vector dimensions.
     *
     * @param uri the Redis connection URI (e.g., "redis://localhost:6379")
     * @param indexName the name of the Redis index to use
     * @param dimensions the number of dimensions for the vector space
     * @return a new VectorStorage instance with the specified configuration
     * @throws IllegalArgumentException if any of the parameters are invalid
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
     * Creates a new {@link VectorStorage} instance with a custom configuration.
     *
     * @param config the Redis storage configuration to use
     * @return a new VectorStorage instance with the specified configuration
     * @throws IllegalArgumentException if the provided configuration is invalid
     * @throws NullPointerException if the configuration is null
     */
    public static VectorStorage create(RedisStorageConfig config) {
        return new RedisVectorStorage(config);
    }

    /**
     * Creates a new {@link VectorStorage} instance optimized for high throughput.
     * <p>
     * This configuration uses the FLAT index algorithm which provides exact nearest neighbor search
     * with maximum accuracy but higher memory usage. Suitable for smaller datasets where accuracy
     * is more important than query speed.
     *
     * @param uri the Redis connection URI (e.g., "redis://localhost:6379")
     * @param dimensions the number of dimensions for the vector space
     * @return a new VectorStorage instance optimized for high throughput
     * @throws IllegalArgumentException if the provided parameters are invalid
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
     * Creates a new {@link VectorStorage} instance optimized for large datasets.
     * <p>
     * This configuration uses the HNSW (Hierarchical Navigable Small World) index algorithm
     * with tuned parameters for better performance with large vector datasets. It provides
     * approximate nearest neighbor search with good balance between accuracy and speed.
     *
     * <p>Configuration details:
     * <ul>
     *   <li>HNSW index algorithm</li>
     *   <li>M (max connections per layer): 32</li>
     *   <li>ef_construction (construction time search scope): 400</li>
     *   <li>ef_runtime (query time search scope): 20</li>
     * </ul>
     *
     * @param uri the Redis connection URI (e.g., "redis://localhost:6379")
     * @param dimensions the number of dimensions for the vector space
     * @return a new VectorStorage instance optimized for large datasets
     * @throws IllegalArgumentException if the provided parameters are invalid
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

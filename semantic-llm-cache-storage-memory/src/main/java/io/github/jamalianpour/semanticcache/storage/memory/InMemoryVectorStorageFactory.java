package io.github.jamalianpour.semanticcache.storage.memory;

import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;

/**
 * A factory class for creating and configuring instances of {@link InMemoryVectorStorage}.
 * This factory provides convenience methods for creating in-memory vector storage
 * with different configurations, suitable for development, testing, or production use cases
 * where an in-memory cache is appropriate.
 */
public final class InMemoryVectorStorageFactory {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private InMemoryVectorStorageFactory() {}

    /**
     * Creates a new in-memory vector storage instance with default configuration.
     * The default configuration is suitable for most development and testing scenarios.
     *
     * @return a new {@link VectorStorage} instance with default settings
     */
    public static VectorStorage create() {
        return new InMemoryVectorStorage();
    }

    /**
     * Creates a new in-memory vector storage instance with the provided configuration.
     *
     * @param config the configuration to use for the storage instance
     * @return a new {@link VectorStorage} instance with the specified configuration
     * @throws IllegalArgumentException if the provided configuration is null
     */
    public static VectorStorage create(InMemoryStorageConfig config) {
        return new InMemoryVectorStorage(config);
    }

    /**
     * Creates a new in-memory vector storage instance with a maximum entry limit.
     * This is useful for controlling memory usage in scenarios where the cache size
     * needs to be bounded.
     *
     * @param maxEntries the maximum number of entries the storage can hold before
     *                  eviction occurs (must be positive)
     * @return a new {@link VectorStorage} instance with the specified entry limit
     * @throws IllegalArgumentException if maxEntries is not positive
     */
    public static VectorStorage create(long maxEntries) {
        return new InMemoryVectorStorage(
                InMemoryStorageConfig.builder()
                        .maxEntries(maxEntries)
                        .build()
        );
    }
}
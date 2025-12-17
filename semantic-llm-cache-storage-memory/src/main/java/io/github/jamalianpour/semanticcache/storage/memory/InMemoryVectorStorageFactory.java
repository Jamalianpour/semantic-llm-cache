package io.github.jamalianpour.semanticcache.storage.memory;

import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;

/**
 * Factory for creating InMemoryVectorStorage instances.
 */
public final class InMemoryVectorStorageFactory {

    private InMemoryVectorStorageFactory() {
    }

    /**
     * Create with default configuration.
     */
    public static VectorStorage create() {
        return new InMemoryVectorStorage();
    }

    /**
     * Create with custom configuration.
     */
    public static VectorStorage create(InMemoryStorageConfig config) {
        return new InMemoryVectorStorage(config);
    }

    /**
     * Create with max entries limit.
     */
    public static VectorStorage create(long maxEntries) {
        return new InMemoryVectorStorage(
                InMemoryStorageConfig.builder()
                        .maxEntries(maxEntries)
                        .build()
        );
    }
}
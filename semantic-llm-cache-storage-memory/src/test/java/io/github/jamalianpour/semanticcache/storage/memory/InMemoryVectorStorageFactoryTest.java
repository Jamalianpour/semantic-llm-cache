package io.github.jamalianpour.semanticcache.storage.memory;

import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("In-Memory Vector Storage Factory Tests")
class InMemoryVectorStorageFactoryTest {

    @Test
    @DisplayName("Should create storage with default config")
    void shouldCreateStorageWithDefaultConfig() {
        VectorStorage storage = InMemoryVectorStorageFactory.create();

        assertNotNull(storage);
        assertTrue(storage instanceof InMemoryVectorStorage);
        assertTrue(storage.isAvailable());
    }

    @Test
    @DisplayName("Should create storage with custom config")
    void shouldCreateStorageWithCustomConfig() {
        InMemoryStorageConfig config = InMemoryStorageConfig.builder()
            .maxEntries(1000)
            .build();

        VectorStorage storage = InMemoryVectorStorageFactory.create(config);

        assertNotNull(storage);
        assertTrue(storage instanceof InMemoryVectorStorage);
    }

    @Test
    @DisplayName("Should create storage with max entries limit")
    void shouldCreateStorageWithMaxEntriesLimit() {
        VectorStorage storage = InMemoryVectorStorageFactory.create(500);

        assertNotNull(storage);
        assertTrue(storage instanceof InMemoryVectorStorage);
    }
}

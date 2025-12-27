package io.github.jamalianpour.semanticcache.storage.memory;

import io.github.jamalianpour.semanticcache.core.similarity.SimilarityResult;
import io.github.jamalianpour.semanticcache.core.storage.StorageEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("In-Memory Vector Storage Tests")
class InMemoryVectorStorageTest {

    private InMemoryVectorStorage storage;

    @BeforeEach
    void setUp() {
        storage = new InMemoryVectorStorage(
            InMemoryStorageConfig.builder()
                .maxEntries(100)
                .build()
        );
    }

    @Test
    @DisplayName("Should store and retrieve entry")
    void shouldStoreAndRetrieveEntry() {
        StorageEntry entry = createEntry("id-1", new float[]{1.0f, 0.0f, 0.0f});

        storage.store(entry);
        Optional<StorageEntry> result = storage.get("id-1");

        assertTrue(result.isPresent());
        assertEquals("id-1", result.get().id());
    }

    @Test
    @DisplayName("Should return empty for non-existent entry")
    void shouldReturnEmptyForNonExistentEntry() {
        Optional<StorageEntry> result = storage.get("non-existent");

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should find similar vectors")
    void shouldFindSimilarVectors() {
        storage.store(createEntry("id-1", new float[]{1.0f, 0.0f, 0.0f}));
        storage.store(createEntry("id-2", new float[]{0.9f, 0.1f, 0.0f}));
        storage.store(createEntry("id-3", new float[]{0.0f, 1.0f, 0.0f}));

        float[] queryVector = {1.0f, 0.0f, 0.0f};
        List<SimilarityResult> results = storage.search(queryVector, 2, 0.8);

        assertEquals(2, results.size());
        assertEquals("id-1", results.get(0).id()); // Most similar
        assertEquals(1.0, results.get(0).similarity(), 0.001);
    }

    @Test
    @DisplayName("Should respect minimum similarity threshold")
    void shouldRespectMinSimilarityThreshold() {
        storage.store(createEntry("id-1", new float[]{1.0f, 0.0f, 0.0f}));
        storage.store(createEntry("id-2", new float[]{0.0f, 1.0f, 0.0f})); // Orthogonal

        float[] queryVector = {1.0f, 0.0f, 0.0f};
        List<SimilarityResult> results = storage.search(queryVector, 10, 0.5);

        assertEquals(1, results.size());
        assertEquals("id-1", results.get(0).id());
    }

    @Test
    @DisplayName("Should filter by namespace")
    void shouldFilterByNamespace() {
        storage.store(createEntryWithNamespace("id-1", new float[]{1.0f, 0.0f, 0.0f}, "ns1"));
        storage.store(createEntryWithNamespace("id-2", new float[]{1.0f, 0.0f, 0.0f}, "ns2"));

        float[] queryVector = {1.0f, 0.0f, 0.0f};
        List<SimilarityResult> results = storage.search(queryVector, 10, 0.5, "ns1");

        assertEquals(1, results.size());
        assertEquals("id-1", results.get(0).id());
    }

    @Test
    @DisplayName("Should filter by context hash")
    void shouldFilterByContextHash() {
        storage.store(createEntryWithContext("id-1", new float[]{1.0f, 0.0f, 0.0f}, "hash1"));
        storage.store(createEntryWithContext("id-2", new float[]{1.0f, 0.0f, 0.0f}, "hash2"));

        float[] queryVector = {1.0f, 0.0f, 0.0f};
        List<SimilarityResult> results = storage.search(queryVector, 10, 0.5, null, "hash1");

        assertEquals(1, results.size());
        assertEquals("id-1", results.get(0).id());
    }

    @Test
    @DisplayName("Should not return expired entries in search")
    void shouldNotReturnExpiredEntriesInSearch() {
        storage.store(createExpiredEntry("id-1", new float[]{1.0f, 0.0f, 0.0f}));

        float[] queryVector = {1.0f, 0.0f, 0.0f};
        List<SimilarityResult> results = storage.search(queryVector, 10, 0.0);

        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should remove expired entry on get")
    void shouldRemoveExpiredEntryOnGet() {
        storage.store(createExpiredEntry("id-1", new float[]{1.0f, 0.0f, 0.0f}));

        Optional<StorageEntry> result = storage.get("id-1");

        assertTrue(result.isEmpty());
        assertEquals(0, storage.count());
    }

    @Test
    @DisplayName("Should delete entry by id")
    void shouldDeleteEntryById() {
        storage.store(createEntry("id-1", new float[]{1.0f, 0.0f, 0.0f}));

        storage.delete("id-1");

        assertTrue(storage.get("id-1").isEmpty());
    }

    @Test
    @DisplayName("Should delete multiple entries")
    void shouldDeleteMultipleEntries() {
        storage.store(createEntry("id-1", new float[]{1.0f, 0.0f, 0.0f}));
        storage.store(createEntry("id-2", new float[]{0.0f, 1.0f, 0.0f}));
        storage.store(createEntry("id-3", new float[]{0.0f, 0.0f, 1.0f}));

        storage.deleteAll(List.of("id-1", "id-2"));

        assertEquals(1, storage.count());
        assertTrue(storage.get("id-3").isPresent());
    }

    @Test
    @DisplayName("Should delete namespace entries")
    void shouldDeleteNamespaceEntries() {
        storage.store(createEntryWithNamespace("id-1", new float[]{1.0f, 0.0f, 0.0f}, "ns1"));
        storage.store(createEntryWithNamespace("id-2", new float[]{0.0f, 1.0f, 0.0f}, "ns1"));
        storage.store(createEntryWithNamespace("id-3", new float[]{0.0f, 0.0f, 1.0f}, "ns2"));

        storage.deleteNamespace("ns1");

        assertEquals(1, storage.count());
        assertTrue(storage.get("id-3").isPresent());
    }

    @Test
    @DisplayName("Should clear all entries")
    void shouldClearAllEntries() {
        storage.store(createEntry("id-1", new float[]{1.0f, 0.0f, 0.0f}));
        storage.store(createEntry("id-2", new float[]{0.0f, 1.0f, 0.0f}));

        storage.clear();

        assertEquals(0, storage.count());
    }

    @Test
    @DisplayName("Should count total entries")
    void shouldCountTotalEntries() {
        storage.store(createEntry("id-1", new float[]{1.0f, 0.0f, 0.0f}));
        storage.store(createEntry("id-2", new float[]{0.0f, 1.0f, 0.0f}));

        assertEquals(2, storage.count());
    }

    @Test
    @DisplayName("Should count namespace entries")
    void shouldCountNamespaceEntries() {
        storage.store(createEntryWithNamespace("id-1", new float[]{1.0f, 0.0f, 0.0f}, "ns1"));
        storage.store(createEntryWithNamespace("id-2", new float[]{0.0f, 1.0f, 0.0f}, "ns1"));
        storage.store(createEntryWithNamespace("id-3", new float[]{0.0f, 0.0f, 1.0f}, "ns2"));

        assertEquals(2, storage.count("ns1"));
        assertEquals(1, storage.count("ns2"));
    }

    @Test
    @DisplayName("Should evict oldest when capacity reached")
    void shouldEvictOldestWhenCapacityReached() {
        InMemoryVectorStorage smallStorage = new InMemoryVectorStorage(
            InMemoryStorageConfig.builder().maxEntries(2).build()
        );

        smallStorage.store(createEntry("id-1", new float[]{1.0f, 0.0f, 0.0f}));
        smallStorage.store(createEntry("id-2", new float[]{0.0f, 1.0f, 0.0f}));
        smallStorage.store(createEntry("id-3", new float[]{0.0f, 0.0f, 1.0f}));

        assertEquals(2, smallStorage.count());
        assertTrue(smallStorage.get("id-1").isEmpty()); // Oldest evicted
        assertTrue(smallStorage.get("id-3").isPresent()); // Newest present
    }

    @Test
    @DisplayName("Should evict expired entries")
    void shouldEvictExpiredEntries() {
        storage.store(createExpiredEntry("id-1", new float[]{1.0f, 0.0f, 0.0f}));
        storage.store(createEntry("id-2", new float[]{0.0f, 1.0f, 0.0f}));

        storage.evictExpired();

        assertEquals(1, storage.count());
        assertTrue(storage.get("id-2").isPresent());
    }

    @Test
    @DisplayName("Should store batch entries")
    void shouldStoreBatchEntries() {
        List<StorageEntry> entries = List.of(
            createEntry("id-1", new float[]{1.0f, 0.0f, 0.0f}),
            createEntry("id-2", new float[]{0.0f, 1.0f, 0.0f}),
            createEntry("id-3", new float[]{0.0f, 0.0f, 1.0f})
        );

        storage.storeBatch(entries);

        assertEquals(3, storage.count());
    }

    @Test
    @DisplayName("Should always be available")
    void shouldAlwaysBeAvailable() {
        assertTrue(storage.isAvailable());
    }

    @Test
    @DisplayName("Should handle createIndex as no-op")
    void shouldHandleCreateIndexAsNoOp() {
        assertDoesNotThrow(() -> storage.createIndex(null));
    }

    @Test
    @DisplayName("Should return all entries for debugging")
    void shouldReturnAllEntriesForDebugging() {
        storage.store(createEntry("id-1", new float[]{1.0f, 0.0f, 0.0f}));
        storage.store(createEntry("id-2", new float[]{0.0f, 1.0f, 0.0f}));

        var entries = storage.getAllEntries();

        assertEquals(2, entries.size());
    }

    @Test
    @DisplayName("Should throw exception for null entry")
    void shouldThrowExceptionForNullEntry() {
        assertThrows(NullPointerException.class, () -> storage.store(null));
    }

    @Test
    @DisplayName("Should throw exception for null query vector")
    void shouldThrowExceptionForNullQueryVector() {
        assertThrows(NullPointerException.class, () ->
            storage.search(null, 10, 0.5)
        );
    }

    @Test
    @DisplayName("Should include query and response in similarity result")
    void shouldIncludeQueryAndResponseInSimilarityResult() {
        StorageEntry entry = StorageEntry.builder()
            .id("id-1")
            .query("test query")
            .response("test response")
            .vector(new float[]{1.0f, 0.0f, 0.0f})
            .metadata(Map.of("key", "value"))
            .build();

        storage.store(entry);

        List<SimilarityResult> results = storage.search(new float[]{1.0f, 0.0f, 0.0f}, 1, 0.0);

        assertEquals(1, results.size());
        assertEquals("test query", results.get(0).query());
        assertEquals("test response", results.get(0).response());
        assertEquals(Map.of("key", "value"), results.get(0).metadata());
    }

    @Test
    @DisplayName("Should match entries with empty context hash")
    void shouldMatchEntriesWithEmptyContextHash() {
        storage.store(createEntryWithContext("id-1", new float[]{1.0f, 0.0f, 0.0f}, ""));

        List<SimilarityResult> results = storage.search(
            new float[]{1.0f, 0.0f, 0.0f}, 10, 0.5, null, "user-hash"
        );

        // Entry with empty context hash should match any context
        assertEquals(1, results.size());
    }

    // Helper methods

    private StorageEntry createEntry(String id, float[] vector) {
        return StorageEntry.builder()
            .id(id)
            .vector(vector)
            .namespace("default")
            .contextHash("")
            .build();
    }

    private StorageEntry createEntryWithNamespace(String id, float[] vector, String namespace) {
        return StorageEntry.builder()
            .id(id)
            .vector(vector)
            .namespace(namespace)
            .contextHash("")
            .build();
    }

    private StorageEntry createEntryWithContext(String id, float[] vector, String contextHash) {
        return StorageEntry.builder()
            .id(id)
            .vector(vector)
            .namespace("default")
            .contextHash(contextHash)
            .build();
    }

    private StorageEntry createExpiredEntry(String id, float[] vector) {
        return StorageEntry.builder()
            .id(id)
            .vector(vector)
            .namespace("default")
            .contextHash("")
            .expiresAt(Instant.now().minus(1, ChronoUnit.HOURS))
            .build();
    }
}

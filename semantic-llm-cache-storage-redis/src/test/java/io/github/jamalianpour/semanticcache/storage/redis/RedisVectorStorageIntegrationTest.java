package io.github.jamalianpour.semanticcache.storage.redis;

import io.github.jamalianpour.semanticcache.core.similarity.SimilarityResult;
import io.github.jamalianpour.semanticcache.core.storage.StorageEntry;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for Redis Vector Storage.
 * These tests require a running Redis instance with RediSearch module.
 * Set REDIS_URL environment variable to run these tests.
 */
@DisplayName("Redis Vector Storage Integration Tests")
@EnabledIfEnvironmentVariable(named = "REDIS_URL", matches = ".+")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RedisVectorStorageIntegrationTest {

    private RedisVectorStorage storage;
    private static final int DIMENSIONS = 3;

    @BeforeAll
    void setUpAll() {
        RedisStorageConfig config = RedisStorageConfig.builder()
            .uri(System.getenv("REDIS_URL"))
            .indexName("test-semantic-cache")
            .dimensions(DIMENSIONS)
            .indexAlgorithm(RedisStorageConfig.IndexAlgorithm.FLAT)
            .distanceMetric(RedisStorageConfig.DistanceMetric.COSINE)
            .build();

        storage = new RedisVectorStorage(config);
    }

    @BeforeEach
    void setUp() {
        storage.clear();
    }

    @AfterAll
    void tearDownAll() {
        if (storage != null) {
            storage.clear();
            storage.close();
        }
    }

    @Test
    @DisplayName("Should be available")
    void shouldBeAvailable() {
        assertTrue(storage.isAvailable());
    }

    @Test
    @DisplayName("Should store and retrieve entry")
    void shouldStoreAndRetrieveEntry() {
        StorageEntry entry = createEntry("id-1", new float[]{1.0f, 0.0f, 0.0f});

        storage.store(entry);
        Optional<StorageEntry> result = storage.get("id-1");

        assertTrue(result.isPresent());
        assertEquals("id-1", result.get().id());
        assertEquals("test query", result.get().query());
        assertEquals("test response", result.get().response());
    }

    @Test
    @DisplayName("Should find similar vectors")
    void shouldFindSimilarVectors() {
        storage.store(createEntry("id-1", new float[]{1.0f, 0.0f, 0.0f}));
        storage.store(createEntry("id-2", new float[]{0.9f, 0.1f, 0.0f}));
        storage.store(createEntry("id-3", new float[]{0.0f, 1.0f, 0.0f}));

        // Wait for indexing
        try { Thread.sleep(100); } catch (InterruptedException e) {}

        float[] queryVector = {1.0f, 0.0f, 0.0f};
        List<SimilarityResult> results = storage.search(queryVector, 2, 0.8);

        assertFalse(results.isEmpty());
        assertEquals("id-1", results.get(0).id());
    }

    @Test
    @DisplayName("Should filter by namespace")
    void shouldFilterByNamespace() {
        storage.store(createEntryWithNamespace("id-1", new float[]{1.0f, 0.0f, 0.0f}, "ns1"));
        storage.store(createEntryWithNamespace("id-2", new float[]{1.0f, 0.0f, 0.0f}, "ns2"));

        try { Thread.sleep(100); } catch (InterruptedException e) {}

        float[] queryVector = {1.0f, 0.0f, 0.0f};
        List<SimilarityResult> results = storage.search(queryVector, 10, 0.0, "ns1");

        assertEquals(1, results.size());
        assertEquals("id-1", results.get(0).id());
    }

    @Test
    @DisplayName("Should delete entry")
    void shouldDeleteEntry() {
        storage.store(createEntry("id-1", new float[]{1.0f, 0.0f, 0.0f}));

        storage.delete("id-1");

        assertTrue(storage.get("id-1").isEmpty());
    }

    @Test
    @DisplayName("Should delete namespace entries")
    void shouldDeleteNamespaceEntries() {
        storage.store(createEntryWithNamespace("id-1", new float[]{1.0f, 0.0f, 0.0f}, "ns-delete"));
        storage.store(createEntryWithNamespace("id-2", new float[]{0.0f, 1.0f, 0.0f}, "ns-delete"));
        storage.store(createEntryWithNamespace("id-3", new float[]{0.0f, 0.0f, 1.0f}, "ns-keep"));

        storage.deleteNamespace("ns-delete");

        assertTrue(storage.get("id-1").isEmpty());
        assertTrue(storage.get("id-2").isEmpty());
        assertTrue(storage.get("id-3").isPresent());
    }

    @Test
    @DisplayName("Should count entries")
    void shouldCountEntries() {
        storage.store(createEntry("id-1", new float[]{1.0f, 0.0f, 0.0f}));
        storage.store(createEntry("id-2", new float[]{0.0f, 1.0f, 0.0f}));

        try { Thread.sleep(100); } catch (InterruptedException e) {}

        assertTrue(storage.count() >= 2);
    }

    @Test
    @DisplayName("Should store and retrieve metadata")
    void shouldStoreAndRetrieveMetadata() {
        StorageEntry entry = StorageEntry.builder()
            .id("id-meta")
            .query("query")
            .response("response")
            .vector(new float[]{1.0f, 0.0f, 0.0f})
            .namespace("default")
            .metadata(Map.of("key1", "value1", "key2", "value2"))
            .build();

        storage.store(entry);
        Optional<StorageEntry> result = storage.get("id-meta");

        assertTrue(result.isPresent());
        assertEquals("value1", result.get().metadata().get("key1"));
        assertEquals("value2", result.get().metadata().get("key2"));
    }

    @Test
    @DisplayName("Should store batch entries")
    void shouldStoreBatchEntries() {
        List<StorageEntry> entries = List.of(
            createEntry("batch-1", new float[]{1.0f, 0.0f, 0.0f}),
            createEntry("batch-2", new float[]{0.0f, 1.0f, 0.0f}),
            createEntry("batch-3", new float[]{0.0f, 0.0f, 1.0f})
        );

        storage.storeBatch(entries);

        assertTrue(storage.get("batch-1").isPresent());
        assertTrue(storage.get("batch-2").isPresent());
        assertTrue(storage.get("batch-3").isPresent());
    }

    private StorageEntry createEntry(String id, float[] vector) {
        return StorageEntry.builder()
            .id(id)
            .query("test query")
            .response("test response")
            .vector(vector)
            .namespace("default")
            .contextHash("")
            .build();
    }

    private StorageEntry createEntryWithNamespace(String id, float[] vector, String namespace) {
        return StorageEntry.builder()
            .id(id)
            .query("test query")
            .response("test response")
            .vector(vector)
            .namespace(namespace)
            .contextHash("")
            .build();
    }
}

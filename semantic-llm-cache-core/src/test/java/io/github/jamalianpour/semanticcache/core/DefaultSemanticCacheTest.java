package io.github.jamalianpour.semanticcache.core;

import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;
import io.github.jamalianpour.semanticcache.core.similarity.SimilarityResult;
import io.github.jamalianpour.semanticcache.core.storage.StorageEntry;
import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.ArgumentCaptor;

import java.time.Duration;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Default Semantic Cache Tests")
class DefaultSemanticCacheTest {

    private EmbeddingProvider embeddingProvider;
    private VectorStorage storage;
    private DefaultSemanticCache cache;

    @BeforeEach
    void setUp() {
        embeddingProvider = mock(EmbeddingProvider.class);
        storage = mock(VectorStorage.class);

        CacheConfig config = CacheConfig.builder()
            .similarityThreshold(0.92)
            .ttl(Duration.ofHours(1))
            .enableL1Cache(true)
            .l1MaxSize(100)
            .promoteToL1(true)
            .build();

        cache = new DefaultSemanticCache(embeddingProvider, storage, config, "test");
    }

    @Test
    @DisplayName("Should return empty when no cache hit")
    void shouldReturnEmptyWhenNoCacheHit() {
        float[] queryVector = {1.0f, 2.0f, 3.0f};
        when(embeddingProvider.embed("test query")).thenReturn(queryVector);
        when(storage.search(queryVector, 1, 0.92, "test", "")).thenReturn(Collections.emptyList());

        Optional<CacheHit> result = cache.get("test query");

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should return cache hit from L2 storage")
    void shouldReturnCacheHitFromL2Storage() {
        float[] queryVector = {1.0f, 2.0f, 3.0f};
        when(embeddingProvider.embed("test query")).thenReturn(queryVector);

        SimilarityResult similarResult = new SimilarityResult(
            "id-1", "similar query", "cached response", 0.95, Map.of()
        );
        when(storage.search(queryVector, 1, 0.92, "test", ""))
            .thenReturn(List.of(similarResult));

        Optional<CacheHit> result = cache.get("test query");

        assertTrue(result.isPresent());
        assertEquals("test query", result.get().originalQuery());
        assertEquals("similar query", result.get().matchedQuery());
        assertEquals("cached response", result.get().response());
        assertEquals(0.95, result.get().similarity());
    }

    @Test
    @DisplayName("Should store entry in L2 storage")
    void shouldStoreEntryInL2Storage() {
        float[] vector = {1.0f, 2.0f, 3.0f};
        when(embeddingProvider.embed("test query")).thenReturn(vector);

        cache.put("test query", "test response");

        ArgumentCaptor<StorageEntry> captor = ArgumentCaptor.forClass(StorageEntry.class);
        verify(storage).store(captor.capture());

        StorageEntry stored = captor.getValue();
        assertEquals("test query", stored.query());
        assertEquals("test response", stored.response());
        assertArrayEquals(vector, stored.vector());
        assertEquals("test", stored.namespace());
    }

    @Test
    @DisplayName("Should store entry with metadata")
    void shouldStoreEntryWithMetadata() {
        float[] vector = {1.0f, 2.0f, 3.0f};
        when(embeddingProvider.embed("test query")).thenReturn(vector);
        Map<String, String> metadata = Map.of("source", "api");

        cache.put("test query", "test response", metadata);

        ArgumentCaptor<StorageEntry> captor = ArgumentCaptor.forClass(StorageEntry.class);
        verify(storage).store(captor.capture());

        assertEquals(metadata, captor.getValue().metadata());
    }

    @Test
    @DisplayName("Should evict entry from storage")
    void shouldEvictEntryFromStorage() {
        cache.evict("test query");

        verify(storage).delete(anyString());
    }

    @Test
    @DisplayName("Should evict similar entries")
    void shouldEvictSimilarEntries() {
        float[] queryVector = {1.0f, 2.0f, 3.0f};
        when(embeddingProvider.embed("test query")).thenReturn(queryVector);

        SimilarityResult result1 = new SimilarityResult("id-1", "q1", "r1", 0.95, Map.of());
        SimilarityResult result2 = new SimilarityResult("id-2", "q2", "r2", 0.93, Map.of());
        when(storage.search(queryVector, 100, 0.9, "test", null))
            .thenReturn(List.of(result1, result2));

        cache.evictSimilar("test query", 0.9);

        verify(storage).deleteAll(List.of("id-1", "id-2"));
    }

    @Test
    @DisplayName("Should clear namespace")
    void shouldClearNamespace() {
        cache.clear();

        verify(storage).deleteNamespace("test");
    }

    @Test
    @DisplayName("Should return cache size from storage")
    void shouldReturnCacheSizeFromStorage() {
        when(storage.count("test")).thenReturn(42L);

        assertEquals(42L, cache.size());
    }

    @Test
    @DisplayName("Should return correct namespace")
    void shouldReturnCorrectNamespace() {
        assertEquals("test", cache.getNamespace());
    }

    @Test
    @DisplayName("Should create child namespace cache")
    void shouldCreateChildNamespaceCache() {
        SemanticCache childCache = cache.namespace("child");

        assertEquals("test:child", childCache.getNamespace());
    }

    @Test
    @DisplayName("Should return stats with correct values")
    void shouldReturnStatsWithCorrectValues() {
        when(storage.count("test")).thenReturn(10L);

        CacheStats stats = cache.getStats();

        assertEquals(10, stats.size());
        assertNotNull(stats.startTime());
    }

    @Test
    @DisplayName("Should record hit in stats when L2 cache hit")
    void shouldRecordHitInStatsWhenL2Hit() {
        float[] queryVector = {1.0f, 2.0f, 3.0f};
        when(embeddingProvider.embed(anyString())).thenReturn(queryVector);
        when(storage.count("test")).thenReturn(1L);

        SimilarityResult result = new SimilarityResult("id", "q", "r", 0.95, Map.of());
        when(storage.search(any(), eq(1), anyDouble(), eq("test"), eq("")))
            .thenReturn(List.of(result));

        cache.get("query");

        CacheStats stats = cache.getStats();
        assertEquals(1, stats.hits());
        assertEquals(1, stats.l2Hits());
    }

    @Test
    @DisplayName("Should record miss in stats when no cache hit")
    void shouldRecordMissInStatsWhenNoHit() {
        float[] queryVector = {1.0f, 2.0f, 3.0f};
        when(embeddingProvider.embed(anyString())).thenReturn(queryVector);
        when(storage.search(any(), eq(1), anyDouble(), eq("test"), eq("")))
            .thenReturn(Collections.emptyList());
        when(storage.count("test")).thenReturn(0L);

        cache.get("query");

        CacheStats stats = cache.getStats();
        assertEquals(1, stats.misses());
    }

    @Test
    @DisplayName("Should support batch get")
    void shouldSupportBatchGet() {
        float[] vector = {1.0f, 2.0f, 3.0f};
        when(embeddingProvider.embed(anyString())).thenReturn(vector);
        when(storage.search(any(), eq(1), anyDouble(), eq("test"), eq("")))
            .thenReturn(Collections.emptyList());

        Map<String, Optional<CacheHit>> results = cache.getAll(List.of("q1", "q2", "q3"));

        assertEquals(3, results.size());
        assertTrue(results.get("q1").isEmpty());
        assertTrue(results.get("q2").isEmpty());
        assertTrue(results.get("q3").isEmpty());
    }

    @Test
    @DisplayName("Should support batch put")
    void shouldSupportBatchPut() {
        float[] vector = {1.0f, 2.0f, 3.0f};
        when(embeddingProvider.embed(anyString())).thenReturn(vector);

        cache.putAll(Map.of("q1", "r1", "q2", "r2"));

        verify(storage, times(2)).store(any(StorageEntry.class));
    }

    @Test
    @DisplayName("Should warmup cache with entries")
    void shouldWarmupCacheWithEntries() {
        float[] vector = {1.0f, 2.0f, 3.0f};
        when(embeddingProvider.embed(anyString())).thenReturn(vector);

        CacheEntry entry = CacheEntry.builder()
            .id("warmup-1")
            .query("warmup query")
            .response("warmup response")
            .embedding(vector)
            .build();

        cache.warmup(List.of(entry));

        verify(storage).store(any(StorageEntry.class));
    }

    @Test
    @DisplayName("Should generate embedding during warmup if not provided")
    void shouldGenerateEmbeddingDuringWarmupIfNotProvided() {
        float[] vector = {1.0f, 2.0f, 3.0f};
        when(embeddingProvider.embed("warmup query")).thenReturn(vector);

        CacheEntry entry = CacheEntry.builder()
            .id("warmup-1")
            .query("warmup query")
            .response("warmup response")
            .embedding(null)
            .build();

        cache.warmup(List.of(entry));

        verify(embeddingProvider).embed("warmup query");
        verify(storage).store(any(StorageEntry.class));
    }

    @Test
    @DisplayName("Should handle get with CacheKey context")
    void shouldHandleGetWithCacheKeyContext() {
        float[] queryVector = {1.0f, 2.0f, 3.0f};
        when(embeddingProvider.embed("test query")).thenReturn(queryVector);

        CacheKey key = CacheKey.builder("test query")
            .context("userId", "123")
            .build();

        when(storage.search(queryVector, 1, 0.92, "test", key.contextHash()))
            .thenReturn(Collections.emptyList());

        cache.get(key);

        verify(storage).search(queryVector, 1, 0.92, "test", key.contextHash());
    }

    @Test
    @DisplayName("Should handle put with CacheKey context")
    void shouldHandlePutWithCacheKeyContext() {
        float[] vector = {1.0f, 2.0f, 3.0f};
        when(embeddingProvider.embed("test query")).thenReturn(vector);

        CacheKey key = CacheKey.builder("test query")
            .context("userId", "123")
            .build();

        cache.put(key, "test response");

        ArgumentCaptor<StorageEntry> captor = ArgumentCaptor.forClass(StorageEntry.class);
        verify(storage).store(captor.capture());

        assertEquals(key.contextHash(), captor.getValue().contextHash());
    }
}

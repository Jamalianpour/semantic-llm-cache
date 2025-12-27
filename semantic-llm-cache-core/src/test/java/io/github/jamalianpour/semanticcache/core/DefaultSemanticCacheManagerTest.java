package io.github.jamalianpour.semanticcache.core;

import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;
import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Duration;
import java.util.Collection;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Default Semantic Cache Manager Tests")
class DefaultSemanticCacheManagerTest {

    private EmbeddingProvider embeddingProvider;
    private VectorStorage storage;
    private CacheConfig defaultConfig;
    private DefaultSemanticCacheManager manager;

    @BeforeEach
    void setUp() {
        embeddingProvider = mock(EmbeddingProvider.class);
        storage = mock(VectorStorage.class);
        defaultConfig = CacheConfig.defaults();
        manager = new DefaultSemanticCacheManager(embeddingProvider, storage, defaultConfig);
    }

    @Test
    @DisplayName("Should create default cache")
    void shouldCreateDefaultCache() {
        SemanticCache cache = manager.getDefaultCache();

        assertNotNull(cache);
        assertEquals("default", cache.getNamespace());
    }

    @Test
    @DisplayName("Should create named cache")
    void shouldCreateNamedCache() {
        SemanticCache cache = manager.getCache("custom");

        assertNotNull(cache);
        assertEquals("custom", cache.getNamespace());
    }

    @Test
    @DisplayName("Should return same instance for same namespace")
    void shouldReturnSameInstanceForSameNamespace() {
        SemanticCache cache1 = manager.getCache("test");
        SemanticCache cache2 = manager.getCache("test");

        assertSame(cache1, cache2);
    }

    @Test
    @DisplayName("Should return different instances for different namespaces")
    void shouldReturnDifferentInstancesForDifferentNamespaces() {
        SemanticCache cache1 = manager.getCache("ns1");
        SemanticCache cache2 = manager.getCache("ns2");

        assertNotSame(cache1, cache2);
    }

    @Test
    @DisplayName("Should create cache with custom config")
    void shouldCreateCacheWithCustomConfig() {
        CacheConfig customConfig = CacheConfig.builder()
            .similarityThreshold(0.85)
            .build();

        SemanticCache cache = manager.getCache("custom", customConfig);

        assertNotNull(cache);
        assertEquals("custom", cache.getNamespace());
    }

    @Test
    @DisplayName("Should replace cache with new config")
    void shouldReplaceCacheWithNewConfig() {
        SemanticCache cache1 = manager.getCache("test");

        CacheConfig newConfig = CacheConfig.builder()
            .similarityThreshold(0.80)
            .build();

        SemanticCache cache2 = manager.getCache("test", newConfig);

        assertNotSame(cache1, cache2);
    }

    @Test
    @DisplayName("Should return cache names")
    void shouldReturnCacheNames() {
        manager.getCache("cache1");
        manager.getCache("cache2");
        manager.getCache("cache3");

        Collection<String> names = manager.getCacheNames();

        assertEquals(3, names.size());
        assertTrue(names.contains("cache1"));
        assertTrue(names.contains("cache2"));
        assertTrue(names.contains("cache3"));
    }

    @Test
    @DisplayName("Should destroy cache")
    void shouldDestroyCache() {
        manager.getCache("test");
        assertTrue(manager.getCacheNames().contains("test"));

        manager.destroyCache("test");

        assertFalse(manager.getCacheNames().contains("test"));
        verify(storage).deleteNamespace("test");
    }

    @Test
    @DisplayName("Should handle destroying non-existent cache")
    void shouldHandleDestroyingNonExistentCache() {
        assertDoesNotThrow(() -> manager.destroyCache("nonexistent"));
    }

    @Test
    @DisplayName("Should aggregate stats from all caches")
    void shouldAggregateStatsFromAllCaches() {
        when(storage.count(anyString())).thenReturn(10L);

        manager.getCache("cache1");
        manager.getCache("cache2");

        CacheStats stats = manager.getAggregatedStats();

        assertNotNull(stats);
        assertEquals(20, stats.size());
    }

    @Test
    @DisplayName("Should return empty aggregated stats when no caches")
    void shouldReturnEmptyAggregatedStatsWhenNoCaches() {
        CacheStats stats = manager.getAggregatedStats();

        assertNotNull(stats);
        assertEquals(0, stats.size());
    }

    @Test
    @DisplayName("Should register namespace config")
    void shouldRegisterNamespaceConfig() {
        CacheConfig customConfig = CacheConfig.builder()
            .similarityThreshold(0.88)
            .build();

        manager.registerNamespaceConfig("custom", customConfig);
        SemanticCache cache = manager.getCache("custom");

        assertNotNull(cache);
    }

    @Test
    @DisplayName("Should return embedding provider")
    void shouldReturnEmbeddingProvider() {
        assertEquals(embeddingProvider, manager.getEmbeddingProvider());
    }

    @Test
    @DisplayName("Should return storage")
    void shouldReturnStorage() {
        assertEquals(storage, manager.getStorage());
    }

    @Test
    @DisplayName("Should use namespace-specific config when available")
    void shouldUseNamespaceSpecificConfig() {
        CacheConfig customConfig = CacheConfig.builder()
            .similarityThreshold(0.75)
            .ttl(Duration.ofMinutes(30))
            .build();

        DefaultSemanticCacheManager managerWithConfigs = new DefaultSemanticCacheManager(
            embeddingProvider,
            storage,
            defaultConfig,
            Map.of("special", customConfig)
        );

        SemanticCache cache = managerWithConfigs.getCache("special");

        assertNotNull(cache);
        assertEquals("special", cache.getNamespace());
    }
}

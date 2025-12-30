package io.github.jamalianpour.semanticcache.spring.actuator;

import io.github.jamalianpour.semanticcache.core.CacheStats;
import io.github.jamalianpour.semanticcache.core.SemanticCache;
import io.github.jamalianpour.semanticcache.core.SemanticCacheManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Semantic Cache Endpoint Tests")
class SemanticCacheEndpointTest {

    @Mock
    private SemanticCacheManager cacheManager;

    @Mock
    private SemanticCache cache;

    private SemanticCacheEndpoint endpoint;

    @BeforeEach
    void setUp() {
        endpoint = new SemanticCacheEndpoint(cacheManager);
    }

    private CacheStats createMockStats(long hits, long misses, long l1Hits, long l2Hits,
                                       long puts, long evictions, long size, double costSaved) {
        return new CacheStats(hits, misses, l1Hits, l2Hits, puts, evictions, size,
                              Instant.now().minusSeconds(3600), costSaved);
    }

    @Test
    @DisplayName("Should return aggregated stats")
    void shouldReturnAggregatedStats() {
        CacheStats aggregatedStats = createMockStats(100, 50, 70, 30, 150, 10, 1000, 45.50);
        when(cacheManager.getAggregatedStats()).thenReturn(aggregatedStats);
        when(cacheManager.getCacheNames()).thenReturn(Set.of());

        Map<String, Object> result = endpoint.stats();

        assertNotNull(result);
        assertTrue(result.containsKey("aggregated"));
        assertTrue(result.containsKey("namespaces"));
    }

    @Test
    @DisplayName("Should include namespace stats")
    void shouldIncludeNamespaceStats() {
        CacheStats aggregatedStats = createMockStats(100, 50, 70, 30, 150, 10, 1000, 45.50);
        CacheStats namespaceStats = createMockStats(50, 20, 40, 10, 70, 5, 500, 22.00);

        when(cacheManager.getAggregatedStats()).thenReturn(aggregatedStats);
        when(cacheManager.getCacheNames()).thenReturn(Set.of("test-namespace"));
        when(cacheManager.getCache("test-namespace")).thenReturn(cache);
        when(cache.getStats()).thenReturn(namespaceStats);

        Map<String, Object> result = endpoint.stats();

        assertNotNull(result);
        @SuppressWarnings("unchecked")
        Map<String, Object> namespaces = (Map<String, Object>) result.get("namespaces");
        assertTrue(namespaces.containsKey("test-namespace"));
    }

    @Test
    @DisplayName("Should return stats for specific namespace")
    void shouldReturnStatsForSpecificNamespace() {
        CacheStats namespaceStats = createMockStats(50, 20, 40, 10, 70, 5, 500, 22.00);

        when(cacheManager.getCache("my-namespace")).thenReturn(cache);
        when(cache.getStats()).thenReturn(namespaceStats);

        Map<String, Object> result = endpoint.namespace("my-namespace");

        assertNotNull(result);
        assertEquals(50L, result.get("hits"));
        assertEquals(20L, result.get("misses"));
        assertEquals(40L, result.get("l1Hits"));
        assertEquals(10L, result.get("l2Hits"));
        assertEquals(70L, result.get("puts"));
        assertEquals(5L, result.get("evictions"));
        assertEquals(500L, result.get("size"));
    }

    @Test
    @DisplayName("Should format hit rate as percentage")
    void shouldFormatHitRateAsPercentage() {
        // 100 hits, 50 misses = 66.67% hit rate
        CacheStats stats = createMockStats(100, 50, 70, 30, 150, 10, 1000, 45.50);

        when(cacheManager.getCache("test")).thenReturn(cache);
        when(cache.getStats()).thenReturn(stats);

        Map<String, Object> result = endpoint.namespace("test");

        String hitRate = (String) result.get("hitRate");
        assertNotNull(hitRate);
        assertTrue(hitRate.endsWith("%"));
    }

    @Test
    @DisplayName("Should format cost saved as currency")
    void shouldFormatCostSavedAsCurrency() {
        CacheStats stats = createMockStats(100, 50, 70, 30, 150, 10, 1000, 45.50);

        when(cacheManager.getCache("test")).thenReturn(cache);
        when(cache.getStats()).thenReturn(stats);

        Map<String, Object> result = endpoint.namespace("test");

        String costSaved = (String) result.get("estimatedCostSaved");
        assertNotNull(costSaved);
        assertTrue(costSaved.startsWith("$"));
    }

    @Test
    @DisplayName("Should include uptime as string")
    void shouldIncludeUptimeAsString() {
        CacheStats stats = createMockStats(100, 50, 70, 30, 150, 10, 1000, 45.50);

        when(cacheManager.getCache("test")).thenReturn(cache);
        when(cache.getStats()).thenReturn(stats);

        Map<String, Object> result = endpoint.namespace("test");

        Object uptime = result.get("uptime");
        assertNotNull(uptime);
        assertInstanceOf(String.class, uptime);
    }

    @Test
    @DisplayName("Should handle multiple namespaces")
    void shouldHandleMultipleNamespaces() {
        CacheStats aggregatedStats = createMockStats(200, 100, 140, 60, 300, 20, 2000, 90.00);
        CacheStats ns1Stats = createMockStats(100, 50, 70, 30, 150, 10, 1000, 45.00);
        CacheStats ns2Stats = createMockStats(100, 50, 70, 30, 150, 10, 1000, 45.00);

        SemanticCache cache1 = mock(SemanticCache.class);
        SemanticCache cache2 = mock(SemanticCache.class);

        when(cacheManager.getAggregatedStats()).thenReturn(aggregatedStats);
        when(cacheManager.getCacheNames()).thenReturn(Set.of("namespace1", "namespace2"));
        when(cacheManager.getCache("namespace1")).thenReturn(cache1);
        when(cacheManager.getCache("namespace2")).thenReturn(cache2);
        when(cache1.getStats()).thenReturn(ns1Stats);
        when(cache2.getStats()).thenReturn(ns2Stats);

        Map<String, Object> result = endpoint.stats();

        @SuppressWarnings("unchecked")
        Map<String, Object> namespaces = (Map<String, Object>) result.get("namespaces");
        assertEquals(2, namespaces.size());
        assertTrue(namespaces.containsKey("namespace1"));
        assertTrue(namespaces.containsKey("namespace2"));
    }
}

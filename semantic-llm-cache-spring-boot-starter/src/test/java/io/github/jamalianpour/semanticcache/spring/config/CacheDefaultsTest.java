package io.github.jamalianpour.semanticcache.spring.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Cache Defaults Tests")
class CacheDefaultsTest {

    @Test
    @DisplayName("Should have default values")
    void shouldHaveDefaultValues() {
        SemanticCacheProperties.CacheDefaults defaults = new SemanticCacheProperties.CacheDefaults();

        assertEquals(0.92, defaults.getSimilarityThreshold());
        assertEquals(Duration.ofHours(24), defaults.getTtl());
        assertEquals(50_000L, defaults.getMaxEntries());
        assertEquals("lru", defaults.getEvictionPolicy());
        assertTrue(defaults.isEnableL1Cache());
        assertEquals(10_000, defaults.getL1MaxSize());
        assertTrue(defaults.isPromoteToL1());
    }

    @Test
    @DisplayName("Should set similarity threshold")
    void shouldSetSimilarityThreshold() {
        SemanticCacheProperties.CacheDefaults defaults = new SemanticCacheProperties.CacheDefaults();
        defaults.setSimilarityThreshold(0.85);

        assertEquals(0.85, defaults.getSimilarityThreshold());
    }

    @Test
    @DisplayName("Should set TTL")
    void shouldSetTtl() {
        SemanticCacheProperties.CacheDefaults defaults = new SemanticCacheProperties.CacheDefaults();
        defaults.setTtl(Duration.ofDays(7));

        assertEquals(Duration.ofDays(7), defaults.getTtl());
    }

    @Test
    @DisplayName("Should set max entries")
    void shouldSetMaxEntries() {
        SemanticCacheProperties.CacheDefaults defaults = new SemanticCacheProperties.CacheDefaults();
        defaults.setMaxEntries(100_000L);

        assertEquals(100_000L, defaults.getMaxEntries());
    }

    @Test
    @DisplayName("Should set eviction policy")
    void shouldSetEvictionPolicy() {
        SemanticCacheProperties.CacheDefaults defaults = new SemanticCacheProperties.CacheDefaults();
        defaults.setEvictionPolicy("lfu");

        assertEquals("lfu", defaults.getEvictionPolicy());
    }

    @Test
    @DisplayName("Should disable L1 cache")
    void shouldDisableL1Cache() {
        SemanticCacheProperties.CacheDefaults defaults = new SemanticCacheProperties.CacheDefaults();
        defaults.setEnableL1Cache(false);

        assertFalse(defaults.isEnableL1Cache());
    }

    @Test
    @DisplayName("Should set L1 max size")
    void shouldSetL1MaxSize() {
        SemanticCacheProperties.CacheDefaults defaults = new SemanticCacheProperties.CacheDefaults();
        defaults.setL1MaxSize(5_000);

        assertEquals(5_000, defaults.getL1MaxSize());
    }

    @Test
    @DisplayName("Should disable promote to L1")
    void shouldDisablePromoteToL1() {
        SemanticCacheProperties.CacheDefaults defaults = new SemanticCacheProperties.CacheDefaults();
        defaults.setPromoteToL1(false);

        assertFalse(defaults.isPromoteToL1());
    }
}
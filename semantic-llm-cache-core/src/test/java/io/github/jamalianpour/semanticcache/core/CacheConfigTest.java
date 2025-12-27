package io.github.jamalianpour.semanticcache.core;

import io.github.jamalianpour.semanticcache.core.similarity.SimilarityAlgorithm;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Cache Config Tests")
class CacheConfigTest {

    @Test
    @DisplayName("Should create default config with correct values")
    void shouldCreateDefaultConfig() {
        CacheConfig config = CacheConfig.defaults();

        assertEquals(0.92, config.similarityThreshold());
        assertEquals(Duration.ofHours(24), config.ttl());
        assertEquals(50_000, config.maxEntries());
        assertEquals(EvictionPolicy.LRU, config.evictionPolicy());
        assertTrue(config.enableL1Cache());
        assertEquals(10_000, config.l1MaxSize());
        assertTrue(config.promoteToL1());
        assertEquals(0.02, config.costPerApiCall());
        assertEquals(SimilarityAlgorithm.COSINE, config.similarityAlgorithm());
    }

    @Test
    @DisplayName("Should create config with builder")
    void shouldCreateConfigWithBuilder() {
        CacheConfig config = CacheConfig.builder()
            .similarityThreshold(0.85)
            .ttl(Duration.ofHours(12))
            .maxEntries(100_000)
            .evictionPolicy(EvictionPolicy.LFU)
            .enableL1Cache(false)
            .l1MaxSize(5_000)
            .promoteToL1(false)
            .costPerApiCall(0.05)
            .similarityAlgorithm(SimilarityAlgorithm.EUCLIDEAN)
            .build();

        assertEquals(0.85, config.similarityThreshold());
        assertEquals(Duration.ofHours(12), config.ttl());
        assertEquals(100_000, config.maxEntries());
        assertEquals(EvictionPolicy.LFU, config.evictionPolicy());
        assertFalse(config.enableL1Cache());
        assertEquals(5_000, config.l1MaxSize());
        assertFalse(config.promoteToL1());
        assertEquals(0.05, config.costPerApiCall());
        assertEquals(SimilarityAlgorithm.EUCLIDEAN, config.similarityAlgorithm());
    }

    @Test
    @DisplayName("Should throw exception for negative similarity threshold")
    void shouldThrowExceptionForNegativeSimilarityThreshold() {
        assertThrows(IllegalArgumentException.class, () ->
            CacheConfig.builder().similarityThreshold(-0.1).build()
        );
    }

    @Test
    @DisplayName("Should throw exception for similarity threshold above 1.0")
    void shouldThrowExceptionForSimilarityThresholdAboveOne() {
        assertThrows(IllegalArgumentException.class, () ->
            CacheConfig.builder().similarityThreshold(1.1).build()
        );
    }

    @Test
    @DisplayName("Should accept boundary similarity thresholds")
    void shouldAcceptBoundarySimilarityThresholds() {
        assertDoesNotThrow(() -> CacheConfig.builder().similarityThreshold(0.0).build());
        assertDoesNotThrow(() -> CacheConfig.builder().similarityThreshold(1.0).build());
    }

    @Test
    @DisplayName("Should throw exception for negative maxEntries")
    void shouldThrowExceptionForNegativeMaxEntries() {
        assertThrows(IllegalArgumentException.class, () ->
            CacheConfig.builder().maxEntries(-1).build()
        );
    }

    @Test
    @DisplayName("Should throw exception for negative l1MaxSize")
    void shouldThrowExceptionForNegativeL1MaxSize() {
        assertThrows(IllegalArgumentException.class, () ->
            CacheConfig.builder().l1MaxSize(-1).build()
        );
    }

    @Test
    @DisplayName("Should accept zero for maxEntries and l1MaxSize")
    void shouldAcceptZeroForEntryCounts() {
        assertDoesNotThrow(() -> CacheConfig.builder().maxEntries(0).build());
        assertDoesNotThrow(() -> CacheConfig.builder().l1MaxSize(0).build());
    }

    @Test
    @DisplayName("Should allow null TTL")
    void shouldAllowNullTtl() {
        CacheConfig config = CacheConfig.builder().ttl(null).build();

        assertNull(config.ttl());
    }

    @Test
    @DisplayName("Builder should be reusable")
    void builderShouldBeReusable() {
        CacheConfig.Builder builder = CacheConfig.builder()
            .similarityThreshold(0.9);

        CacheConfig config1 = builder.maxEntries(1000).build();
        CacheConfig config2 = builder.maxEntries(2000).build();

        assertEquals(1000, config1.maxEntries());
        assertEquals(2000, config2.maxEntries());
        assertEquals(0.9, config1.similarityThreshold());
        assertEquals(0.9, config2.similarityThreshold());
    }
}

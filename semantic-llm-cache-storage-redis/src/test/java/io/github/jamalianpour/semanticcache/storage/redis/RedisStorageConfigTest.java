package io.github.jamalianpour.semanticcache.storage.redis;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Redis Storage Config Tests")
class RedisStorageConfigTest {

    @Test
    @DisplayName("Should create config with builder defaults")
    void shouldCreateConfigWithBuilderDefaults() {
        RedisStorageConfig config = RedisStorageConfig.builder().build();

        assertEquals("redis://localhost:6379", config.uri());
        assertEquals("semantic-cache", config.indexName());
        assertEquals("sc:", config.keyPrefix());
        assertEquals(1536, config.dimensions());
        assertEquals(RedisStorageConfig.IndexAlgorithm.HNSW, config.indexAlgorithm());
        assertEquals(RedisStorageConfig.DistanceMetric.COSINE, config.distanceMetric());
        assertEquals(16, config.hnswM());
        assertEquals(200, config.hnswEfConstruction());
        assertEquals(10, config.hnswEfRuntime());
        assertEquals(Duration.ofSeconds(10), config.connectionTimeout());
        assertEquals(8, config.maxConnections());
    }

    @Test
    @DisplayName("Should create config with custom values")
    void shouldCreateConfigWithCustomValues() {
        RedisStorageConfig config = RedisStorageConfig.builder()
            .uri("redis://custom-host:6380")
            .indexName("custom-index")
            .keyPrefix("custom:")
            .dimensions(768)
            .indexAlgorithm(RedisStorageConfig.IndexAlgorithm.FLAT)
            .distanceMetric(RedisStorageConfig.DistanceMetric.L2)
            .hnswM(32)
            .hnswEfConstruction(400)
            .hnswEfRuntime(20)
            .connectionTimeout(Duration.ofSeconds(30))
            .maxConnections(16)
            .build();

        assertEquals("redis://custom-host:6380", config.uri());
        assertEquals("custom-index", config.indexName());
        assertEquals("custom:", config.keyPrefix());
        assertEquals(768, config.dimensions());
        assertEquals(RedisStorageConfig.IndexAlgorithm.FLAT, config.indexAlgorithm());
        assertEquals(RedisStorageConfig.DistanceMetric.L2, config.distanceMetric());
        assertEquals(32, config.hnswM());
        assertEquals(400, config.hnswEfConstruction());
        assertEquals(20, config.hnswEfRuntime());
        assertEquals(Duration.ofSeconds(30), config.connectionTimeout());
        assertEquals(16, config.maxConnections());
    }

    @Test
    @DisplayName("Should throw exception for null uri")
    void shouldThrowExceptionForNullUri() {
        assertThrows(NullPointerException.class, () ->
            new RedisStorageConfig(
                null, "index", "prefix:", 1536,
                RedisStorageConfig.IndexAlgorithm.HNSW,
                RedisStorageConfig.DistanceMetric.COSINE,
                16, 200, 10, Duration.ofSeconds(10), 8
            )
        );
    }

    @Test
    @DisplayName("Should throw exception for null indexName")
    void shouldThrowExceptionForNullIndexName() {
        assertThrows(NullPointerException.class, () ->
            new RedisStorageConfig(
                "redis://localhost:6379", null, "prefix:", 1536,
                RedisStorageConfig.IndexAlgorithm.HNSW,
                RedisStorageConfig.DistanceMetric.COSINE,
                16, 200, 10, Duration.ofSeconds(10), 8
            )
        );
    }

    @Test
    @DisplayName("Should throw exception for zero dimensions")
    void shouldThrowExceptionForZeroDimensions() {
        assertThrows(IllegalArgumentException.class, () ->
            RedisStorageConfig.builder().dimensions(0).build()
        );
    }

    @Test
    @DisplayName("Should throw exception for negative dimensions")
    void shouldThrowExceptionForNegativeDimensions() {
        assertThrows(IllegalArgumentException.class, () ->
            RedisStorageConfig.builder().dimensions(-1).build()
        );
    }

    @Test
    @DisplayName("Builder should allow chaining")
    void builderShouldAllowChaining() {
        RedisStorageConfig.Builder builder = RedisStorageConfig.builder();

        assertSame(builder, builder.uri("redis://localhost"));
        assertSame(builder, builder.indexName("test"));
        assertSame(builder, builder.keyPrefix("prefix:"));
        assertSame(builder, builder.dimensions(1536));
        assertSame(builder, builder.indexAlgorithm(RedisStorageConfig.IndexAlgorithm.HNSW));
        assertSame(builder, builder.distanceMetric(RedisStorageConfig.DistanceMetric.COSINE));
        assertSame(builder, builder.hnswM(16));
        assertSame(builder, builder.hnswEfConstruction(200));
        assertSame(builder, builder.hnswEfRuntime(10));
        assertSame(builder, builder.connectionTimeout(Duration.ofSeconds(10)));
        assertSame(builder, builder.maxConnections(8));
    }

    @Test
    @DisplayName("Should have all index algorithms")
    void shouldHaveAllIndexAlgorithms() {
        RedisStorageConfig.IndexAlgorithm[] algorithms = RedisStorageConfig.IndexAlgorithm.values();

        assertEquals(2, algorithms.length);
        assertNotNull(RedisStorageConfig.IndexAlgorithm.valueOf("FLAT"));
        assertNotNull(RedisStorageConfig.IndexAlgorithm.valueOf("HNSW"));
    }

    @Test
    @DisplayName("Should have all distance metrics")
    void shouldHaveAllDistanceMetrics() {
        RedisStorageConfig.DistanceMetric[] metrics = RedisStorageConfig.DistanceMetric.values();

        assertEquals(3, metrics.length);
        assertNotNull(RedisStorageConfig.DistanceMetric.valueOf("COSINE"));
        assertNotNull(RedisStorageConfig.DistanceMetric.valueOf("L2"));
        assertNotNull(RedisStorageConfig.DistanceMetric.valueOf("IP"));
    }
}

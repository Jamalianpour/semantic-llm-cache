package io.github.jamalianpour.semanticcache.storage.elasticsearch;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Elasticsearch Storage Config Tests")
class ElasticsearchStorageConfigTest {

    @Test
    @DisplayName("Should create config with builder defaults")
    void shouldCreateConfigWithBuilderDefaults() {
        ElasticsearchStorageConfig config = ElasticsearchStorageConfig.builder().build();

        assertEquals("http://localhost:9200", config.uri());
        assertEquals("semantic-cache", config.indexName());
        assertNull(config.username());
        assertNull(config.password());
        assertNull(config.apiKey());
        assertEquals(1536, config.dimensions());
        assertEquals(ElasticsearchStorageConfig.SimilarityMetric.COSINE, config.similarityMetric());
        assertEquals(100, config.numCandidates());
        assertEquals(16, config.hnswM());
        assertEquals(100, config.hnswEfConstruction());
        assertEquals(1, config.numberOfShards());
        assertEquals(0, config.numberOfReplicas());
        assertEquals(Duration.ofSeconds(5), config.connectTimeout());
        assertEquals(Duration.ofSeconds(30), config.socketTimeout());
    }

    @Test
    @DisplayName("Should create config with custom values")
    void shouldCreateConfigWithCustomValues() {
        ElasticsearchStorageConfig config = ElasticsearchStorageConfig.builder()
            .uri("http://custom-host:9200")
            .indexName("custom-index")
            .username("admin")
            .password("secret")
            .dimensions(768)
            .similarityMetric(ElasticsearchStorageConfig.SimilarityMetric.DOT_PRODUCT)
            .numCandidates(200)
            .hnswM(32)
            .hnswEfConstruction(200)
            .numberOfShards(3)
            .numberOfReplicas(1)
            .connectTimeout(Duration.ofSeconds(10))
            .socketTimeout(Duration.ofSeconds(60))
            .build();

        assertEquals("http://custom-host:9200", config.uri());
        assertEquals("custom-index", config.indexName());
        assertEquals("admin", config.username());
        assertEquals("secret", config.password());
        assertEquals(768, config.dimensions());
        assertEquals(ElasticsearchStorageConfig.SimilarityMetric.DOT_PRODUCT, config.similarityMetric());
        assertEquals(200, config.numCandidates());
        assertEquals(32, config.hnswM());
        assertEquals(200, config.hnswEfConstruction());
        assertEquals(3, config.numberOfShards());
        assertEquals(1, config.numberOfReplicas());
        assertEquals(Duration.ofSeconds(10), config.connectTimeout());
        assertEquals(Duration.ofSeconds(60), config.socketTimeout());
    }

    @Test
    @DisplayName("Should throw exception for null uri")
    void shouldThrowExceptionForNullUri() {
        assertThrows(NullPointerException.class, () ->
            new ElasticsearchStorageConfig(
                null, "index", null, null, null, 1536,
                ElasticsearchStorageConfig.SimilarityMetric.COSINE,
                100, 16, 100, 1, 0,
                Duration.ofSeconds(5), Duration.ofSeconds(30)
            )
        );
    }

    @Test
    @DisplayName("Should throw exception for null indexName")
    void shouldThrowExceptionForNullIndexName() {
        assertThrows(NullPointerException.class, () ->
            ElasticsearchStorageConfig.builder()
                .indexName(null)
                .build()
        );
    }

    @Test
    @DisplayName("Should throw exception for zero dimensions")
    void shouldThrowExceptionForZeroDimensions() {
        assertThrows(IllegalArgumentException.class, () ->
            ElasticsearchStorageConfig.builder().dimensions(0).build()
        );
    }

    @Test
    @DisplayName("Should throw exception for negative dimensions")
    void shouldThrowExceptionForNegativeDimensions() {
        assertThrows(IllegalArgumentException.class, () ->
            ElasticsearchStorageConfig.builder().dimensions(-1).build()
        );
    }

    @Test
    @DisplayName("Should detect credentials with username and password")
    void shouldDetectCredentialsWithUsernameAndPassword() {
        ElasticsearchStorageConfig config = ElasticsearchStorageConfig.builder()
            .username("admin")
            .password("secret")
            .build();

        assertTrue(config.hasCredentials());
    }

    @Test
    @DisplayName("Should detect credentials with API key")
    void shouldDetectCredentialsWithApiKey() {
        ElasticsearchStorageConfig config = ElasticsearchStorageConfig.builder()
            .apiKey("some-api-key")
            .build();

        assertTrue(config.hasCredentials());
    }

    @Test
    @DisplayName("Should detect no credentials when none provided")
    void shouldDetectNoCredentialsWhenNoneProvided() {
        ElasticsearchStorageConfig config = ElasticsearchStorageConfig.builder().build();

        assertFalse(config.hasCredentials());
    }

    @Test
    @DisplayName("Should have all similarity metrics")
    void shouldHaveAllSimilarityMetrics() {
        ElasticsearchStorageConfig.SimilarityMetric[] metrics =
            ElasticsearchStorageConfig.SimilarityMetric.values();

        assertEquals(3, metrics.length);
        assertEquals("cosine", ElasticsearchStorageConfig.SimilarityMetric.COSINE.getValue());
        assertEquals("dot_product", ElasticsearchStorageConfig.SimilarityMetric.DOT_PRODUCT.getValue());
        assertEquals("l2_norm", ElasticsearchStorageConfig.SimilarityMetric.L2_NORM.getValue());
    }

    @Test
    @DisplayName("Builder should allow chaining")
    void builderShouldAllowChaining() {
        ElasticsearchStorageConfig.Builder builder = ElasticsearchStorageConfig.builder();

        assertSame(builder, builder.uri("http://localhost"));
        assertSame(builder, builder.indexName("test"));
        assertSame(builder, builder.username("user"));
        assertSame(builder, builder.password("pass"));
        assertSame(builder, builder.apiKey("key"));
        assertSame(builder, builder.dimensions(768));
        assertSame(builder, builder.similarityMetric(ElasticsearchStorageConfig.SimilarityMetric.L2_NORM));
        assertSame(builder, builder.numCandidates(50));
        assertSame(builder, builder.hnswM(8));
        assertSame(builder, builder.hnswEfConstruction(50));
        assertSame(builder, builder.numberOfShards(2));
        assertSame(builder, builder.numberOfReplicas(1));
        assertSame(builder, builder.connectTimeout(Duration.ofSeconds(10)));
        assertSame(builder, builder.socketTimeout(Duration.ofSeconds(60)));
    }
}

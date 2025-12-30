package io.github.jamalianpour.semanticcache.embedding.openai;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OpenAI Embedding Config Tests")
class OpenAiEmbeddingConfigTest {

    @Test
    @DisplayName("Should create config with builder defaults")
    void shouldCreateConfigWithBuilderDefaults() {
        OpenAiEmbeddingConfig config = OpenAiEmbeddingConfig.builder("test-api-key").build();

        assertEquals("test-api-key", config.apiKey());
        assertEquals("text-embedding-3-small", config.model());
        assertEquals("https://api.openai.com/v1", config.baseUrl());
        assertEquals(100, config.batchSize());
        assertEquals(Duration.ofSeconds(30), config.timeout());
        assertEquals(3, config.maxRetries());
        assertEquals(Duration.ofMillis(500), config.retryDelay());
    }

    @Test
    @DisplayName("Should create config with custom values")
    void shouldCreateConfigWithCustomValues() {
        OpenAiEmbeddingConfig config = OpenAiEmbeddingConfig.builder("my-key")
            .model("text-embedding-3-large")
            .baseUrl("https://custom-endpoint.com")
            .batchSize(50)
            .timeout(Duration.ofSeconds(60))
            .maxRetries(5)
            .retryDelay(Duration.ofSeconds(1))
            .build();

        assertEquals("my-key", config.apiKey());
        assertEquals("text-embedding-3-large", config.model());
        assertEquals("https://custom-endpoint.com", config.baseUrl());
        assertEquals(50, config.batchSize());
        assertEquals(Duration.ofSeconds(60), config.timeout());
        assertEquals(5, config.maxRetries());
        assertEquals(Duration.ofSeconds(1), config.retryDelay());
    }

    @Test
    @DisplayName("Should throw exception for null apiKey")
    void shouldThrowExceptionForNullApiKey() {
        assertThrows(NullPointerException.class, () ->
            OpenAiEmbeddingConfig.builder(null).build()
        );
    }

    @Test
    @DisplayName("Should throw exception for batchSize below 1")
    void shouldThrowExceptionForBatchSizeBelowOne() {
        assertThrows(IllegalArgumentException.class, () ->
            OpenAiEmbeddingConfig.builder("key").batchSize(0).build()
        );
    }

    @Test
    @DisplayName("Should throw exception for batchSize above 2048")
    void shouldThrowExceptionForBatchSizeAbove2048() {
        assertThrows(IllegalArgumentException.class, () ->
            OpenAiEmbeddingConfig.builder("key").batchSize(2049).build()
        );
    }

    @Test
    @DisplayName("Should accept boundary batchSize values")
    void shouldAcceptBoundaryBatchSizeValues() {
        assertDoesNotThrow(() -> OpenAiEmbeddingConfig.builder("key").batchSize(1).build());
        assertDoesNotThrow(() -> OpenAiEmbeddingConfig.builder("key").batchSize(2048).build());
    }

    @Test
    @DisplayName("Should return correct dimensions for text-embedding-3-small")
    void shouldReturnCorrectDimensionsForSmallModel() {
        OpenAiEmbeddingConfig config = OpenAiEmbeddingConfig.builder("key")
            .model("text-embedding-3-small")
            .build();

        assertEquals(1536, config.getDimensions());
    }

    @Test
    @DisplayName("Should return correct dimensions for text-embedding-3-large")
    void shouldReturnCorrectDimensionsForLargeModel() {
        OpenAiEmbeddingConfig config = OpenAiEmbeddingConfig.builder("key")
            .model("text-embedding-3-large")
            .build();

        assertEquals(3072, config.getDimensions());
    }

    @Test
    @DisplayName("Should return correct dimensions for text-embedding-ada-002")
    void shouldReturnCorrectDimensionsForAdaModel() {
        OpenAiEmbeddingConfig config = OpenAiEmbeddingConfig.builder("key")
            .model("text-embedding-ada-002")
            .build();

        assertEquals(1536, config.getDimensions());
    }

    @Test
    @DisplayName("Should return default dimensions for unknown model")
    void shouldReturnDefaultDimensionsForUnknownModel() {
        OpenAiEmbeddingConfig config = OpenAiEmbeddingConfig.builder("key")
            .model("unknown-model")
            .build();

        assertEquals(1536, config.getDimensions());
    }

    @Test
    @DisplayName("Builder should allow chaining")
    void builderShouldAllowChaining() {
        OpenAiEmbeddingConfig.Builder builder = OpenAiEmbeddingConfig.builder("key");

        assertSame(builder, builder.model("model"));
        assertSame(builder, builder.baseUrl("url"));
        assertSame(builder, builder.batchSize(50));
        assertSame(builder, builder.timeout(Duration.ofSeconds(10)));
        assertSame(builder, builder.maxRetries(5));
        assertSame(builder, builder.retryDelay(Duration.ofSeconds(1)));
    }
}

package io.github.jamalianpour.semanticcache.embedding.openai;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Ollama Embedding Config Tests")
class OllamaEmbeddingConfigTest {

    @Test
    @DisplayName("Should create config with defaults")
    void shouldCreateConfigWithDefaults() {
        OllamaEmbeddingConfig config = OllamaEmbeddingConfig.defaults();

        assertEquals("http://localhost:11434", config.baseUrl());
        assertEquals("nomic-embed-text", config.model());
        assertEquals(Duration.ofSeconds(60), config.timeout());
    }

    @Test
    @DisplayName("Should create config with builder defaults")
    void shouldCreateConfigWithBuilderDefaults() {
        OllamaEmbeddingConfig config = OllamaEmbeddingConfig.builder().build();

        assertEquals("http://localhost:11434", config.baseUrl());
        assertEquals("nomic-embed-text", config.model());
        assertEquals(Duration.ofSeconds(60), config.timeout());
    }

    @Test
    @DisplayName("Should create config with custom values")
    void shouldCreateConfigWithCustomValues() {
        OllamaEmbeddingConfig config = OllamaEmbeddingConfig.builder()
            .baseUrl("http://custom-host:11434")
            .model("mxbai-embed-large")
            .timeout(Duration.ofSeconds(120))
            .build();

        assertEquals("http://custom-host:11434", config.baseUrl());
        assertEquals("mxbai-embed-large", config.model());
        assertEquals(Duration.ofSeconds(120), config.timeout());
    }

    @Test
    @DisplayName("Should throw exception for null baseUrl")
    void shouldThrowExceptionForNullBaseUrl() {
        assertThrows(NullPointerException.class, () ->
            new OllamaEmbeddingConfig(null, "model", Duration.ofSeconds(60))
        );
    }

    @Test
    @DisplayName("Should throw exception for null model")
    void shouldThrowExceptionForNullModel() {
        assertThrows(NullPointerException.class, () ->
            OllamaEmbeddingConfig.builder().model(null).build()
        );
    }

    @Test
    @DisplayName("Builder should allow chaining")
    void builderShouldAllowChaining() {
        OllamaEmbeddingConfig.Builder builder = OllamaEmbeddingConfig.builder();

        assertSame(builder, builder.baseUrl("url"));
        assertSame(builder, builder.model("model"));
        assertSame(builder, builder.timeout(Duration.ofSeconds(30)));
    }
}

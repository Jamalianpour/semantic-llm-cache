package io.github.jamalianpour.semanticcache.spring.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Embedding Properties Tests")
class EmbeddingPropertiesTest {

    @Test
    @DisplayName("Should have default values")
    void shouldHaveDefaultValues() {
        SemanticCacheProperties.EmbeddingProperties props = new SemanticCacheProperties.EmbeddingProperties();

        assertEquals("openai", props.getProvider());
        assertEquals("text-embedding-3-small", props.getModel());
        assertEquals(1536, props.getDimensions());
        assertEquals(100, props.getBatchSize());
        assertEquals(Duration.ofSeconds(30), props.getTimeout());
        assertEquals(3, props.getMaxRetries());
        assertNull(props.getApiKey());
        assertNull(props.getBaseUrl());
    }

    @Test
    @DisplayName("Should set provider")
    void shouldSetProvider() {
        SemanticCacheProperties.EmbeddingProperties props = new SemanticCacheProperties.EmbeddingProperties();
        props.setProvider("onnx");

        assertEquals("onnx", props.getProvider());
    }

    @Test
    @DisplayName("Should set model")
    void shouldSetModel() {
        SemanticCacheProperties.EmbeddingProperties props = new SemanticCacheProperties.EmbeddingProperties();
        props.setModel("text-embedding-ada-002");

        assertEquals("text-embedding-ada-002", props.getModel());
    }

    @Test
    @DisplayName("Should set API key")
    void shouldSetApiKey() {
        SemanticCacheProperties.EmbeddingProperties props = new SemanticCacheProperties.EmbeddingProperties();
        props.setApiKey("sk-test-key");

        assertEquals("sk-test-key", props.getApiKey());
    }

    @Test
    @DisplayName("Should set base URL")
    void shouldSetBaseUrl() {
        SemanticCacheProperties.EmbeddingProperties props = new SemanticCacheProperties.EmbeddingProperties();
        props.setBaseUrl("https://custom-api.example.com");

        assertEquals("https://custom-api.example.com", props.getBaseUrl());
    }

    @Test
    @DisplayName("Should set dimensions")
    void shouldSetDimensions() {
        SemanticCacheProperties.EmbeddingProperties props = new SemanticCacheProperties.EmbeddingProperties();
        props.setDimensions(768);

        assertEquals(768, props.getDimensions());
    }

    @Test
    @DisplayName("Should set batch size")
    void shouldSetBatchSize() {
        SemanticCacheProperties.EmbeddingProperties props = new SemanticCacheProperties.EmbeddingProperties();
        props.setBatchSize(50);

        assertEquals(50, props.getBatchSize());
    }

    @Test
    @DisplayName("Should set timeout")
    void shouldSetTimeout() {
        SemanticCacheProperties.EmbeddingProperties props = new SemanticCacheProperties.EmbeddingProperties();
        props.setTimeout(Duration.ofMinutes(1));

        assertEquals(Duration.ofMinutes(1), props.getTimeout());
    }

    @Test
    @DisplayName("Should set max retries")
    void shouldSetMaxRetries() {
        SemanticCacheProperties.EmbeddingProperties props = new SemanticCacheProperties.EmbeddingProperties();
        props.setMaxRetries(5);

        assertEquals(5, props.getMaxRetries());
    }

    @Test
    @DisplayName("Should have Azure-specific defaults")
    void shouldHaveAzureSpecificDefaults() {
        SemanticCacheProperties.EmbeddingProperties props = new SemanticCacheProperties.EmbeddingProperties();

        assertNull(props.getAzureEndpoint());
        assertNull(props.getAzureDeployment());
        assertEquals("2024-02-01", props.getAzureApiVersion());
    }

    @Test
    @DisplayName("Should set Azure endpoint")
    void shouldSetAzureEndpoint() {
        SemanticCacheProperties.EmbeddingProperties props = new SemanticCacheProperties.EmbeddingProperties();
        props.setAzureEndpoint("https://my-openai.openai.azure.com");

        assertEquals("https://my-openai.openai.azure.com", props.getAzureEndpoint());
    }

    @Test
    @DisplayName("Should set Azure deployment")
    void shouldSetAzureDeployment() {
        SemanticCacheProperties.EmbeddingProperties props = new SemanticCacheProperties.EmbeddingProperties();
        props.setAzureDeployment("my-embedding-deployment");

        assertEquals("my-embedding-deployment", props.getAzureDeployment());
    }

    @Test
    @DisplayName("Should set Azure API version")
    void shouldSetAzureApiVersion() {
        SemanticCacheProperties.EmbeddingProperties props = new SemanticCacheProperties.EmbeddingProperties();
        props.setAzureApiVersion("2023-05-15");

        assertEquals("2023-05-15", props.getAzureApiVersion());
    }

    @Test
    @DisplayName("Should have Ollama defaults")
    void shouldHaveOllamaDefaults() {
        SemanticCacheProperties.EmbeddingProperties props = new SemanticCacheProperties.EmbeddingProperties();

        assertEquals("http://localhost:11434", props.getOllamaBaseUrl());
    }

    @Test
    @DisplayName("Should set Ollama base URL")
    void shouldSetOllamaBaseUrl() {
        SemanticCacheProperties.EmbeddingProperties props = new SemanticCacheProperties.EmbeddingProperties();
        props.setOllamaBaseUrl("http://custom-ollama:11434");

        assertEquals("http://custom-ollama:11434", props.getOllamaBaseUrl());
    }
}

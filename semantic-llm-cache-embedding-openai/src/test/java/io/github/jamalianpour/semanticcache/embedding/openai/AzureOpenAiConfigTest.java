package io.github.jamalianpour.semanticcache.embedding.openai;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Azure OpenAI Config Tests")
class AzureOpenAiConfigTest {

    @Test
    @DisplayName("Should create config with builder defaults")
    void shouldCreateConfigWithBuilderDefaults() {
        AzureOpenAiConfig config = AzureOpenAiConfig.builder(
            "https://my-resource.openai.azure.com",
            "api-key",
            "deployment-name"
        ).build();

        assertEquals("https://my-resource.openai.azure.com", config.endpoint());
        assertEquals("api-key", config.apiKey());
        assertEquals("deployment-name", config.deploymentName());
        assertEquals("2024-02-01", config.apiVersion());
        assertEquals(1536, config.dimensions());
        assertEquals(Duration.ofSeconds(30), config.timeout());
    }

    @Test
    @DisplayName("Should create config with custom values")
    void shouldCreateConfigWithCustomValues() {
        AzureOpenAiConfig config = AzureOpenAiConfig.builder(
            "https://custom.openai.azure.com",
            "custom-key",
            "custom-deployment"
        )
            .apiVersion("2024-06-01")
            .dimensions(3072)
            .timeout(Duration.ofSeconds(60))
            .build();

        assertEquals("https://custom.openai.azure.com", config.endpoint());
        assertEquals("custom-key", config.apiKey());
        assertEquals("custom-deployment", config.deploymentName());
        assertEquals("2024-06-01", config.apiVersion());
        assertEquals(3072, config.dimensions());
        assertEquals(Duration.ofSeconds(60), config.timeout());
    }

    @Test
    @DisplayName("Should throw exception for null endpoint")
    void shouldThrowExceptionForNullEndpoint() {
        assertThrows(NullPointerException.class, () ->
            AzureOpenAiConfig.builder(null, "key", "deployment").build()
        );
    }

    @Test
    @DisplayName("Should throw exception for null apiKey")
    void shouldThrowExceptionForNullApiKey() {
        assertThrows(NullPointerException.class, () ->
            AzureOpenAiConfig.builder("endpoint", null, "deployment").build()
        );
    }

    @Test
    @DisplayName("Should throw exception for null deploymentName")
    void shouldThrowExceptionForNullDeploymentName() {
        assertThrows(NullPointerException.class, () ->
            AzureOpenAiConfig.builder("endpoint", "key", null).build()
        );
    }

    @Test
    @DisplayName("Builder should allow chaining")
    void builderShouldAllowChaining() {
        AzureOpenAiConfig.Builder builder = AzureOpenAiConfig.builder(
            "endpoint", "key", "deployment"
        );

        assertSame(builder, builder.apiVersion("2024-01-01"));
        assertSame(builder, builder.dimensions(768));
        assertSame(builder, builder.timeout(Duration.ofSeconds(10)));
    }
}

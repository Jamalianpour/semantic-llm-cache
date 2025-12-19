package io.github.jamalianpour.semanticcache.embedding.openai;

import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;

/**
 * Factory for creating OpenAI embedding provider instances.
 */
public final class OpenAiEmbeddingFactory {

    private OpenAiEmbeddingFactory() {}

    /**
     * Create with API key using default model (text-embedding-3-small).
     */
    public static EmbeddingProvider create(String apiKey) {
        return new OpenAiEmbeddingProvider(
                OpenAiEmbeddingConfig.builder(apiKey).build()
        );
    }

    /**
     * Create with API key and model.
     */
    public static EmbeddingProvider create(String apiKey, String model) {
        return new OpenAiEmbeddingProvider(
                OpenAiEmbeddingConfig.builder(apiKey)
                        .model(model)
                        .build()
        );
    }

    /**
     * Create with API key and model enum.
     */
    public static EmbeddingProvider create(String apiKey, OpenAiModel model) {
        return new OpenAiEmbeddingProvider(
                OpenAiEmbeddingConfig.builder(apiKey)
                        .model(model.getModelName())
                        .build()
        );
    }

    /**
     * Create with custom configuration.
     */
    public static EmbeddingProvider create(OpenAiEmbeddingConfig config) {
        return new OpenAiEmbeddingProvider(config);
    }

    /**
     * Create for Azure OpenAI endpoint.
     */
    public static EmbeddingProvider createAzure(String apiKey, String endpoint, String deploymentName) {
        return new OpenAiEmbeddingProvider(
                OpenAiEmbeddingConfig.builder(apiKey)
                        .baseUrl(endpoint + "/openai/deployments/" + deploymentName)
                        .model(deploymentName)
                        .build()
        );
    }

    /**
     * Create for OpenAI-compatible endpoint (e.g., local Ollama, LM Studio).
     */
    public static EmbeddingProvider createCompatible(String baseUrl, String model) {
        return new OpenAiEmbeddingProvider(
                OpenAiEmbeddingConfig.builder("not-required")
                        .baseUrl(baseUrl)
                        .model(model)
                        .build()
        );
    }
}
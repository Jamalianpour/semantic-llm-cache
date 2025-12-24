package io.github.jamalianpour.semanticcache.embedding.openai;

import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;

/**
 * A factory class for creating and configuring instances of {@link EmbeddingProvider}
 * that use OpenAI's embedding models. This factory provides various static methods
 * to create providers with different configurations including standard OpenAI API,
 * Azure OpenAI, and compatible endpoints.
 *
 * <p>Example usage:
 * <pre>{@code
 * // Standard OpenAI API
 * EmbeddingProvider provider = OpenAiEmbeddingFactory.create("your-api-key");
 *
 * // With custom model
 * EmbeddingProvider customModelProvider = OpenAiEmbeddingFactory.create("your-api-key", "text-embedding-3-large");
 * }</pre>
 * </p>
 */
public final class OpenAiEmbeddingFactory {

    private OpenAiEmbeddingFactory() {}

    /**
     * Creates an {@link EmbeddingProvider} instance with the specified API key,
     * using the default model (text-embedding-3-small).
     *
     * @param apiKey The OpenAI API key for authentication
     * @return A configured {@link EmbeddingProvider} instance
     * @throws IllegalArgumentException if the API key is null or empty
     */
    public static EmbeddingProvider create(String apiKey) {
        return new OpenAiEmbeddingProvider(
                OpenAiEmbeddingConfig.builder(apiKey).build()
        );
    }

    /**
     * Creates an {@link EmbeddingProvider} instance with the specified API key and model.
     *
     * @param apiKey The OpenAI API key for authentication
     * @param model The model name to use for embeddings (e.g., "text-embedding-3-large")
     * @return A configured {@link EmbeddingProvider} instance
     * @throws IllegalArgumentException if either the API key or model is null or empty
     */
    public static EmbeddingProvider create(String apiKey, String model) {
        return new OpenAiEmbeddingProvider(
                OpenAiEmbeddingConfig.builder(apiKey)
                        .model(model)
                        .build()
        );
    }

    /**
     * Creates an {@link EmbeddingProvider} instance with the specified API key
     * and a predefined {@link OpenAiModel}.
     *
     * @param apiKey The OpenAI API key for authentication
     * @param model The {@link OpenAiModel} enum value specifying the model to use
     * @return A configured {@link EmbeddingProvider} instance
     * @throws IllegalArgumentException if the API key is null or empty, or model is null
     */
    public static EmbeddingProvider create(String apiKey, OpenAiModel model) {
        return new OpenAiEmbeddingProvider(
                OpenAiEmbeddingConfig.builder(apiKey)
                        .model(model.getModelName())
                        .build()
        );
    }

    /**
     * Creates an {@link EmbeddingProvider} instance with a custom configuration.
     *
     * @param config The {@link OpenAiEmbeddingConfig} containing all configuration parameters
     * @return A configured {@link EmbeddingProvider} instance
     * @throws IllegalArgumentException if the provided config is null
     */
    public static EmbeddingProvider create(OpenAiEmbeddingConfig config) {
        return new OpenAiEmbeddingProvider(config);
    }

    /**
     * Creates an {@link EmbeddingProvider} instance configured for Azure OpenAI endpoints.
     *
     * @param apiKey The Azure OpenAI API key for authentication
     * @param endpoint The Azure OpenAI endpoint URL (e.g., "https://{your-resource-name}.openai.azure.com")
     * @param deploymentName The deployment name of the model in Azure OpenAI
     * @return A configured {@link EmbeddingProvider} instance for Azure OpenAI
     * @throws IllegalArgumentException if any parameter is null or empty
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
     * Creates an {@link EmbeddingProvider} instance for OpenAI-compatible endpoints.
     * This is useful for local or custom LLM services that implement the OpenAI API format.
     *
     * @param baseUrl The base URL of the compatible API endpoint
     * @param model The model name to use with the compatible endpoint
     * @return A configured {@link EmbeddingProvider} instance for the compatible endpoint
     * @throws IllegalArgumentException if either the baseUrl or model is null or empty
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
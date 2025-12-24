package io.github.jamalianpour.semanticcache.embedding.openai;

import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;

/**
 * A factory class for creating and configuring instances of {@link EmbeddingProvider}
 * that use Ollama's embedding models. This factory provides various static methods
 * to create providers with different configurations for local Ollama instances.
 *
 * <p>Example usage:
 * <pre>{@code
 * // Default configuration (localhost:11434, nomic-embed-text)
 * EmbeddingProvider provider = OllamaEmbeddingFactory.create();
 *
 * // With custom model
 * EmbeddingProvider customModelProvider = OllamaEmbeddingFactory.create("llama2:7b");
 * }</pre>
 * </p>
 */
public final class OllamaEmbeddingFactory {

    private OllamaEmbeddingFactory() {
    }

    /**
     * Creates an {@link EmbeddingProvider} instance with default configuration.
     * Uses localhost:11434 as the base URL and "nomic-embed-text" as the model.
     *
     * @return A configured {@link EmbeddingProvider} instance with default settings
     */
    public static EmbeddingProvider create() {
        return new OllamaEmbeddingProvider(OllamaEmbeddingConfig.defaults());
    }

    /**
     * Creates an {@link EmbeddingProvider} instance with the specified model,
     * using the default base URL (localhost:11434).
     *
     * @param model The model name to use for embeddings (e.g., "llama2:7b")
     * @return A configured {@link EmbeddingProvider} instance
     * @throws IllegalArgumentException if the model is null or empty
     */
    public static EmbeddingProvider create(String model) {
        return new OllamaEmbeddingProvider(
                OllamaEmbeddingConfig.builder()
                        .model(model)
                        .build()
        );
    }

    /**
     * Creates an {@link EmbeddingProvider} instance with custom base URL and model.
     * This is useful when running Ollama on a non-default host or port.
     *
     * @param baseUrl The base URL of the Ollama server (e.g., "http://localhost:11434")
     * @param model The model name to use for embeddings
     * @return A configured {@link EmbeddingProvider} instance
     * @throws IllegalArgumentException if either baseUrl or model is null or empty
     */
    public static EmbeddingProvider create(String baseUrl, String model) {
        return new OllamaEmbeddingProvider(
                OllamaEmbeddingConfig.builder()
                        .baseUrl(baseUrl)
                        .model(model)
                        .build()
        );
    }

    /**
     * Creates an {@link EmbeddingProvider} instance with a custom configuration.
     * This provides full control over the Ollama embedding provider settings.
     *
     * @param config The {@link OllamaEmbeddingConfig} containing all configuration parameters
     * @return A configured {@link EmbeddingProvider} instance
     * @throws IllegalArgumentException if the provided config is null
     */
    public static EmbeddingProvider create(OllamaEmbeddingConfig config) {
        return new OllamaEmbeddingProvider(config);
    }
}
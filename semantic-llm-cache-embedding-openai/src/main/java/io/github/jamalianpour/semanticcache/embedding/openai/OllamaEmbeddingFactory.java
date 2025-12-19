package io.github.jamalianpour.semanticcache.embedding.openai;

import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;

/**
 * Factory for creating Ollama embedding provider instances.
 */
public final class OllamaEmbeddingFactory {

    private OllamaEmbeddingFactory() {
    }

    /**
     * Create with default configuration (localhost:11434, nomic-embed-text).
     */
    public static EmbeddingProvider create() {
        return new OllamaEmbeddingProvider(OllamaEmbeddingConfig.defaults());
    }

    /**
     * Create with custom model.
     */
    public static EmbeddingProvider create(String model) {
        return new OllamaEmbeddingProvider(
                OllamaEmbeddingConfig.builder()
                        .model(model)
                        .build()
        );
    }

    /**
     * Create with custom base URL and model.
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
     * Create with custom configuration.
     */
    public static EmbeddingProvider create(OllamaEmbeddingConfig config) {
        return new OllamaEmbeddingProvider(config);
    }
}
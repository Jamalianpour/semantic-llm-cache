package io.github.jamalianpour.semanticcache.embedding.openai;

import java.time.Duration;
import java.util.Objects;

/**
 * Configuration for Ollama embedding provider.
 */
public record OllamaEmbeddingConfig(
        String baseUrl,
        String model,
        Duration timeout
) {
    public OllamaEmbeddingConfig {
        Objects.requireNonNull(baseUrl, "baseUrl must not be null");
        Objects.requireNonNull(model, "model must not be null");
    }

    /**
     * Creates an OllamaEmbeddingConfig with default settings.
     *
     * @return A new OllamaEmbeddingConfig with default values
     */
    public static OllamaEmbeddingConfig defaults() {
        return new OllamaEmbeddingConfig("http://localhost:11434", "nomic-embed-text", Duration.ofSeconds(60));
    }

    /**
     * Creates a new builder for constructing OllamaEmbeddingConfig.
     *
     * @return A new Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder class for constructing OllamaEmbeddingConfig instances.
     */
    public static class Builder {
        private String baseUrl = "http://localhost:11434";
        private String model = "nomic-embed-text";
        private Duration timeout = Duration.ofSeconds(60);

        /** Sets the base URL of the Ollama server. @param baseUrl The base URL @return This builder */
        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        /** Sets the model name. @param model The model name @return This builder */
        public Builder model(String model) {
            this.model = model;
            return this;
        }

        /** Sets the request timeout. @param timeout The timeout duration @return This builder */
        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        /**
         * Builds a new OllamaEmbeddingConfig with the configured values.
         *
         * @return A new OllamaEmbeddingConfig instance
         */
        public OllamaEmbeddingConfig build() {
            return new OllamaEmbeddingConfig(baseUrl, model, timeout);
        }
    }
}

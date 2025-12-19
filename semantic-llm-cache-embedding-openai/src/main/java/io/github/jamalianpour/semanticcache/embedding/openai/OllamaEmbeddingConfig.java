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

    public static OllamaEmbeddingConfig defaults() {
        return new OllamaEmbeddingConfig("http://localhost:11434", "nomic-embed-text", Duration.ofSeconds(60));
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String baseUrl = "http://localhost:11434";
        private String model = "nomic-embed-text";
        private Duration timeout = Duration.ofSeconds(60);

        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        public Builder model(String model) {
            this.model = model;
            return this;
        }

        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        public OllamaEmbeddingConfig build() {
            return new OllamaEmbeddingConfig(baseUrl, model, timeout);
        }
    }
}

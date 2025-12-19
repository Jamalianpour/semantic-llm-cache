package io.github.jamalianpour.semanticcache.embedding.openai;


import java.time.Duration;
import java.util.Objects;

/**
 * Configuration for OpenAI embedding provider.
 */
public record OpenAiEmbeddingConfig(
        String apiKey,
        String model,
        String baseUrl,
        int batchSize,
        Duration timeout,
        int maxRetries,
        Duration retryDelay
) {
    public OpenAiEmbeddingConfig {
        Objects.requireNonNull(apiKey, "apiKey must not be null");
        Objects.requireNonNull(model, "model must not be null");
        if (batchSize < 1 || batchSize > 2048) {
            throw new IllegalArgumentException("batchSize must be between 1 and 2048");
        }
    }

    /**
     * Get embedding dimensions based on model.
     */
    public int getDimensions() {
        return switch (model) {
            case "text-embedding-3-small" -> 1536;
            case "text-embedding-3-large" -> 3072;
            case "text-embedding-ada-002" -> 1536;
            default -> 1536; // Default fallback
        };
    }

    public static Builder builder(String apiKey) {
        return new Builder(apiKey);
    }

    public static class Builder {
        private final String apiKey;
        private String model = "text-embedding-3-small";
        private String baseUrl = "https://api.openai.com/v1";
        private int batchSize = 100;
        private Duration timeout = Duration.ofSeconds(30);
        private int maxRetries = 3;
        private Duration retryDelay = Duration.ofMillis(500);

        private Builder(String apiKey) {
            this.apiKey = apiKey;
        }

        public Builder model(String model) {
            this.model = model;
            return this;
        }

        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        public Builder batchSize(int batchSize) {
            this.batchSize = batchSize;
            return this;
        }

        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        public Builder maxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
            return this;
        }

        public Builder retryDelay(Duration retryDelay) {
            this.retryDelay = retryDelay;
            return this;
        }

        public OpenAiEmbeddingConfig build() {
            return new OpenAiEmbeddingConfig(
                    apiKey, model, baseUrl, batchSize, timeout, maxRetries, retryDelay
            );
        }
    }
}
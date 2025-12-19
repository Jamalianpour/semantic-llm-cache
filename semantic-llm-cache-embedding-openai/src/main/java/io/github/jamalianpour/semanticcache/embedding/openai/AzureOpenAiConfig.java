package io.github.jamalianpour.semanticcache.embedding.openai;

import java.time.Duration;
import java.util.Objects;

/**
 * Configuration for Azure OpenAI embedding provider.
 */
public record AzureOpenAiConfig(
        String endpoint,
        String apiKey,
        String deploymentName,
        String apiVersion,
        int dimensions,
        Duration timeout
) {
    public AzureOpenAiConfig {
        Objects.requireNonNull(endpoint, "endpoint must not be null");
        Objects.requireNonNull(apiKey, "apiKey must not be null");
        Objects.requireNonNull(deploymentName, "deploymentName must not be null");
    }

    public static Builder builder(String endpoint, String apiKey, String deploymentName) {
        return new Builder(endpoint, apiKey, deploymentName);
    }

    public static class Builder {
        private final String endpoint;
        private final String apiKey;
        private final String deploymentName;
        private String apiVersion = "2024-02-01";
        private int dimensions = 1536;
        private Duration timeout = Duration.ofSeconds(30);

        private Builder(String endpoint, String apiKey, String deploymentName) {
            this.endpoint = endpoint;
            this.apiKey = apiKey;
            this.deploymentName = deploymentName;
        }

        public Builder apiVersion(String apiVersion) {
            this.apiVersion = apiVersion;
            return this;
        }

        public Builder dimensions(int dimensions) {
            this.dimensions = dimensions;
            return this;
        }

        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        public AzureOpenAiConfig build() {
            return new AzureOpenAiConfig(endpoint, apiKey, deploymentName, apiVersion, dimensions, timeout);
        }
    }
}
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

    /**
     * Creates a new builder for constructing AzureOpenAiConfig.
     *
     * @param endpoint The Azure OpenAI endpoint URL
     * @param apiKey The API key for authentication
     * @param deploymentName The deployment name of the model
     * @return A new Builder instance
     */
    public static Builder builder(String endpoint, String apiKey, String deploymentName) {
        return new Builder(endpoint, apiKey, deploymentName);
    }

    /**
     * Builder class for constructing AzureOpenAiConfig instances.
     */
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

        /** Sets the API version. @param apiVersion The Azure API version @return This builder */
        public Builder apiVersion(String apiVersion) {
            this.apiVersion = apiVersion;
            return this;
        }

        /** Sets the embedding dimensions. @param dimensions The number of dimensions @return This builder */
        public Builder dimensions(int dimensions) {
            this.dimensions = dimensions;
            return this;
        }

        /** Sets the request timeout. @param timeout The timeout duration @return This builder */
        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        /**
         * Builds a new AzureOpenAiConfig with the configured values.
         *
         * @return A new AzureOpenAiConfig instance
         */
        public AzureOpenAiConfig build() {
            return new AzureOpenAiConfig(endpoint, apiKey, deploymentName, apiVersion, dimensions, timeout);
        }
    }
}
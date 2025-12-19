package io.github.jamalianpour.semanticcache.spring.config;

import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Auto-configuration for embedding providers.
 */
@Configuration
public class EmbeddingAutoConfiguration {

    private static final Logger log = LoggerFactory.getLogger(EmbeddingAutoConfiguration.class);

    @Configuration
    @ConditionalOnProperty(prefix = "semantic-cache.embedding", name = "provider", havingValue = "openai", matchIfMissing = true)
    @ConditionalOnClass(name = "io.github.semanticcache.embedding.openai.OpenAiEmbeddingProvider")
    static class OpenAiEmbeddingAutoConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public EmbeddingProvider openAiEmbeddingProvider(SemanticCacheProperties properties) {
            log.info("Configuring OpenAI embedding provider");

            SemanticCacheProperties.EmbeddingProperties embeddingProps = properties.getEmbedding();

            try {
                Class<?> configClass = Class.forName(
                        "io.github.semanticcache.embedding.openai.OpenAiEmbeddingConfig");
                Class<?> providerClass = Class.forName(
                        "io.github.semanticcache.embedding.openai.OpenAiEmbeddingProvider");

                // Build config using builder
                Object builder = configClass.getMethod("builder", String.class)
                        .invoke(null, embeddingProps.getApiKey());

                builder = builder.getClass().getMethod("model", String.class)
                        .invoke(builder, embeddingProps.getModel());

                if (embeddingProps.getBaseUrl() != null) {
                    builder = builder.getClass().getMethod("baseUrl", String.class)
                            .invoke(builder, embeddingProps.getBaseUrl());
                }

                builder = builder.getClass().getMethod("batchSize", int.class)
                        .invoke(builder, embeddingProps.getBatchSize());

                builder = builder.getClass().getMethod("timeout", java.time.Duration.class)
                        .invoke(builder, embeddingProps.getTimeout());

                builder = builder.getClass().getMethod("maxRetries", int.class)
                        .invoke(builder, embeddingProps.getMaxRetries());

                Object config = builder.getClass().getMethod("build").invoke(builder);

                return (EmbeddingProvider) providerClass
                        .getConstructor(configClass)
                        .newInstance(config);

            } catch (Exception e) {
                throw new IllegalStateException("Failed to create OpenAI embedding provider", e);
            }
        }
    }

    @Configuration
    @ConditionalOnProperty(prefix = "semantic-cache.embedding", name = "provider", havingValue = "azure")
    @ConditionalOnClass(name = "io.github.semanticcache.embedding.openai.AzureOpenAiEmbeddingProvider")
    static class AzureOpenAiEmbeddingAutoConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public EmbeddingProvider azureOpenAiEmbeddingProvider(SemanticCacheProperties properties) {
            log.info("Configuring Azure OpenAI embedding provider");

            SemanticCacheProperties.EmbeddingProperties embeddingProps = properties.getEmbedding();

            try {
                Class<?> configClass = Class.forName(
                        "io.github.semanticcache.embedding.openai.AzureOpenAiConfig");
                Class<?> providerClass = Class.forName(
                        "io.github.semanticcache.embedding.openai.AzureOpenAiEmbeddingProvider");

                Object builder = configClass.getMethod("builder", String.class, String.class, String.class)
                        .invoke(null,
                                embeddingProps.getAzureEndpoint(),
                                embeddingProps.getApiKey(),
                                embeddingProps.getAzureDeployment());

                builder = builder.getClass().getMethod("apiVersion", String.class)
                        .invoke(builder, embeddingProps.getAzureApiVersion());

                builder = builder.getClass().getMethod("dimensions", int.class)
                        .invoke(builder, embeddingProps.getDimensions());

                builder = builder.getClass().getMethod("timeout", java.time.Duration.class)
                        .invoke(builder, embeddingProps.getTimeout());

                Object config = builder.getClass().getMethod("build").invoke(builder);

                return (EmbeddingProvider) providerClass
                        .getConstructor(configClass)
                        .newInstance(config);

            } catch (Exception e) {
                throw new IllegalStateException("Failed to create Azure OpenAI embedding provider", e);
            }
        }
    }

    @Configuration
    @ConditionalOnProperty(prefix = "semantic-cache.embedding", name = "provider", havingValue = "ollama")
    @ConditionalOnClass(name = "io.github.semanticcache.embedding.openai.OllamaEmbeddingProvider")
    static class OllamaEmbeddingAutoConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public EmbeddingProvider ollamaEmbeddingProvider(SemanticCacheProperties properties) {
            log.info("Configuring Ollama embedding provider");

            SemanticCacheProperties.EmbeddingProperties embeddingProps = properties.getEmbedding();

            try {
                Class<?> configClass = Class.forName(
                        "io.github.semanticcache.embedding.openai.OllamaEmbeddingConfig");
                Class<?> providerClass = Class.forName(
                        "io.github.semanticcache.embedding.openai.OllamaEmbeddingProvider");

                Object builder = configClass.getMethod("builder").invoke(null);

                builder = builder.getClass().getMethod("baseUrl", String.class)
                        .invoke(builder, embeddingProps.getOllamaBaseUrl());

                builder = builder.getClass().getMethod("model", String.class)
                        .invoke(builder, embeddingProps.getModel());

                builder = builder.getClass().getMethod("timeout", java.time.Duration.class)
                        .invoke(builder, embeddingProps.getTimeout());

                Object config = builder.getClass().getMethod("build").invoke(builder);

                return (EmbeddingProvider) providerClass
                        .getConstructor(configClass)
                        .newInstance(config);

            } catch (Exception e) {
                throw new IllegalStateException("Failed to create Ollama embedding provider", e);
            }
        }
    }
}
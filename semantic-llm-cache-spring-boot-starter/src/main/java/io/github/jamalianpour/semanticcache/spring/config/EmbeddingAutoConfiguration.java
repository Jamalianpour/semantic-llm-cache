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

    /**
     * Auto-configuration for OpenAI embedding provider.
     * This configuration is activated when 'semantic-cache.embedding.provider=openai' or when no provider is specified.
     */
    @Configuration
    @ConditionalOnProperty(prefix = "semantic-cache.embedding", name = "provider", havingValue = "openai", matchIfMissing = true)
    @ConditionalOnClass(name = "io.github.jamalianpour.semanticcache.embedding.openai.OpenAiEmbeddingProvider")
    @ConditionalOnMissingBean(EmbeddingProvider.class)
    static class OpenAiEmbeddingAutoConfiguration {

        /**
         * Creates and configures an instance of {@link EmbeddingProvider} for OpenAI.
         *
         * @param properties the semantic cache properties containing OpenAI configuration
         * @return a configured {@link EmbeddingProvider} instance for OpenAI
         * @throws IllegalStateException if the OpenAI embedding provider cannot be created
         */
        @Bean
        @ConditionalOnMissingBean
        public EmbeddingProvider openAiEmbeddingProvider(SemanticCacheProperties properties) {
            log.info("Configuring OpenAI embedding provider");

            SemanticCacheProperties.EmbeddingProperties embeddingProps = properties.getEmbedding();

            try {
                Class<?> configClass = Class.forName(
                        "io.github.jamalianpour.semanticcache.embedding.openai.OpenAiEmbeddingConfig");
                Class<?> providerClass = Class.forName(
                        "io.github.jamalianpour.semanticcache.embedding.openai.OpenAiEmbeddingProvider");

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

    /**
     * Auto-configuration for Azure OpenAI embedding provider.
     * This configuration is activated when 'semantic-cache.embedding.provider=azure'.
     */
    @Configuration
    @ConditionalOnProperty(prefix = "semantic-cache.embedding", name = "provider", havingValue = "azure")
    @ConditionalOnClass(name = "io.github.jamalianpour.semanticcache.embedding.openai.AzureOpenAiEmbeddingProvider")
    static class AzureOpenAiEmbeddingAutoConfiguration {

        /**
         * Creates and configures an instance of {@link EmbeddingProvider} for Azure OpenAI.
         *
         * @param properties the semantic cache properties containing Azure OpenAI configuration
         * @return a configured {@link EmbeddingProvider} instance for Azure OpenAI
         * @throws IllegalStateException if the Azure OpenAI embedding provider cannot be created
         */
        @Bean
        @ConditionalOnMissingBean
        public EmbeddingProvider azureOpenAiEmbeddingProvider(SemanticCacheProperties properties) {
            log.info("Configuring Azure OpenAI embedding provider");

            SemanticCacheProperties.EmbeddingProperties embeddingProps = properties.getEmbedding();

            try {
                Class<?> configClass = Class.forName(
                        "io.github.jamalianpour.semanticcache.embedding.openai.AzureOpenAiConfig");
                Class<?> providerClass = Class.forName(
                        "io.github.jamalianpour.semanticcache.embedding.openai.AzureOpenAiEmbeddingProvider");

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

    /**
     * Auto-configuration for Ollama embedding provider.
     * This configuration is activated when 'semantic-cache.embedding.provider=ollama'.
     */
    @Configuration
    @ConditionalOnProperty(prefix = "semantic-cache.embedding", name = "provider", havingValue = "ollama")
    @ConditionalOnClass(name = "io.github.jamalianpour.semanticcache.embedding.openai.OllamaEmbeddingProvider")
    static class OllamaEmbeddingAutoConfiguration {

        /**
         * Creates and configures an instance of {@link EmbeddingProvider} for Ollama.
         *
         * @param properties the semantic cache properties containing Ollama configuration
         * @return a configured {@link EmbeddingProvider} instance for Ollama
         * @throws IllegalStateException if the Ollama embedding provider cannot be created
         */
        @Bean
        @ConditionalOnMissingBean
        public EmbeddingProvider ollamaEmbeddingProvider(SemanticCacheProperties properties) {
            log.info("Configuring Ollama embedding provider");

            SemanticCacheProperties.EmbeddingProperties embeddingProps = properties.getEmbedding();

            try {
                Class<?> configClass = Class.forName(
                        "io.github.jamalianpour.semanticcache.embedding.openai.OllamaEmbeddingConfig");
                Class<?> providerClass = Class.forName(
                        "io.github.jamalianpour.semanticcache.embedding.openai.OllamaEmbeddingProvider");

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

    /**
     * Auto-configuration for ONNX embedding provider.
     * This configuration is activated when 'semantic-cache.embedding.provider=onnx'.
     */
    @Configuration
    @ConditionalOnProperty(prefix = "semantic-cache.embedding", name = "provider", havingValue = "onnx")
    @ConditionalOnClass(name = "io.github.jamalianpour.semanticcache.embedding.onnx.OnnxEmbeddingProvider")
    static class OnnxEmbeddingAutoConfiguration {

        /**
         * Creates and configures an instance of {@link EmbeddingProvider} for ONNX models.
         * This method handles downloading the specified ONNX model if not already present
         * and initializes the embedding provider with the downloaded model.
         *
         * @param properties the semantic cache properties containing ONNX configuration
         * @return a configured {@link EmbeddingProvider} instance for ONNX
         * @throws IllegalStateException if the ONNX embedding provider cannot be created
         *                              or if the model cannot be downloaded
         */
        @Bean
        @ConditionalOnMissingBean
        public EmbeddingProvider onnxEmbeddingProvider(SemanticCacheProperties properties) {
            log.info("Configuring ONNX embedding provider");

            SemanticCacheProperties.EmbeddingProperties embeddingProps = properties.getEmbedding();
            SemanticCacheProperties.OnnxProperties onnxProps = embeddingProps.getOnnx();

            try {
                Class<?> modelDownloaderClass = Class.forName(
                        "io.github.jamalianpour.semanticcache.embedding.onnx.ModelDownloader");
                Class<?> pretrainedModelClass = Class.forName(
                        "io.github.jamalianpour.semanticcache.embedding.onnx.PretrainedModel");
                Class<?> factoryClass = Class.forName(
                        "io.github.jamalianpour.semanticcache.embedding.onnx.OnnxEmbeddingFactory");
                Class<?> configClass = Class.forName(
                        "io.github.jamalianpour.semanticcache.embedding.onnx.OnnxEmbeddingConfig");

                // Get pretrained model enum
                Object pretrainedModel = Enum.valueOf(
                        (Class<Enum>) pretrainedModelClass,
                        onnxProps.getPretrainedModel()
                );

                // Get repo ID for the model
                String repoId = (String) modelDownloaderClass
                        .getMethod("getRepoId", pretrainedModelClass)
                        .invoke(null, pretrainedModel);

                // Create model downloader and ensure model is downloaded
                Object downloader = modelDownloaderClass.getConstructor().newInstance();
                java.nio.file.Path modelDir = java.nio.file.Paths.get(onnxProps.getModelDirectory())
                        .resolve(onnxProps.getPretrainedModel().toLowerCase().replace("_", "-"));

                java.nio.file.Path downloadedPath = (java.nio.file.Path) modelDownloaderClass
                        .getMethod("ensureModel", String.class, java.nio.file.Path.class)
                        .invoke(downloader, repoId, modelDir);

                // Create provider using factory with pretrained model config
                return (EmbeddingProvider) factoryClass
                        .getMethod("create", java.nio.file.Path.class, pretrainedModelClass)
                        .invoke(null, downloadedPath, pretrainedModel);

            } catch (Exception e) {
                throw new IllegalStateException("Failed to create ONNX embedding provider", e);
            }
        }
    }
}
package io.github.jamalianpour.semanticcache.spring.config;

import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;
import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Auto-configuration class for setting up different storage backends for semantic cache.
 * This class provides configuration for in-memory, Redis, and Elasticsearch storage options
 * based on the application properties.
 */
@Configuration
public class StorageAutoConfiguration {

    private static final Logger log = LoggerFactory.getLogger(StorageAutoConfiguration.class);

    /**
     * Configuration class for in-memory storage backend.
     * This configuration is activated when 'semantic-cache.storage.type' is set to 'memory' or not specified.
     */
    @Configuration
    @ConditionalOnProperty(prefix = "semantic-cache.storage", name = "type", havingValue = "memory", matchIfMissing = true)
    @ConditionalOnClass(name = "io.github.jamalianpour.semanticcache.storage.memory.InMemoryVectorStorage")
    static class InMemoryStorageAutoConfiguration {

        /**
         * Creates and configures an in-memory vector storage bean.
         *
         * @param properties The semantic cache properties containing storage configuration
         * @return A configured VectorStorage instance using in-memory storage
         * @throws IllegalStateException if the in-memory storage cannot be created
         */
        @Bean
        @ConditionalOnMissingBean
        public VectorStorage inMemoryVectorStorage(SemanticCacheProperties properties) {
            log.info("Configuring in-memory vector storage");

            try {
                Class<?> configClass = Class.forName(
                        "io.github.jamalianpour.semanticcache.storage.memory.InMemoryStorageConfig");
                Class<?> storageClass = Class.forName(
                        "io.github.jamalianpour.semanticcache.storage.memory.InMemoryVectorStorage");

                Object builder = configClass.getMethod("builder").invoke(null);

                builder = builder.getClass().getMethod("maxEntries", long.class)
                        .invoke(builder, properties.getStorage().getMaxEntries());

                Object config = builder.getClass().getMethod("build").invoke(builder);

                return (VectorStorage) storageClass
                        .getConstructor(configClass)
                        .newInstance(config);

            } catch (Exception e) {
                throw new IllegalStateException("Failed to create in-memory storage", e);
            }
        }
    }

    /**
     * Configuration class for Redis storage backend.
     * This configuration is activated when 'semantic-cache.storage.type' is set to 'redis'.
     */
    @Configuration
    @ConditionalOnProperty(prefix = "semantic-cache.storage", name = "type", havingValue = "redis")
    @ConditionalOnClass(name = "io.github.jamalianpour.semanticcache.storage.redis.RedisVectorStorage")
    static class RedisStorageAutoConfiguration {

        /**
         * Creates and configures a Redis vector storage bean.
         * Uses the embedding provider to auto-detect vector dimensions if not explicitly configured.
         *
         * @param properties The semantic cache properties containing Redis configuration
         * @param embeddingProvider The embedding provider to get actual vector dimensions from
         * @return A configured VectorStorage instance using Redis
         * @throws IllegalStateException if the Redis storage cannot be created
         */
        @Bean
        @ConditionalOnMissingBean
        public VectorStorage redisVectorStorage(
                SemanticCacheProperties properties,
                EmbeddingProvider embeddingProvider) {

            // Auto-detect dimensions from embedding provider
            int dimensions = embeddingProvider.getDimensions();
            log.info("Configuring Redis vector storage with {} dimensions (from {})",
                    dimensions, embeddingProvider.getModelName());

            SemanticCacheProperties.StorageProperties storageProps = properties.getStorage();

            try {
                Class<?> configClass = Class.forName(
                        "io.github.jamalianpour.semanticcache.storage.redis.RedisStorageConfig");
                Class<?> storageClass = Class.forName(
                        "io.github.jamalianpour.semanticcache.storage.redis.RedisVectorStorage");

                Object builder = configClass.getMethod("builder").invoke(null);

                builder = builder.getClass().getMethod("uri", String.class)
                        .invoke(builder, storageProps.getRedisUri());

                builder = builder.getClass().getMethod("indexName", String.class)
                        .invoke(builder, storageProps.getRedisIndexName());

                // Use auto-detected dimensions from embedding provider
                builder = builder.getClass().getMethod("dimensions", int.class)
                        .invoke(builder, dimensions);

                Object config = builder.getClass().getMethod("build").invoke(builder);

                return (VectorStorage) storageClass
                        .getConstructor(configClass)
                        .newInstance(config);

            } catch (Exception e) {
                throw new IllegalStateException("Failed to create Redis storage", e);
            }
        }
    }

    /**
     * Configuration class for Elasticsearch storage backend.
     * This configuration is activated when 'semantic-cache.storage.type' is set to 'elasticsearch'.
     */
    @Configuration
    @ConditionalOnProperty(prefix = "semantic-cache.storage", name = "type", havingValue = "elasticsearch")
    @ConditionalOnClass(name = "io.github.jamalianpour.semanticcache.storage.elasticsearch.ElasticsearchVectorStorage")
    static class ElasticsearchStorageAutoConfiguration {

        /**
         * Creates and configures an Elasticsearch vector storage bean.
         * Uses the embedding provider to auto-detect vector dimensions if not explicitly configured.
         *
         * @param properties The semantic cache properties containing Elasticsearch configuration
         * @param embeddingProvider The embedding provider to get actual vector dimensions from
         * @return A configured VectorStorage instance using Elasticsearch
         * @throws IllegalStateException if the Elasticsearch storage cannot be created
         */
        @Bean
        @ConditionalOnMissingBean
        public VectorStorage elasticsearchVectorStorage(
                SemanticCacheProperties properties,
                EmbeddingProvider embeddingProvider) {

            // Auto-detect dimensions from embedding provider
            int dimensions = embeddingProvider.getDimensions();
            log.info("Configuring Elasticsearch vector storage with {} dimensions (from {})",
                    dimensions, embeddingProvider.getModelName());

            SemanticCacheProperties.StorageProperties storageProps = properties.getStorage();

            try {
                Class<?> configClass = Class.forName(
                        "io.github.jamalianpour.semanticcache.storage.elasticsearch.ElasticsearchStorageConfig");
                Class<?> storageClass = Class.forName(
                        "io.github.jamalianpour.semanticcache.storage.elasticsearch.ElasticsearchVectorStorage");

                Object builder = configClass.getMethod("builder").invoke(null);

                builder = builder.getClass().getMethod("uri", String.class)
                        .invoke(builder, storageProps.getElasticsearchUri());

                builder = builder.getClass().getMethod("indexName", String.class)
                        .invoke(builder, storageProps.getElasticsearchIndexName());

                if (storageProps.getElasticsearchUsername() != null) {
                    builder = builder.getClass().getMethod("username", String.class)
                            .invoke(builder, storageProps.getElasticsearchUsername());
                }

                if (storageProps.getElasticsearchPassword() != null) {
                    builder = builder.getClass().getMethod("password", String.class)
                            .invoke(builder, storageProps.getElasticsearchPassword());
                }

                // Use auto-detected dimensions from embedding provider
                builder = builder.getClass().getMethod("dimensions", int.class)
                        .invoke(builder, dimensions);

                Object config = builder.getClass().getMethod("build").invoke(builder);

                return (VectorStorage) storageClass
                        .getConstructor(configClass)
                        .newInstance(config);

            } catch (Exception e) {
                throw new IllegalStateException("Failed to create Elasticsearch storage", e);
            }
        }
    }
}
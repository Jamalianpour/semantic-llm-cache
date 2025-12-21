package io.github.jamalianpour.semanticcache.spring.config;

import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Autoconfiguration for storage backends.
 */
@Configuration
public class StorageAutoConfiguration {

    private static final Logger log = LoggerFactory.getLogger(StorageAutoConfiguration.class);

    @Configuration
    @ConditionalOnProperty(prefix = "semantic-cache.storage", name = "type", havingValue = "memory", matchIfMissing = true)
    @ConditionalOnClass(name = "io.github.jamalianpour.semanticcache.storage.memory.InMemoryVectorStorage")
    static class InMemoryStorageAutoConfiguration {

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

    @Configuration
    @ConditionalOnProperty(prefix = "semantic-cache.storage", name = "type", havingValue = "redis")
    @ConditionalOnClass(name = "io.github.jamalianpour.semanticcache.storage.redis.RedisVectorStorage")
    static class RedisStorageAutoConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public VectorStorage redisVectorStorage(SemanticCacheProperties properties) {
            log.info("Configuring Redis vector storage");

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

                builder = builder.getClass().getMethod("dimensions", int.class)
                        .invoke(builder, properties.getEmbedding().getDimensions());

                Object config = builder.getClass().getMethod("build").invoke(builder);

                return (VectorStorage) storageClass
                        .getConstructor(configClass)
                        .newInstance(config);

            } catch (Exception e) {
                throw new IllegalStateException("Failed to create Redis storage", e);
            }
        }
    }

    @Configuration
    @ConditionalOnProperty(prefix = "semantic-cache.storage", name = "type", havingValue = "elasticsearch")
    @ConditionalOnClass(name = "io.github.jamalianpour.semanticcache.storage.elasticsearch.ElasticsearchVectorStorage")
    static class ElasticsearchStorageAutoConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public VectorStorage elasticsearchVectorStorage(SemanticCacheProperties properties) {
            log.info("Configuring Elasticsearch vector storage");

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

                builder = builder.getClass().getMethod("dimensions", int.class)
                        .invoke(builder, properties.getEmbedding().getDimensions());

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
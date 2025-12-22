package io.github.jamalianpour.semanticcache.spring.config;

import io.github.jamalianpour.semanticcache.core.*;
import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;
import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import io.github.jamalianpour.semanticcache.spring.aspect.SemanticCacheAspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

import java.util.HashMap;
import java.util.Map;

/**
 * Auto-configuration for semantic cache.
 */
@AutoConfiguration
@ConditionalOnProperty(prefix = "semantic-cache", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(SemanticCacheProperties.class)
@Import({EmbeddingAutoConfiguration.class, StorageAutoConfiguration.class})
public class SemanticCacheAutoConfiguration {

    private static final Logger log = LoggerFactory.getLogger(SemanticCacheAutoConfiguration.class);

    /**
     * Creates and configures the SemanticCacheManager bean if not already present.
     *
     * @param embeddingProvider The embedding provider to be used for semantic similarity
     * @param vectorStorage The vector storage implementation for cache persistence
     * @param properties Configuration properties for semantic cache
     * @return A fully configured SemanticCacheManager instance
     */
    @Bean
    @ConditionalOnMissingBean
    public SemanticCacheManager semanticCacheManager(
            EmbeddingProvider embeddingProvider,
            VectorStorage vectorStorage,
            SemanticCacheProperties properties) {

        log.info("Creating SemanticCacheManager with embedding={}, storage={}",
                embeddingProvider.getModelName(),
                vectorStorage.getClass().getSimpleName());

        CacheConfig defaultConfig = buildDefaultConfig(properties);
        Map<String, CacheConfig> namespaceConfigs = buildNamespaceConfigs(properties, defaultConfig);

        return new DefaultSemanticCacheManager(
                embeddingProvider,
                vectorStorage,
                defaultConfig,
                namespaceConfigs
        );
    }

    /**
     * Creates and configures the SemanticCacheAspect bean if not already present.
     * This aspect handles the caching behavior for methods annotated with @SemanticCacheable.
     *
     * @param cacheManager The SemanticCacheManager instance to use for cache operations
     * @param properties Configuration properties for semantic cache
     * @param beanFactory The Spring BeanFactory for resolving SpEL expressions
     * @return A configured SemanticCacheAspect instance
     */
    @Bean
    @ConditionalOnMissingBean
    public SemanticCacheAspect semanticCacheAspect(
            SemanticCacheManager cacheManager,
            SemanticCacheProperties properties,
            BeanFactory beanFactory) {

        log.info("Creating SemanticCacheAspect");
        return new SemanticCacheAspect(cacheManager, properties, beanFactory);
    }

    /**
     * Builds the default cache configuration from application properties.
     *
     * @param properties The semantic cache properties containing configuration values
     * @return A CacheConfig instance with default settings
     */
    private CacheConfig buildDefaultConfig(SemanticCacheProperties properties) {
        SemanticCacheProperties.CacheDefaults defaults = properties.getDefaults();

        return CacheConfig.builder()
                .similarityThreshold(defaults.getSimilarityThreshold())
                .ttl(defaults.getTtl())
                .maxEntries(defaults.getMaxEntries())
                .evictionPolicy(parseEvictionPolicy(defaults.getEvictionPolicy()))
                .enableL1Cache(defaults.isEnableL1Cache())
                .l1MaxSize(defaults.getL1MaxSize())
                .promoteToL1(defaults.isPromoteToL1())
                .costPerApiCall(properties.getCostTracking().getCostPerApiCall())
                .build();
    }

    /**
     * Builds a map of namespace-specific cache configurations.
     * Each namespace can override the default configuration values as needed.
     *
     * @param properties The semantic cache properties containing namespace configurations
     * @param defaultConfig The default configuration to use as a base
     * @return A map of namespace names to their respective CacheConfig instances
     */
    private Map<String, CacheConfig> buildNamespaceConfigs(
            SemanticCacheProperties properties,
            CacheConfig defaultConfig) {

        Map<String, CacheConfig> configs = new HashMap<>();

        properties.getNamespaces().forEach((namespace, nsConfig) -> {
            CacheConfig config = CacheConfig.builder()
                    .similarityThreshold(nsConfig.getSimilarityThreshold() != null
                            ? nsConfig.getSimilarityThreshold()
                            : defaultConfig.similarityThreshold())
                    .ttl(nsConfig.getTtl() != null
                            ? nsConfig.getTtl()
                            : defaultConfig.ttl())
                    .maxEntries(nsConfig.getMaxEntries() != null
                            ? nsConfig.getMaxEntries()
                            : defaultConfig.maxEntries())
                    .evictionPolicy(defaultConfig.evictionPolicy())
                    .enableL1Cache(defaultConfig.enableL1Cache())
                    .l1MaxSize(defaultConfig.l1MaxSize())
                    .promoteToL1(defaultConfig.promoteToL1())
                    .costPerApiCall(defaultConfig.costPerApiCall())
                    .build();

            configs.put(namespace, config);
        });

        return configs;
    }

    /**
     * Parses the eviction policy string into an EvictionPolicy enum value.
     * Defaults to LRU if the provided policy is not recognized.
     *
     * @param policy The policy string to parse (case-insensitive)
     * @return The corresponding EvictionPolicy enum value
     */
    private EvictionPolicy parseEvictionPolicy(String policy) {
        return switch (policy.toLowerCase()) {
            case "lfu" -> EvictionPolicy.LFU;
            case "fifo" -> EvictionPolicy.FIFO;
            case "ttl_only" -> EvictionPolicy.TTL_ONLY;
            default -> EvictionPolicy.LRU;
        };
    }
}
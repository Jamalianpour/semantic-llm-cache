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

    @Bean
    @ConditionalOnMissingBean
    public SemanticCacheAspect semanticCacheAspect(
            SemanticCacheManager cacheManager,
            SemanticCacheProperties properties,
            BeanFactory beanFactory) {

        log.info("Creating SemanticCacheAspect");
        return new SemanticCacheAspect(cacheManager, properties, beanFactory);
    }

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

    private EvictionPolicy parseEvictionPolicy(String policy) {
        return switch (policy.toLowerCase()) {
            case "lfu" -> EvictionPolicy.LFU;
            case "fifo" -> EvictionPolicy.FIFO;
            case "ttl_only" -> EvictionPolicy.TTL_ONLY;
            default -> EvictionPolicy.LRU;
        };
    }
}
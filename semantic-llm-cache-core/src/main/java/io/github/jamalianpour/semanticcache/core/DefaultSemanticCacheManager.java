package io.github.jamalianpour.semanticcache.core;

import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;
import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Default implementation of SemanticCacheManager.
 */
public class DefaultSemanticCacheManager implements SemanticCacheManager {

    private static final Logger log = LoggerFactory.getLogger(DefaultSemanticCacheManager.class);
    private static final String DEFAULT_NAMESPACE = "default";

    private final EmbeddingProvider embeddingProvider;
    private final VectorStorage storage;
    private final CacheConfig defaultConfig;
    private final Map<String, CacheConfig> namespaceConfigs;
    private final Map<String, SemanticCache> caches = new ConcurrentHashMap<>();

    /**
     * Creates a new DefaultSemanticCacheManager with the specified components.
     *
     * @param embeddingProvider The provider for generating text embeddings
     * @param storage The vector storage backend
     * @param defaultConfig The default cache configuration
     */
    public DefaultSemanticCacheManager(
            EmbeddingProvider embeddingProvider,
            VectorStorage storage,
            CacheConfig defaultConfig) {
        this(embeddingProvider, storage, defaultConfig, Map.of());
    }

    /**
     * Creates a new DefaultSemanticCacheManager with namespace-specific configurations.
     *
     * @param embeddingProvider The provider for generating text embeddings
     * @param storage The vector storage backend
     * @param defaultConfig The default cache configuration
     * @param namespaceConfigs Map of namespace-specific configurations
     */
    public DefaultSemanticCacheManager(
            EmbeddingProvider embeddingProvider,
            VectorStorage storage,
            CacheConfig defaultConfig,
            Map<String, CacheConfig> namespaceConfigs) {
        this.embeddingProvider = embeddingProvider;
        this.storage = storage;
        this.defaultConfig = defaultConfig;
        this.namespaceConfigs = new ConcurrentHashMap<>(namespaceConfigs);
    }

    @Override
    public SemanticCache getCache(String namespace) {
        return caches.computeIfAbsent(namespace, ns -> {
            CacheConfig config = namespaceConfigs.getOrDefault(ns, defaultConfig);
            log.info("Creating semantic cache for namespace: {}", ns);
            return new DefaultSemanticCache(embeddingProvider, storage, config, ns);
        });
    }

    @Override
    public SemanticCache getCache(String namespace, CacheConfig config) {
        namespaceConfigs.put(namespace, config);
        // Remove existing cache to recreate with new config
        caches.remove(namespace);
        return getCache(namespace);
    }

    @Override
    public SemanticCache getDefaultCache() {
        return getCache(DEFAULT_NAMESPACE);
    }

    @Override
    public Collection<String> getCacheNames() {
        return caches.keySet();
    }

    @Override
    public void destroyCache(String namespace) {
        SemanticCache cache = caches.remove(namespace);
        if (cache != null) {
            cache.clear();
            log.info("Destroyed cache: {}", namespace);
        }
    }

    @Override
    public CacheStats getAggregatedStats() {
        long totalHits = 0, totalMisses = 0, totalL1Hits = 0, totalL2Hits = 0;
        long totalPuts = 0, totalEvictions = 0, totalSize = 0;
        double totalCostSaved = 0.0;
        Instant earliest = Instant.now();

        for (SemanticCache cache : caches.values()) {
            CacheStats stats = cache.getStats();
            totalHits += stats.hits();
            totalMisses += stats.misses();
            totalL1Hits += stats.l1Hits();
            totalL2Hits += stats.l2Hits();
            totalPuts += stats.puts();
            totalEvictions += stats.evictions();
            totalSize += stats.size();
            totalCostSaved += stats.estimatedCostSaved();
            if (stats.startTime().isBefore(earliest)) {
                earliest = stats.startTime();
            }
        }

        return new CacheStats(
                totalHits, totalMisses, totalL1Hits, totalL2Hits,
                totalPuts, totalEvictions, totalSize, earliest, totalCostSaved
        );
    }

    /**
     * Registers a namespace-specific configuration.
     *
     * @param namespace The namespace to configure
     * @param config The configuration to use for this namespace
     */
    public void registerNamespaceConfig(String namespace, CacheConfig config) {
        namespaceConfigs.put(namespace, config);
    }

    /**
     * Returns the embedding provider used by this manager.
     *
     * @return The embedding provider instance
     */
    public EmbeddingProvider getEmbeddingProvider() {
        return embeddingProvider;
    }

    /**
     * Returns the vector storage used by this manager.
     *
     * @return The vector storage instance
     */
    public VectorStorage getStorage() {
        return storage;
    }
}
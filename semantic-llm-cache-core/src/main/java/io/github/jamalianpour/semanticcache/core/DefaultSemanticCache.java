package io.github.jamalianpour.semanticcache.core;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;
import io.github.jamalianpour.semanticcache.core.similarity.SimilarityResult;
import io.github.jamalianpour.semanticcache.core.storage.StorageEntry;
import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Default implementation of SemanticCache with L1 (exact match) and L2 (semantic) caching.
 */
public class DefaultSemanticCache implements SemanticCache {

    private static final Logger log = LoggerFactory.getLogger(DefaultSemanticCache.class);

    private final EmbeddingProvider embeddingProvider;
    private final VectorStorage storage;
    private final CacheConfig config;
    private final String namespace;
    private final CacheStats.Collector stats;

    // L1 cache for exact matches (query hash -> response)
    private final Cache<String, CacheEntry> l1Cache;

    // Child namespace caches
    private final Map<String, SemanticCache> namespaceCaches = new ConcurrentHashMap<>();

    public DefaultSemanticCache(
            EmbeddingProvider embeddingProvider,
            VectorStorage storage,
            CacheConfig config,
            String namespace) {
        this.embeddingProvider = embeddingProvider;
        this.storage = storage;
        this.config = config;
        this.namespace = namespace;
        this.stats = new CacheStats.Collector(config.costPerApiCall());

        // Initialize L1 cache
        if (config.enableL1Cache()) {
            this.l1Cache = Caffeine.newBuilder()
                    .maximumSize(config.l1MaxSize())
                    .expireAfterWrite(config.ttl())
                    .build();
        } else {
            this.l1Cache = null;
        }
    }

    @Override
    public Optional<CacheHit> get(String query) {
        return get(CacheKey.of(query));
    }

    @Override
    public Optional<CacheHit> get(CacheKey key) {
        String query = key.query();
        String contextHash = key.contextHash();

        // L1: Check exact match cache
        if (l1Cache != null) {
            String l1Key = buildL1Key(query, contextHash);
            CacheEntry cached = l1Cache.getIfPresent(l1Key);
            if (cached != null && !cached.isExpired()) {
                log.debug("L1 cache hit for query: {}", truncate(query));
                stats.recordHit(true);
                return Optional.of(CacheHit.from(query, cached, 1.0));
            }
        }

        // L2: Semantic search
        try {
            float[] queryVector = embeddingProvider.embed(query);
            List<SimilarityResult> results = storage.search(
                    queryVector, 1, config.similarityThreshold(), namespace, contextHash);

            if (!results.isEmpty()) {
                SimilarityResult best = results.get(0);
                log.debug("L2 cache hit for query: {} (similarity: {})", truncate(query), best.similarity());
                stats.recordHit(false);

                CacheHit hit = new CacheHit(
                        query,
                        best.query(),
                        best.response(),
                        best.similarity(),
                        Instant.now(),
                        best.metadata()
                );

                // Promote to L1 if enabled
                if (config.promoteToL1() && l1Cache != null) {
                    CacheEntry entry = CacheEntry.builder()
                            .id(best.id())
                            .query(best.query())
                            .response(best.response())
                            .namespace(namespace)
                            .metadata(best.metadata())
                            .build();
                    l1Cache.put(buildL1Key(query, contextHash), entry);
                }

                return Optional.of(hit);
            }
        } catch (Exception e) {
            log.warn("Error during semantic search: {}", e.getMessage());
        }

        stats.recordMiss();
        return Optional.empty();
    }

    @Override
    public Map<String, Optional<CacheHit>> getAll(Collection<String> queries) {
        Map<String, Optional<CacheHit>> results = new LinkedHashMap<>();
        for (String query : queries) {
            results.put(query, get(query));
        }
        return results;
    }

    @Override
    public void put(String query, String response) {
        put(CacheKey.of(query), response, Map.of());
    }

    @Override
    public void put(CacheKey key, String response) {
        put(key, response, Map.of());
    }

    @Override
    public void put(String query, String response, Map<String, String> metadata) {
        put(CacheKey.of(query), response, metadata);
    }

    private void put(CacheKey key, String response, Map<String, String> metadata) {
        String query = key.query();
        String contextHash = key.contextHash();
        String id = generateId(query, contextHash);

        try {
            // Generate embedding
            float[] vector = embeddingProvider.embed(query);

            // Calculate expiration
            Instant expiresAt = config.ttl() != null
                    ? Instant.now().plus(config.ttl())
                    : null;

            // Store in L2 (vector storage)
            StorageEntry entry = StorageEntry.builder()
                    .id(id)
                    .query(query)
                    .response(response)
                    .vector(vector)
                    .namespace(namespace)
                    .contextHash(contextHash)
                    .metadata(metadata)
                    .createdAt(Instant.now())
                    .expiresAt(expiresAt)
                    .build();

            storage.store(entry);

            // Store in L1 for exact matches
            if (l1Cache != null) {
                CacheEntry cacheEntry = CacheEntry.builder()
                        .id(id)
                        .query(query)
                        .response(response)
                        .embedding(vector)
                        .namespace(namespace)
                        .context(key.context())
                        .metadata(metadata)
                        .createdAt(Instant.now())
                        .expiresAt(expiresAt)
                        .build();
                l1Cache.put(buildL1Key(query, contextHash), cacheEntry);
            }

            stats.recordPut();
            log.debug("Cached response for query: {}", truncate(query));

        } catch (Exception e) {
            log.error("Failed to cache response: {}", e.getMessage());
        }
    }

    @Override
    public void putAll(Map<String, String> entries) {
        entries.forEach(this::put);
    }

    @Override
    public void evict(String query) {
        String id = generateId(query, "");
        storage.delete(id);
        if (l1Cache != null) {
            l1Cache.invalidate(buildL1Key(query, ""));
        }
        stats.recordEviction();
    }

    @Override
    public void evictSimilar(String query, double threshold) {
        try {
            float[] queryVector = embeddingProvider.embed(query);
            List<SimilarityResult> similar = storage.search(queryVector, 100, threshold, namespace, null);

            List<String> idsToDelete = similar.stream()
                    .map(SimilarityResult::id)
                    .toList();

            storage.deleteAll(idsToDelete);

            if (l1Cache != null) {
                l1Cache.invalidateAll();
            }

            log.info("Evicted {} similar entries for query: {}", idsToDelete.size(), truncate(query));
        } catch (Exception e) {
            log.error("Failed to evict similar entries: {}", e.getMessage());
        }
    }

    @Override
    public void clear() {
        storage.deleteNamespace(namespace);
        if (l1Cache != null) {
            l1Cache.invalidateAll();
        }
        log.info("Cleared cache namespace: {}", namespace);
    }

    @Override
    public void evictExpired() {
        // This depends on storage implementation
        // Most storages handle TTL automatically
        log.debug("Evict expired called for namespace: {}", namespace);
    }

    @Override
    public long size() {
        return storage.count(namespace);
    }

    @Override
    public CacheStats getStats() {
        return stats.snapshot(size());
    }

    @Override
    public void warmup(Collection<CacheEntry> entries) {
        log.info("Warming up cache with {} entries", entries.size());
        for (CacheEntry entry : entries) {
            float[] vector = entry.embedding();
            if (vector == null) {
                vector = embeddingProvider.embed(entry.query());
            }

            StorageEntry storageEntry = StorageEntry.builder()
                    .id(entry.id())
                    .query(entry.query())
                    .response(entry.response())
                    .vector(vector)
                    .namespace(namespace)
                    .metadata(entry.metadata())
                    .createdAt(entry.createdAt())
                    .expiresAt(entry.expiresAt())
                    .build();

            storage.store(storageEntry);
        }
    }

    @Override
    public SemanticCache namespace(String childNamespace) {
        String fullNamespace = namespace.equals("default")
                ? childNamespace
                : namespace + ":" + childNamespace;

        return namespaceCaches.computeIfAbsent(fullNamespace,
                ns -> new DefaultSemanticCache(embeddingProvider, storage, config, ns));
    }

    @Override
    public String getNamespace() {
        return namespace;
    }

    private String buildL1Key(String query, String contextHash) {
        return query.hashCode() + ":" + contextHash;
    }

    private String generateId(String query, String contextHash) {
        return namespace + ":" + query.hashCode() + ":" + contextHash.hashCode();
    }

    private String truncate(String text) {
        return text.length() > 50 ? text.substring(0, 50) + "..." : text;
    }
}
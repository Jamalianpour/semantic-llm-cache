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
 * This class provides a two-level caching mechanism where L1 is a fast in-memory cache
 * for exact matches and L2 is a vector-based semantic cache for similar queries.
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

    /**
     * Creates a new DefaultSemanticCache instance with the specified components.
     *
     * @param embeddingProvider The provider used to generate vector embeddings for queries
     * @param storage The vector storage backend for L2 cache
     * @param config Configuration parameters for the cache
     * @param namespace The namespace to use for this cache instance
     */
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

    /**
     * {@inheritDoc}
     * <p>
     * This implementation first checks the L1 (exact match) cache before falling back
     * to L2 (semantic) cache if no exact match is found.
     */
    @Override
    public Optional<CacheHit> get(String query) {
        return get(CacheKey.of(query));
    }

    /**
     * {@inheritDoc}
     * <p>
     * Performs a semantic search using the provided CacheKey which may include
     * additional context for the query.
     */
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

    /**
     * {@inheritDoc}
     * <p>
     * Performs batch lookup of multiple queries, returning results in the same order
     * as the input collection.
     */
    @Override
    public Map<String, Optional<CacheHit>> getAll(Collection<String> queries) {
        Map<String, Optional<CacheHit>> results = new LinkedHashMap<>();
        for (String query : queries) {
            results.put(query, get(query));
        }
        return results;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Stores the query-response pair in both L1 and L2 caches with default metadata.
     */
    @Override
    public void put(String query, String response) {
        put(CacheKey.of(query), response, Map.of());
    }

    /**
     * {@inheritDoc}
     * <p>
     * Stores the keyed query-response pair in both L1 and L2 caches with default metadata.
     */
    @Override
    public void put(CacheKey key, String response) {
        put(key, response, Map.of());
    }

    /**
     * {@inheritDoc}
     * <p>
     * Stores the query-response pair with additional metadata in both L1 and L2 caches.
     */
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

    /**
     * {@inheritDoc}
     * <p>
     * Stores multiple query-response pairs in batch with default metadata.
     */
    @Override
    public void putAll(Map<String, String> entries) {
        entries.forEach(this::put);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Removes the exact match for the given query from both L1 and L2 caches.
     */
    @Override
    public void evict(String query) {
        String id = generateId(query, "");
        storage.delete(id);
        if (l1Cache != null) {
            l1Cache.invalidate(buildL1Key(query, ""));
        }
        stats.recordEviction();
    }

    /**
     * {@inheritDoc}
     * <p>
     * Removes all entries that are semantically similar to the given query above
     * the specified similarity threshold.
     */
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

    /**
     * {@inheritDoc}
     * <p>
     * Clears all entries in the current namespace from both L1 and L2 caches.
     */
    @Override
    public void clear() {
        storage.deleteNamespace(namespace);
        if (l1Cache != null) {
            l1Cache.invalidateAll();
        }
        log.info("Cleared cache namespace: {}", namespace);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Triggers eviction of expired entries if the underlying storage supports it.
     */
    @Override
    public void evictExpired() {
        // This depends on storage implementation
        // Most storages handle TTL automatically
        log.debug("Evict expired called for namespace: {}", namespace);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Returns the total number of entries in the current namespace.
     */
    @Override
    public long size() {
        return storage.count(namespace);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Returns current cache statistics including hit/miss rates and cost savings.
     */
    @Override
    public CacheStats getStats() {
        return stats.snapshot(size());
    }

    /**
     * {@inheritDoc}
     * <p>
     * Pre-populates the cache with the provided entries, generating embeddings
     * for any entries that don't already have them.
     */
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

    /**
     * {@inheritDoc}
     * <p>
     * Returns a namespaced view of this cache, creating it if it doesn't exist.
     * The child namespace will be a sub-namespace of the current one.
     */
    @Override
    public SemanticCache namespace(String childNamespace) {
        String fullNamespace = namespace.equals("default")
                ? childNamespace
                : namespace + ":" + childNamespace;

        return namespaceCaches.computeIfAbsent(fullNamespace,
                ns -> new DefaultSemanticCache(embeddingProvider, storage, config, ns));
    }

    /**
     * {@inheritDoc}
     * <p>
     * Returns the current namespace of this cache instance.
     */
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
package io.github.jamalianpour.semanticcache.embedding.onnx;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Wrapper that adds local caching to ONNX embedding provider.
 * Useful to avoid recomputing embeddings for repeated texts.
 */
public class CachedOnnxEmbeddingProvider implements EmbeddingProvider, AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(CachedOnnxEmbeddingProvider.class);

    private final OnnxEmbeddingProvider delegate;
    private final Cache<String, float[]> cache;
    private final AtomicLong hits = new AtomicLong(0);
    private final AtomicLong misses = new AtomicLong(0);

    public CachedOnnxEmbeddingProvider(OnnxEmbeddingProvider delegate, int maxSize, Duration ttl) {
        this.delegate = delegate;
        this.cache = Caffeine.newBuilder()
                .maximumSize(maxSize)
                .expireAfterAccess(ttl)
                .build();

        log.info("Created cached ONNX provider with maxSize={}, ttl={}", maxSize, ttl);
    }

    public CachedOnnxEmbeddingProvider(OnnxEmbeddingProvider delegate) {
        this(delegate, 10_000, Duration.ofHours(1));
    }

    @Override
    public float[] embed(String text) {
        return cache.get(text, key -> {
            misses.incrementAndGet();
            return delegate.embed(key);
        });
    }

    @Override
    public List<float[]> embedBatch(List<String> texts) {
        List<float[]> results = new ArrayList<>(texts.size());
        List<String> uncached = new ArrayList<>();
        List<Integer> uncachedIndices = new ArrayList<>();

        // Check cache for each text
        for (int i = 0; i < texts.size(); i++) {
            String text = texts.get(i);
            float[] cached = cache.getIfPresent(text);
            if (cached != null) {
                results.add(cached);
                hits.incrementAndGet();
            } else {
                results.add(null);
                uncached.add(text);
                uncachedIndices.add(i);
            }
        }

        // Compute embeddings for uncached texts
        if (!uncached.isEmpty()) {
            List<float[]> computed = delegate.embedBatch(uncached);
            for (int i = 0; i < uncached.size(); i++) {
                String text = uncached.get(i);
                float[] embedding = computed.get(i);
                int originalIndex = uncachedIndices.get(i);
                results.set(originalIndex, embedding);
                cache.put(text, embedding);
                misses.incrementAndGet();
            }
        }

        return results;
    }

    @Override
    public int getDimensions() {
        return delegate.getDimensions();
    }

    @Override
    public String getModelName() {
        return delegate.getModelName();
    }

    /**
     * Get cache statistics.
     */
    public CacheStats getStats() {
        return new CacheStats(hits.get(), misses.get(), cache.estimatedSize());
    }

    /**
     * Clear the embedding cache.
     */
    public void clearCache() {
        cache.invalidateAll();
        log.info("Cleared embedding cache");
    }

    @Override
    public void close() {
        delegate.close();
    }

    public record CacheStats(long hits, long misses, long size) {
        public double hitRate() {
            long total = hits + misses;
            return total == 0 ? 0.0 : (double) hits / total;
        }
    }
}

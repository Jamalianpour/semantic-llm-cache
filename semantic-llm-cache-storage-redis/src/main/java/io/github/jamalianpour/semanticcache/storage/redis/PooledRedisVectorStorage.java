package io.github.jamalianpour.semanticcache.storage.redis;

import io.github.jamalianpour.semanticcache.core.similarity.SimilarityResult;
import io.github.jamalianpour.semanticcache.core.storage.IndexConfig;
import io.github.jamalianpour.semanticcache.core.storage.StorageEntry;
import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Redis vector storage with connection pooling.
 * Better for high-concurrency production environments.
 *
 */
public class PooledRedisVectorStorage implements VectorStorage, AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(PooledRedisVectorStorage.class);

    private final RedisVectorStorage delegate;
    private final RedisConnectionPool pool;

    /**
     * Creates a new PooledRedisVectorStorage with the specified configuration.
     *
     * @param config The Redis storage configuration
     */
    public PooledRedisVectorStorage(RedisStorageConfig config) {
        this.delegate = new RedisVectorStorage(config);
        this.pool = new RedisConnectionPool(config);
        log.info("Initialized pooled Redis vector storage");
    }

    @Override
    public void store(StorageEntry entry) {
        delegate.store(entry);
    }

    @Override
    public void storeBatch(List<StorageEntry> entries) {
        delegate.storeBatch(entries);
    }

    @Override
    public List<SimilarityResult> search(float[] queryVector, int topK, double minSimilarity) {
        return delegate.search(queryVector, topK, minSimilarity);
    }

    @Override
    public List<SimilarityResult> search(float[] queryVector, int topK, double minSimilarity, String namespace) {
        return delegate.search(queryVector, topK, minSimilarity, namespace);
    }

    @Override
    public List<SimilarityResult> search(float[] queryVector, int topK, double minSimilarity, String namespace, String contextHash) {
        return delegate.search(queryVector, topK, minSimilarity, namespace, contextHash);
    }

    @Override
    public Optional<StorageEntry> get(String id) {
        return delegate.get(id);
    }

    @Override
    public void delete(String id) {
        delegate.delete(id);
    }

    @Override
    public void deleteAll(Collection<String> ids) {
        delegate.deleteAll(ids);
    }

    @Override
    public void deleteNamespace(String namespace) {
        delegate.deleteNamespace(namespace);
    }

    @Override
    public void clear() {
        delegate.clear();
    }

    @Override
    public long count() {
        return delegate.count();
    }

    @Override
    public long count(String namespace) {
        return delegate.count(namespace);
    }

    @Override
    public void createIndex(IndexConfig config) {
        delegate.createIndex(config);
    }

    @Override
    public boolean isAvailable() {
        return delegate.isAvailable();
    }

    /**
     * Returns connection pool statistics.
     *
     * @return The current pool statistics
     */
    public RedisConnectionPool.PoolStats getPoolStats() {
        return pool.getStats();
    }

    @Override
    public void close() {
        delegate.close();
        pool.close();
    }
}
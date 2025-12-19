package io.github.jamalianpour.semanticcache.storage.redis;

import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.codec.StringCodec;
import io.lettuce.core.support.ConnectionPoolSupport;
import org.apache.commons.pool2.impl.GenericObjectPool;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Connection pool for Redis operations.
 * Note: Requires commons-pool2 dependency.
 */
public class RedisConnectionPool implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(RedisConnectionPool.class);

    private final RedisClient client;
    private final GenericObjectPool<StatefulRedisConnection<String, String>> pool;

    public RedisConnectionPool(RedisStorageConfig config) {
        this.client = RedisClient.create(RedisURI.create(config.uri()));

        GenericObjectPoolConfig<StatefulRedisConnection<String, String>> poolConfig =
                new GenericObjectPoolConfig<>();
        poolConfig.setMaxTotal(config.maxConnections());
        poolConfig.setMaxIdle(config.maxConnections());
        poolConfig.setMinIdle(2);
        poolConfig.setTestOnBorrow(true);
        poolConfig.setTestOnReturn(true);
        poolConfig.setMaxWait(config.connectionTimeout());

        this.pool = ConnectionPoolSupport.createGenericObjectPool(
                () -> client.connect(StringCodec.UTF8),
                poolConfig
        );

        log.info("Created Redis connection pool with {} max connections", config.maxConnections());
    }

    /**
     * Borrow a connection from the pool.
     */
    public StatefulRedisConnection<String, String> borrowConnection() throws Exception {
        return pool.borrowObject();
    }

    /**
     * Return a connection to the pool.
     */
    public void returnConnection(StatefulRedisConnection<String, String> connection) {
        pool.returnObject(connection);
    }

    /**
     * Execute an operation with a pooled connection.
     */
    public <T> T execute(ConnectionCallback<T> callback) throws Exception {
        StatefulRedisConnection<String, String> connection = borrowConnection();
        try {
            return callback.execute(connection);
        } finally {
            returnConnection(connection);
        }
    }

    /**
     * Get pool statistics.
     */
    public PoolStats getStats() {
        return new PoolStats(
                pool.getNumActive(),
                pool.getNumIdle(),
                pool.getMaxTotal(),
                pool.getBorrowedCount(),
                pool.getReturnedCount()
        );
    }

    @Override
    public void close() {
        pool.close();
        client.shutdown();
        log.info("Redis connection pool closed");
    }

    @FunctionalInterface
    public interface ConnectionCallback<T> {
        T execute(StatefulRedisConnection<String, String> connection) throws Exception;
    }

    public record PoolStats(
            int activeConnections,
            int idleConnections,
            int maxConnections,
            long borrowedCount,
            long returnedCount
    ) {}
}

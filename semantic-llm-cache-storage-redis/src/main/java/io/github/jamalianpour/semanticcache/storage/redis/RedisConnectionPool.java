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
 * A connection pool implementation for managing Redis connections efficiently.
 * This class provides thread-safe connection pooling for Redis operations using Lettuce client
 * and Apache Commons Pool2 for connection pooling.
 *
 * <p>Example usage:
 * <pre>{@code
 * RedisStorageConfig config = new RedisStorageConfig("redis://localhost:6379", 10, Duration.ofSeconds(5));
 * try (RedisConnectionPool pool = new RedisConnectionPool(config)) {
 *     String value = pool.execute(conn -> conn.sync().get("key"));
 * }
 * }</pre>
 *
 * @see RedisStorageConfig
 * @see io.lettuce.core.RedisClient
 * @see org.apache.commons.pool2.impl.GenericObjectPool
 */
public class RedisConnectionPool implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(RedisConnectionPool.class);

    private final RedisClient client;
    private final GenericObjectPool<StatefulRedisConnection<String, String>> pool;

    /**
     * Creates a new Redis connection pool with the specified configuration.
     *
     * @param config the Redis storage configuration containing connection URI, max connections,
     *               and connection timeout
     * @throws IllegalArgumentException if the configuration is invalid
     * @throws IllegalStateException if the connection pool cannot be initialized
     */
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
     * Borrows a connection from the pool. The caller is responsible for returning the connection
     * to the pool using {@link #returnConnection(StatefulRedisConnection)} when done.
     *
     * @return a Redis connection from the pool
     * @throws Exception if no connection is available or an error occurs while borrowing
     * @see #returnConnection(StatefulRedisConnection)
     */
    public StatefulRedisConnection<String, String> borrowConnection() throws Exception {
        return pool.borrowObject();
    }

    /**
     * Returns a borrowed connection back to the pool. This method should be called in a finally
     * block after the connection is no longer needed.
     *
     * @param connection the connection to return to the pool
     * @throws IllegalArgumentException if the connection is null or not from this pool
     * @throws IllegalStateException if the connection has been invalidated or the pool is closed
     */
    public void returnConnection(StatefulRedisConnection<String, String> connection) {
        pool.returnObject(connection);
    }

    /**
     * Executes a callback function with a borrowed connection, automatically handling
     * the connection lifecycle (borrow and return).
     *
     * @param <T> the type of the result
     * @param callback the callback to execute with the borrowed connection
     * @return the result of the callback execution
     * @throws Exception if an error occurs during execution or connection handling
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
     * Retrieves statistics about the connection pool.
     *
     * @return a {@link PoolStats} object containing pool statistics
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

    /**
     * A callback interface for executing operations with a Redis connection.
     *
     * @param <T> the type of the result
     */
    @FunctionalInterface
    public interface ConnectionCallback<T> {
        T execute(StatefulRedisConnection<String, String> connection) throws Exception;
    }

    /**
     * A record containing statistics about the connection pool.
     *
     * @param activeConnections the number of connections currently in use
     * @param idleConnections the number of idle connections in the pool
     * @param maxConnections the maximum number of connections allowed in the pool
     * @param borrowedCount the total number of connections borrowed from the pool
     * @param returnedCount the total number of connections returned to the pool
     */
    public record PoolStats(
            int activeConnections,
            int idleConnections,
            int maxConnections,
            long borrowedCount,
            long returnedCount
    ) {}
}

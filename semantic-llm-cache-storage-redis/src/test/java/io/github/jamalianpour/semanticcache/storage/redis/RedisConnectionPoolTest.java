package io.github.jamalianpour.semanticcache.storage.redis;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Redis Connection Pool Tests")
class RedisConnectionPoolTest {

    @Test
    @DisplayName("PoolStats should have all fields")
    void poolStatsShouldHaveAllFields() {
        RedisConnectionPool.PoolStats stats = new RedisConnectionPool.PoolStats(
            2, 6, 8, 100, 98
        );

        assertEquals(2, stats.activeConnections());
        assertEquals(6, stats.idleConnections());
        assertEquals(8, stats.maxConnections());
        assertEquals(100, stats.borrowedCount());
        assertEquals(98, stats.returnedCount());
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "REDIS_URL", matches = ".+")
    @DisplayName("Should create pool and return stats when Redis available")
    void shouldCreatePoolAndReturnStats() {
        RedisStorageConfig config = RedisStorageConfig.builder()
            .uri(System.getenv("REDIS_URL"))
            .maxConnections(4)
            .build();

        try (RedisConnectionPool pool = new RedisConnectionPool(config)) {
            RedisConnectionPool.PoolStats stats = pool.getStats();

            assertNotNull(stats);
            assertEquals(4, stats.maxConnections());
        }
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "REDIS_URL", matches = ".+")
    @DisplayName("Should execute callback with pooled connection")
    void shouldExecuteCallbackWithPooledConnection() throws Exception {
        RedisStorageConfig config = RedisStorageConfig.builder()
            .uri(System.getenv("REDIS_URL"))
            .build();

        try (RedisConnectionPool pool = new RedisConnectionPool(config)) {
            String result = pool.execute(connection -> {
                connection.sync().set("test-key", "test-value");
                return connection.sync().get("test-key");
            });

            assertEquals("test-value", result);
        }
    }
}

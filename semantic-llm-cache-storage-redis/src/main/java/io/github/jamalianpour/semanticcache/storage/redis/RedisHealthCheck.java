package io.github.jamalianpour.semanticcache.storage.redis;

import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Health check utility for Redis storage.
 */
public class RedisHealthCheck {

    private static final Logger log = LoggerFactory.getLogger(RedisHealthCheck.class);

    private final RedisVectorStorage storage;

    public RedisHealthCheck(VectorStorage storage) {
        if (!(storage instanceof RedisVectorStorage)) {
            throw new IllegalArgumentException("Expected RedisVectorStorage");
        }
        this.storage = (RedisVectorStorage) storage;
    }

    /**
     * Check if Redis is available and responsive.
     */
    public boolean isHealthy() {
        return storage.isAvailable();
    }

    /**
     * Get health status with details.
     */
    public HealthStatus getStatus() {
        try {
            boolean available = storage.isAvailable();
            long count = available ? storage.count() : 0;

            return new HealthStatus(
                    available,
                    available ? "UP" : "DOWN",
                    count,
                    null
            );
        } catch (Exception e) {
            log.warn("Health check failed: {}", e.getMessage());
            return new HealthStatus(false, "DOWN", 0, e.getMessage());
        }
    }

    public record HealthStatus(
            boolean healthy,
            String status,
            long documentCount,
            String error
    ) {
    }
}
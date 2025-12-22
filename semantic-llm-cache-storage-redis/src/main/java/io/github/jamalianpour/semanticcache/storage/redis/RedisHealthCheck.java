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

    /**
     * Creates a new RedisHealthCheck instance for the specified storage.
     *
     * @param storage The VectorStorage instance to check health for. Must be an instance of RedisVectorStorage.
     * @throws IllegalArgumentException if the provided storage is not an instance of RedisVectorStorage
     */
    public RedisHealthCheck(VectorStorage storage) {
        if (!(storage instanceof RedisVectorStorage)) {
            throw new IllegalArgumentException("Expected RedisVectorStorage");
        }
        this.storage = (RedisVectorStorage) storage;
    }

    /**
     * Checks if the Redis storage is currently available and responsive.
     *
     * @return true if Redis is available and responsive, false otherwise
     */
    public boolean isHealthy() {
        return storage.isAvailable();
    }

    /**
     * Retrieves detailed health status information about the Redis storage.
     * This includes availability status, document count, and any error messages if the check fails.
     *
     * @return HealthStatus object containing detailed health information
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

    /**
     * Represents the health status of the Redis storage.
     *
     * @param healthy whether the Redis storage is healthy (available and responsive)
     * @param status string representation of the status (e.g., "UP" or "DOWN")
     * @param documentCount number of documents currently stored in the Redis vector storage
     * @param error error message if the health check failed, null otherwise
     */
    public record HealthStatus(
            boolean healthy,
            String status,
            long documentCount,
            String error
    ) {
    }
}
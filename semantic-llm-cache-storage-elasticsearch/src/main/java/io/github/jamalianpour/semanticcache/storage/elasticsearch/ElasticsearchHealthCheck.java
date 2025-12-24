package io.github.jamalianpour.semanticcache.storage.elasticsearch;

import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A health check utility for monitoring the status and availability of an Elasticsearch storage instance.
 * This class provides methods to verify the connection status and retrieve detailed health metrics
 * of the underlying Elasticsearch cluster.
 *
 * <p>Example usage:
 * <pre>{@code
 * VectorStorage storage = // ... initialize ElasticsearchVectorStorage
 * ElasticsearchHealthCheck healthCheck = new ElasticsearchHealthCheck(storage);
 * 
 * // Check basic health
 * boolean isHealthy = healthCheck.isHealthy();
 * 
 * // Get detailed status
 * HealthStatus status = healthCheck.getStatus();
 * }</pre>
 * </p>
 */
public class ElasticsearchHealthCheck {

    private static final Logger log = LoggerFactory.getLogger(ElasticsearchHealthCheck.class);

    private final ElasticsearchVectorStorage storage;

    /**
     * Creates a new instance of ElasticsearchHealthCheck for the specified storage.
     *
     * @param storage the VectorStorage instance to check (must be an instance of ElasticsearchVectorStorage)
     * @throws IllegalArgumentException if the provided storage is not an instance of ElasticsearchVectorStorage
     */
    public ElasticsearchHealthCheck(VectorStorage storage) {
        if (!(storage instanceof ElasticsearchVectorStorage)) {
            throw new IllegalArgumentException("Expected ElasticsearchVectorStorage");
        }
        this.storage = (ElasticsearchVectorStorage) storage;
    }

    /**
     * Performs a basic health check to verify if the Elasticsearch storage is available.
     * This is a lightweight check that only verifies if the storage is reachable.
     *
     * @return true if the storage is available, false otherwise
     */
    public boolean isHealthy() {
        return storage.isAvailable();
    }

    /**
     * Retrieves detailed health status information about the Elasticsearch storage.
     * This includes availability status, document count, and any error messages if available.
     *
     * @return a {@link HealthStatus} object containing detailed health information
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
     * A record representing the health status of the Elasticsearch storage.
     *
     * @param healthy indicates if the storage is healthy (available and responsive)
     * @param status a string representation of the status (typically "UP" or "DOWN")
     * @param documentCount the number of documents in the storage (0 if not available)
     * @param error an error message if the health check failed, or null if successful
     */
    public record HealthStatus(
            boolean healthy,
            String status,
            long documentCount,
            String error
    ) {}
}

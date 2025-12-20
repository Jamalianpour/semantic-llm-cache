package io.github.jamalianpour.semanticcache.storage.elasticsearch;

import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Health check utility for Elasticsearch storage.
 */
public class ElasticsearchHealthCheck {

    private static final Logger log = LoggerFactory.getLogger(ElasticsearchHealthCheck.class);

    private final ElasticsearchVectorStorage storage;

    public ElasticsearchHealthCheck(VectorStorage storage) {
        if (!(storage instanceof ElasticsearchVectorStorage)) {
            throw new IllegalArgumentException("Expected ElasticsearchVectorStorage");
        }
        this.storage = (ElasticsearchVectorStorage) storage;
    }

    /**
     * Check if Elasticsearch is available.
     */
    public boolean isHealthy() {
        return storage.isAvailable();
    }

    /**
     * Get detailed health status.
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
    ) {}
}

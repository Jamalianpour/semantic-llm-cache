package io.github.jamalianpour.semanticcache.storage.redis;

import java.time.Duration;
import java.util.Objects;

/**
 * Configuration for Redis vector storage.
 */
public record RedisStorageConfig(
        String uri,
        String indexName,
        String keyPrefix,
        int dimensions,
        IndexAlgorithm indexAlgorithm,
        DistanceMetric distanceMetric,
        int hnswM,
        int hnswEfConstruction,
        int hnswEfRuntime,
        Duration connectionTimeout,
        int maxConnections
) {
    public RedisStorageConfig {
        Objects.requireNonNull(uri, "uri must not be null");
        Objects.requireNonNull(indexName, "indexName must not be null");
        if (dimensions <= 0) {
            throw new IllegalArgumentException("dimensions must be positive");
        }
    }

    public enum IndexAlgorithm {
        FLAT,   // Brute-force (exact)
        HNSW    // Hierarchical Navigable Small World (approximate)
    }

    public enum DistanceMetric {
        COSINE,
        L2,         // Euclidean
        IP          // Inner Product
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String uri = "redis://localhost:6379";
        private String indexName = "semantic-cache";
        private String keyPrefix = "sc:";
        private int dimensions = 1536;
        private IndexAlgorithm indexAlgorithm = IndexAlgorithm.HNSW;
        private DistanceMetric distanceMetric = DistanceMetric.COSINE;
        private int hnswM = 16;
        private int hnswEfConstruction = 200;
        private int hnswEfRuntime = 10;
        private Duration connectionTimeout = Duration.ofSeconds(10);
        private int maxConnections = 8;

        public Builder uri(String uri) {
            this.uri = uri;
            return this;
        }

        public Builder indexName(String indexName) {
            this.indexName = indexName;
            return this;
        }

        public Builder keyPrefix(String keyPrefix) {
            this.keyPrefix = keyPrefix;
            return this;
        }

        public Builder dimensions(int dimensions) {
            this.dimensions = dimensions;
            return this;
        }

        public Builder indexAlgorithm(IndexAlgorithm algorithm) {
            this.indexAlgorithm = algorithm;
            return this;
        }

        public Builder distanceMetric(DistanceMetric metric) {
            this.distanceMetric = metric;
            return this;
        }

        public Builder hnswM(int m) {
            this.hnswM = m;
            return this;
        }

        public Builder hnswEfConstruction(int ef) {
            this.hnswEfConstruction = ef;
            return this;
        }

        public Builder hnswEfRuntime(int ef) {
            this.hnswEfRuntime = ef;
            return this;
        }

        public Builder connectionTimeout(Duration timeout) {
            this.connectionTimeout = timeout;
            return this;
        }

        public Builder maxConnections(int max) {
            this.maxConnections = max;
            return this;
        }

        public RedisStorageConfig build() {
            return new RedisStorageConfig(
                    uri, indexName, keyPrefix, dimensions, indexAlgorithm, distanceMetric,
                    hnswM, hnswEfConstruction, hnswEfRuntime, connectionTimeout, maxConnections
            );
        }
    }
}
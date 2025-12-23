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

    /**
     * Creates a new builder for constructing RedisStorageConfig.
     *
     * @return A new Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder class for constructing RedisStorageConfig instances.
     */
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

        /** Sets the Redis URI. @param uri The Redis connection URI @return This builder */
        public Builder uri(String uri) {
            this.uri = uri;
            return this;
        }

        /** Sets the index name. @param indexName The RediSearch index name @return This builder */
        public Builder indexName(String indexName) {
            this.indexName = indexName;
            return this;
        }

        /** Sets the key prefix. @param keyPrefix The prefix for Redis keys @return This builder */
        public Builder keyPrefix(String keyPrefix) {
            this.keyPrefix = keyPrefix;
            return this;
        }

        /** Sets the vector dimensions. @param dimensions The number of dimensions @return This builder */
        public Builder dimensions(int dimensions) {
            this.dimensions = dimensions;
            return this;
        }

        /** Sets the index algorithm. @param algorithm The index algorithm @return This builder */
        public Builder indexAlgorithm(IndexAlgorithm algorithm) {
            this.indexAlgorithm = algorithm;
            return this;
        }

        /** Sets the distance metric. @param metric The distance metric @return This builder */
        public Builder distanceMetric(DistanceMetric metric) {
            this.distanceMetric = metric;
            return this;
        }

        /** Sets the HNSW M parameter. @param m The M parameter for HNSW index @return This builder */
        public Builder hnswM(int m) {
            this.hnswM = m;
            return this;
        }

        /** Sets the HNSW efConstruction parameter. @param ef The efConstruction value @return This builder */
        public Builder hnswEfConstruction(int ef) {
            this.hnswEfConstruction = ef;
            return this;
        }

        /** Sets the HNSW efRuntime parameter. @param ef The efRuntime value @return This builder */
        public Builder hnswEfRuntime(int ef) {
            this.hnswEfRuntime = ef;
            return this;
        }

        /** Sets the connection timeout. @param timeout The timeout duration @return This builder */
        public Builder connectionTimeout(Duration timeout) {
            this.connectionTimeout = timeout;
            return this;
        }

        /** Sets the max connections. @param max The maximum number of connections @return This builder */
        public Builder maxConnections(int max) {
            this.maxConnections = max;
            return this;
        }

        /**
         * Builds a new RedisStorageConfig with the configured values.
         *
         * @return A new RedisStorageConfig instance
         */
        public RedisStorageConfig build() {
            return new RedisStorageConfig(
                    uri, indexName, keyPrefix, dimensions, indexAlgorithm, distanceMetric,
                    hnswM, hnswEfConstruction, hnswEfRuntime, connectionTimeout, maxConnections
            );
        }
    }
}
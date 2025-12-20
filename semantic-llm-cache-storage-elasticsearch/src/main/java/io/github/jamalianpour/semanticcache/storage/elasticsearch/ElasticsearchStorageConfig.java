package io.github.jamalianpour.semanticcache.storage.elasticsearch;

import java.time.Duration;
import java.util.Objects;

/**
 * Configuration for Elasticsearch vector storage.
 */
public record ElasticsearchStorageConfig(
        String uri,
        String indexName,
        String username,
        String password,
        String apiKey,
        int dimensions,
        SimilarityMetric similarityMetric,
        int numCandidates,
        int hnswM,
        int hnswEfConstruction,
        int numberOfShards,
        int numberOfReplicas,
        Duration connectTimeout,
        Duration socketTimeout
) {
    public ElasticsearchStorageConfig {
        Objects.requireNonNull(uri, "uri must not be null");
        Objects.requireNonNull(indexName, "indexName must not be null");
        if (dimensions <= 0) {
            throw new IllegalArgumentException("dimensions must be positive");
        }
    }

    public enum SimilarityMetric {
        COSINE("cosine"),
        DOT_PRODUCT("dot_product"),
        L2_NORM("l2_norm");

        private final String value;

        SimilarityMetric(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    public boolean hasCredentials() {
        return (username != null && password != null) || apiKey != null;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String uri = "http://localhost:9200";
        private String indexName = "semantic-cache";
        private String username;
        private String password;
        private String apiKey;
        private int dimensions = 1536;
        private SimilarityMetric similarityMetric = SimilarityMetric.COSINE;
        private int numCandidates = 100;
        private int hnswM = 16;
        private int hnswEfConstruction = 100;
        private int numberOfShards = 1;
        private int numberOfReplicas = 0;
        private Duration connectTimeout = Duration.ofSeconds(5);
        private Duration socketTimeout = Duration.ofSeconds(30);

        public Builder uri(String uri) {
            this.uri = uri;
            return this;
        }

        public Builder indexName(String indexName) {
            this.indexName = indexName;
            return this;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public Builder password(String password) {
            this.password = password;
            return this;
        }

        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        public Builder dimensions(int dimensions) {
            this.dimensions = dimensions;
            return this;
        }

        public Builder similarityMetric(SimilarityMetric metric) {
            this.similarityMetric = metric;
            return this;
        }

        public Builder numCandidates(int numCandidates) {
            this.numCandidates = numCandidates;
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

        public Builder numberOfShards(int shards) {
            this.numberOfShards = shards;
            return this;
        }

        public Builder numberOfReplicas(int replicas) {
            this.numberOfReplicas = replicas;
            return this;
        }

        public Builder connectTimeout(Duration timeout) {
            this.connectTimeout = timeout;
            return this;
        }

        public Builder socketTimeout(Duration timeout) {
            this.socketTimeout = timeout;
            return this;
        }

        public ElasticsearchStorageConfig build() {
            return new ElasticsearchStorageConfig(
                    uri, indexName, username, password, apiKey, dimensions,
                    similarityMetric, numCandidates, hnswM, hnswEfConstruction,
                    numberOfShards, numberOfReplicas, connectTimeout, socketTimeout
            );
        }
    }
}
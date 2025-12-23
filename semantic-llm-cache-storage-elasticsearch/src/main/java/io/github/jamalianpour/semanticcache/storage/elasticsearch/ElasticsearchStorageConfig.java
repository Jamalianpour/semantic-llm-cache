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

    /**
     * Checks if authentication credentials are configured.
     *
     * @return true if username/password or API key is configured
     */
    public boolean hasCredentials() {
        return (username != null && password != null) || apiKey != null;
    }

    /**
     * Creates a new builder for constructing ElasticsearchStorageConfig.
     *
     * @return A new Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder class for constructing ElasticsearchStorageConfig instances.
     */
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

        /** Sets the Elasticsearch URI. @param uri The server URI @return This builder */
        public Builder uri(String uri) {
            this.uri = uri;
            return this;
        }

        /** Sets the index name. @param indexName The index name @return This builder */
        public Builder indexName(String indexName) {
            this.indexName = indexName;
            return this;
        }

        /** Sets the username for authentication. @param username The username @return This builder */
        public Builder username(String username) {
            this.username = username;
            return this;
        }

        /** Sets the password for authentication. @param password The password @return This builder */
        public Builder password(String password) {
            this.password = password;
            return this;
        }

        /** Sets the API key for authentication. @param apiKey The API key @return This builder */
        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        /** Sets the vector dimensions. @param dimensions The number of dimensions @return This builder */
        public Builder dimensions(int dimensions) {
            this.dimensions = dimensions;
            return this;
        }

        /** Sets the similarity metric. @param metric The similarity metric @return This builder */
        public Builder similarityMetric(SimilarityMetric metric) {
            this.similarityMetric = metric;
            return this;
        }

        /** Sets the number of candidates for kNN search. @param numCandidates The candidate count @return This builder */
        public Builder numCandidates(int numCandidates) {
            this.numCandidates = numCandidates;
            return this;
        }

        /** Sets the HNSW M parameter. @param m The M parameter @return This builder */
        public Builder hnswM(int m) {
            this.hnswM = m;
            return this;
        }

        /** Sets the HNSW efConstruction parameter. @param ef The efConstruction value @return This builder */
        public Builder hnswEfConstruction(int ef) {
            this.hnswEfConstruction = ef;
            return this;
        }

        /** Sets the number of shards. @param shards The shard count @return This builder */
        public Builder numberOfShards(int shards) {
            this.numberOfShards = shards;
            return this;
        }

        /** Sets the number of replicas. @param replicas The replica count @return This builder */
        public Builder numberOfReplicas(int replicas) {
            this.numberOfReplicas = replicas;
            return this;
        }

        /** Sets the connect timeout. @param timeout The timeout duration @return This builder */
        public Builder connectTimeout(Duration timeout) {
            this.connectTimeout = timeout;
            return this;
        }

        /** Sets the socket timeout. @param timeout The timeout duration @return This builder */
        public Builder socketTimeout(Duration timeout) {
            this.socketTimeout = timeout;
            return this;
        }

        /**
         * Builds a new ElasticsearchStorageConfig with the configured values.
         *
         * @return A new ElasticsearchStorageConfig instance
         */
        public ElasticsearchStorageConfig build() {
            return new ElasticsearchStorageConfig(
                    uri, indexName, username, password, apiKey, dimensions,
                    similarityMetric, numCandidates, hnswM, hnswEfConstruction,
                    numberOfShards, numberOfReplicas, connectTimeout, socketTimeout
            );
        }
    }
}
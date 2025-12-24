package io.github.jamalianpour.semanticcache.storage.elasticsearch;

import java.time.Duration;
import java.util.Objects;

/**
 * Configuration for Elasticsearch vector storage.
 *
 * @param uri the Elasticsearch server URI (e.g., "http://localhost:9200")
 * @param indexName the name of the index to use for caching
 * @param username the username for basic authentication (optional, can be null)
 * @param password the password for basic authentication (optional, can be null)
 * @param apiKey the API key for authentication (optional, can be null)
 * @param dimensions the number of dimensions in the embedding vectors
 * @param similarityMetric the similarity metric to use for vector comparisons
 * @param numCandidates the number of candidates to consider during kNN search
 * @param hnswM the HNSW M parameter (number of connections per node)
 * @param hnswEfConstruction the HNSW efConstruction parameter (search depth during indexing)
 * @param numberOfShards the number of primary shards for the index
 * @param numberOfReplicas the number of replica shards for the index
 * @param connectTimeout the connection timeout duration
 * @param socketTimeout the socket timeout duration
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
    /**
     * Compact constructor that validates the required configuration parameters.
     */
    public ElasticsearchStorageConfig {
        Objects.requireNonNull(uri, "uri must not be null");
        Objects.requireNonNull(indexName, "indexName must not be null");
        if (dimensions <= 0) {
            throw new IllegalArgumentException("dimensions must be positive");
        }
    }

    /**
     * Supported similarity metrics for vector comparisons in Elasticsearch.
     */
    public enum SimilarityMetric {
        /** Cosine similarity metric. */
        COSINE("cosine"),
        /** Dot product similarity metric. */
        DOT_PRODUCT("dot_product"),
        /** L2 norm (Euclidean distance) similarity metric. */
        L2_NORM("l2_norm");

        private final String value;

        SimilarityMetric(String value) {
            this.value = value;
        }

        /**
         * Gets the Elasticsearch configuration value for this metric.
         *
         * @return the string value used in Elasticsearch configuration
         */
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

        /** Creates a new Builder with default values. */
        public Builder() {}

        /**
         * Sets the Elasticsearch URI.
         *
         * @param uri the server URI
         * @return this builder
         */
        public Builder uri(String uri) {
            this.uri = uri;
            return this;
        }

        /**
         * Sets the index name.
         *
         * @param indexName the index name
         * @return this builder
         */
        public Builder indexName(String indexName) {
            this.indexName = indexName;
            return this;
        }

        /**
         * Sets the username for authentication.
         *
         * @param username the username
         * @return this builder
         */
        public Builder username(String username) {
            this.username = username;
            return this;
        }

        /**
         * Sets the password for authentication.
         *
         * @param password the password
         * @return this builder
         */
        public Builder password(String password) {
            this.password = password;
            return this;
        }

        /**
         * Sets the API key for authentication.
         *
         * @param apiKey the API key
         * @return this builder
         */
        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        /**
         * Sets the vector dimensions.
         *
         * @param dimensions the number of dimensions
         * @return this builder
         */
        public Builder dimensions(int dimensions) {
            this.dimensions = dimensions;
            return this;
        }

        /**
         * Sets the similarity metric.
         *
         * @param metric the similarity metric
         * @return this builder
         */
        public Builder similarityMetric(SimilarityMetric metric) {
            this.similarityMetric = metric;
            return this;
        }

        /**
         * Sets the number of candidates for kNN search.
         *
         * @param numCandidates the candidate count
         * @return this builder
         */
        public Builder numCandidates(int numCandidates) {
            this.numCandidates = numCandidates;
            return this;
        }

        /**
         * Sets the HNSW M parameter.
         *
         * @param m the M parameter
         * @return this builder
         */
        public Builder hnswM(int m) {
            this.hnswM = m;
            return this;
        }

        /**
         * Sets the HNSW efConstruction parameter.
         *
         * @param ef the efConstruction value
         * @return this builder
         */
        public Builder hnswEfConstruction(int ef) {
            this.hnswEfConstruction = ef;
            return this;
        }

        /**
         * Sets the number of shards.
         *
         * @param shards the shard count
         * @return this builder
         */
        public Builder numberOfShards(int shards) {
            this.numberOfShards = shards;
            return this;
        }

        /**
         * Sets the number of replicas.
         *
         * @param replicas the replica count
         * @return this builder
         */
        public Builder numberOfReplicas(int replicas) {
            this.numberOfReplicas = replicas;
            return this;
        }

        /**
         * Sets the connect timeout.
         *
         * @param timeout the timeout duration
         * @return this builder
         */
        public Builder connectTimeout(Duration timeout) {
            this.connectTimeout = timeout;
            return this;
        }

        /**
         * Sets the socket timeout.
         *
         * @param timeout the timeout duration
         * @return this builder
         */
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
package io.github.jamalianpour.semanticcache.storage.elasticsearch;

import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;

/**
 * Factory for creating Elasticsearch vector storage instances.
 */
public final class ElasticsearchVectorStorageFactory {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private ElasticsearchVectorStorageFactory() {}

    /**
     * Creates a new Elasticsearch vector storage instance with default configuration.
     * Uses localhost:9200 as the default Elasticsearch server.
     *
     * @return a new VectorStorage instance configured with default settings
     */
    public static VectorStorage create() {
        return new ElasticsearchVectorStorage(
                ElasticsearchStorageConfig.builder().build()
        );
    }

    /**
     * Creates a new Elasticsearch vector storage instance with the specified URI.
     *
     * @param uri the Elasticsearch server URI (e.g., "http://localhost:9200")
     * @return a new VectorStorage instance configured with the specified URI
     * @throws IllegalArgumentException if the provided URI is null or invalid
     */
    public static VectorStorage create(String uri) {
        return new ElasticsearchVectorStorage(
                ElasticsearchStorageConfig.builder()
                        .uri(uri)
                        .build()
        );
    }

    /**
     * Creates a new Elasticsearch vector storage instance with the specified URI and vector dimensions.
     *
     * @param uri the Elasticsearch server URI (e.g., "http://localhost:9200")
     * @param dimensions the number of dimensions for the vector field
     * @return a new VectorStorage instance configured with the specified parameters
     * @throws IllegalArgumentException if the provided URI is null or dimensions is not positive
     */
    public static VectorStorage create(String uri, int dimensions) {
        return new ElasticsearchVectorStorage(
                ElasticsearchStorageConfig.builder()
                        .uri(uri)
                        .dimensions(dimensions)
                        .build()
        );
    }

    /**
     * Creates a new Elasticsearch vector storage instance with the specified URI, index name, and dimensions.
     *
     * @param uri the Elasticsearch server URI (e.g., "http://localhost:9200")
     * @param indexName the name of the index to use for storing vectors
     * @param dimensions the number of dimensions for the vector field
     * @return a new VectorStorage instance configured with the specified parameters
     * @throws IllegalArgumentException if any parameter is invalid
     */
    public static VectorStorage create(String uri, String indexName, int dimensions) {
        return new ElasticsearchVectorStorage(
                ElasticsearchStorageConfig.builder()
                        .uri(uri)
                        .indexName(indexName)
                        .dimensions(dimensions)
                        .build()
        );
    }

    /**
     * Creates a new Elasticsearch vector storage instance with basic authentication.
     *
     * @param uri the Elasticsearch server URI (e.g., "http://localhost:9200")
     * @param username the username for basic authentication
     * @param password the password for basic authentication
     * @param dimensions the number of dimensions for the vector field
     * @return a new VectorStorage instance configured with basic authentication
     * @throws IllegalArgumentException if any parameter is invalid
     */
    public static VectorStorage createWithAuth(String uri, String username, String password, int dimensions) {
        return new ElasticsearchVectorStorage(
                ElasticsearchStorageConfig.builder()
                        .uri(uri)
                        .username(username)
                        .password(password)
                        .dimensions(dimensions)
                        .build()
        );
    }

    /**
     * Creates a new Elasticsearch vector storage instance with API key authentication.
     *
     * @param uri the Elasticsearch server URI (e.g., "http://localhost:9200")
     * @param apiKey the API key for authentication
     * @param dimensions the number of dimensions for the vector field
     * @return a new VectorStorage instance configured with API key authentication
     * @throws IllegalArgumentException if any parameter is invalid
     */
    public static VectorStorage createWithApiKey(String uri, String apiKey, int dimensions) {
        return new ElasticsearchVectorStorage(
                ElasticsearchStorageConfig.builder()
                        .uri(uri)
                        .apiKey(apiKey)
                        .dimensions(dimensions)
                        .build()
        );
    }

    /**
     * Creates a new Elasticsearch vector storage instance with the provided configuration.
     *
     * @param config the Elasticsearch storage configuration
     * @return a new VectorStorage instance configured with the provided settings
     * @throws IllegalArgumentException if the configuration is null or invalid
     */
    public static VectorStorage create(ElasticsearchStorageConfig config) {
        return new ElasticsearchVectorStorage(config);
    }

    /**
     * Creates a new Elasticsearch vector storage instance for Elastic Cloud deployment.
     * Configures the instance with recommended settings for Elastic Cloud.
     *
     * @param cloudId the Elastic Cloud deployment ID (format: deployment-name:base64-encoded-data)
     * @param apiKey the API key for authentication with Elastic Cloud
     * @param dimensions the number of dimensions for the vector field
     * @return a new VectorStorage instance configured for Elastic Cloud
     * @throws IllegalArgumentException if any parameter is invalid
     */
    public static VectorStorage createElasticCloud(String cloudId, String apiKey, int dimensions) {
        // Cloud ID format: deployment-name:base64-encoded-data
        // Extract the Elasticsearch URL from cloud ID or use direct URL
        return new ElasticsearchVectorStorage(
                ElasticsearchStorageConfig.builder()
                        .uri(cloudId)  // For simplicity, pass the full URL
                        .apiKey(apiKey)
                        .dimensions(dimensions)
                        .numberOfShards(1)
                        .numberOfReplicas(1)
                        .build()
        );
    }

    /**
     * Creates a new Elasticsearch vector storage instance optimized for high-performance search.
     * Uses optimized HNSW parameters and sharding configuration for better search performance.
     *
     * @param uri the Elasticsearch server URI (e.g., "http://localhost:9200")
     * @param dimensions the number of dimensions for the vector field
     * @return a new VectorStorage instance with performance-optimized settings
     * @throws IllegalArgumentException if the URI is invalid or dimensions is not positive
     */
    public static VectorStorage createHighPerformance(String uri, int dimensions) {
        return new ElasticsearchVectorStorage(
                ElasticsearchStorageConfig.builder()
                        .uri(uri)
                        .dimensions(dimensions)
                        .hnswM(32)
                        .hnswEfConstruction(200)
                        .numCandidates(200)
                        .numberOfShards(2)
                        .numberOfReplicas(1)
                        .build()
        );
    }
}
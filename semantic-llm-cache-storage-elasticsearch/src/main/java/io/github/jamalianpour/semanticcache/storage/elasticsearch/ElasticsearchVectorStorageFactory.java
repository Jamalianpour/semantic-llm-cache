package io.github.jamalianpour.semanticcache.storage.elasticsearch;

import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;

/**
 * Factory for creating Elasticsearch vector storage instances.
 */
public final class ElasticsearchVectorStorageFactory {

    private ElasticsearchVectorStorageFactory() {}

    /**
     * Create with default configuration (localhost:9200).
     */
    public static VectorStorage create() {
        return new ElasticsearchVectorStorage(
                ElasticsearchStorageConfig.builder().build()
        );
    }

    /**
     * Create with URI.
     */
    public static VectorStorage create(String uri) {
        return new ElasticsearchVectorStorage(
                ElasticsearchStorageConfig.builder()
                        .uri(uri)
                        .build()
        );
    }

    /**
     * Create with URI and dimensions.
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
     * Create with URI, index name, and dimensions.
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
     * Create with basic authentication.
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
     * Create with API key authentication.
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
     * Create with custom configuration.
     */
    public static VectorStorage create(ElasticsearchStorageConfig config) {
        return new ElasticsearchVectorStorage(config);
    }

    /**
     * Create for Elastic Cloud.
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
     * Create optimized for high-performance search.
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
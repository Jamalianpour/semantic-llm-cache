package io.github.jamalianpour.semanticcache.spring.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Configuration properties for semantic cache.
 */
@ConfigurationProperties(prefix = "semantic-cache")
public class SemanticCacheProperties {

    /**
     * Enable/disable semantic caching globally.
     */
    private boolean enabled = true;

    /**
     * Embedding provider configuration.
     */
    private EmbeddingProperties embedding = new EmbeddingProperties();

    /**
     * Storage backend configuration.
     */
    private StorageProperties storage = new StorageProperties();

    /**
     * Default cache settings.
     */
    private CacheDefaults defaults = new CacheDefaults();

    /**
     * Namespace-specific configurations.
     */
    private Map<String, NamespaceConfig> namespaces = new HashMap<>();

    /**
     * Cost tracking configuration.
     */
    private CostTrackingProperties costTracking = new CostTrackingProperties();

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public EmbeddingProperties getEmbedding() { return embedding; }
    public void setEmbedding(EmbeddingProperties embedding) { this.embedding = embedding; }

    public StorageProperties getStorage() { return storage; }
    public void setStorage(StorageProperties storage) { this.storage = storage; }

    public CacheDefaults getDefaults() { return defaults; }
    public void setDefaults(CacheDefaults defaults) { this.defaults = defaults; }

    public Map<String, NamespaceConfig> getNamespaces() { return namespaces; }
    public void setNamespaces(Map<String, NamespaceConfig> namespaces) { this.namespaces = namespaces; }

    public CostTrackingProperties getCostTracking() { return costTracking; }
    public void setCostTracking(CostTrackingProperties costTracking) { this.costTracking = costTracking; }

    /**
     * Embedding provider configuration.
     */
    public static class EmbeddingProperties {
        private String provider = "openai";
        private String model = "text-embedding-3-small";
        private String apiKey;
        private String baseUrl;
        private int dimensions = 1536;
        private int batchSize = 100;
        private Duration timeout = Duration.ofSeconds(30);
        private int maxRetries = 3;

        // Azure-specific
        private String azureEndpoint;
        private String azureDeployment;
        private String azureApiVersion = "2024-02-01";

        // Ollama-specific
        private String ollamaBaseUrl = "http://localhost:11434";

        // ONNX-specific
        private OnnxProperties onnx = new OnnxProperties();

        public String getProvider() { return provider; }
        public void setProvider(String provider) { this.provider = provider; }

        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }

        public String getApiKey() { return apiKey; }
        public void setApiKey(String apiKey) { this.apiKey = apiKey; }

        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }

        public int getDimensions() { return dimensions; }
        public void setDimensions(int dimensions) { this.dimensions = dimensions; }

        public int getBatchSize() { return batchSize; }
        public void setBatchSize(int batchSize) { this.batchSize = batchSize; }

        public Duration getTimeout() { return timeout; }
        public void setTimeout(Duration timeout) { this.timeout = timeout; }

        public int getMaxRetries() { return maxRetries; }
        public void setMaxRetries(int maxRetries) { this.maxRetries = maxRetries; }

        public String getAzureEndpoint() { return azureEndpoint; }
        public void setAzureEndpoint(String azureEndpoint) { this.azureEndpoint = azureEndpoint; }

        public String getAzureDeployment() { return azureDeployment; }
        public void setAzureDeployment(String azureDeployment) { this.azureDeployment = azureDeployment; }

        public String getAzureApiVersion() { return azureApiVersion; }
        public void setAzureApiVersion(String azureApiVersion) { this.azureApiVersion = azureApiVersion; }

        public String getOllamaBaseUrl() { return ollamaBaseUrl; }
        public void setOllamaBaseUrl(String ollamaBaseUrl) { this.ollamaBaseUrl = ollamaBaseUrl; }

        public OnnxProperties getOnnx() { return onnx; }
        public void setOnnx(OnnxProperties onnx) { this.onnx = onnx; }
    }

    /**
     * ONNX embedding provider configuration.
     */
    public static class OnnxProperties {
        private String pretrainedModel = "ALL_MINILM_L6_V2";
        private String modelDirectory = System.getProperty("user.home") + "/.cache/semantic-cache/models";

        public String getPretrainedModel() { return pretrainedModel; }
        public void setPretrainedModel(String pretrainedModel) { this.pretrainedModel = pretrainedModel; }

        public String getModelDirectory() { return modelDirectory; }
        public void setModelDirectory(String modelDirectory) { this.modelDirectory = modelDirectory; }
    }

    /**
     * Storage backend configuration.
     */
    public static class StorageProperties {
        private String type = "memory";
        private long maxEntries = 50_000;

        // Redis-specific
        private String redisUri = "redis://localhost:6379";
        private String redisIndexName = "semantic-cache";

        // Elasticsearch-specific
        private String elasticsearchUri = "http://localhost:9200";
        private String elasticsearchIndexName = "semantic-cache";
        private String elasticsearchUsername;
        private String elasticsearchPassword;

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }

        public long getMaxEntries() { return maxEntries; }
        public void setMaxEntries(long maxEntries) { this.maxEntries = maxEntries; }

        public String getRedisUri() { return redisUri; }
        public void setRedisUri(String redisUri) { this.redisUri = redisUri; }

        public String getRedisIndexName() { return redisIndexName; }
        public void setRedisIndexName(String redisIndexName) { this.redisIndexName = redisIndexName; }

        public String getElasticsearchUri() { return elasticsearchUri; }
        public void setElasticsearchUri(String elasticsearchUri) { this.elasticsearchUri = elasticsearchUri; }

        public String getElasticsearchIndexName() { return elasticsearchIndexName; }
        public void setElasticsearchIndexName(String elasticsearchIndexName) { this.elasticsearchIndexName = elasticsearchIndexName; }

        public String getElasticsearchUsername() { return elasticsearchUsername; }
        public void setElasticsearchUsername(String elasticsearchUsername) { this.elasticsearchUsername = elasticsearchUsername; }

        public String getElasticsearchPassword() { return elasticsearchPassword; }
        public void setElasticsearchPassword(String elasticsearchPassword) { this.elasticsearchPassword = elasticsearchPassword; }
    }

    /**
     * Default cache settings.
     */
    public static class CacheDefaults {
        private double similarityThreshold = 0.92;
        private Duration ttl = Duration.ofHours(24);
        private long maxEntries = 50_000;
        private String evictionPolicy = "lru";
        private boolean enableL1Cache = true;
        private int l1MaxSize = 10_000;
        private boolean promoteToL1 = true;

        public double getSimilarityThreshold() { return similarityThreshold; }
        public void setSimilarityThreshold(double similarityThreshold) { this.similarityThreshold = similarityThreshold; }

        public Duration getTtl() { return ttl; }
        public void setTtl(Duration ttl) { this.ttl = ttl; }

        public long getMaxEntries() { return maxEntries; }
        public void setMaxEntries(long maxEntries) { this.maxEntries = maxEntries; }

        public String getEvictionPolicy() { return evictionPolicy; }
        public void setEvictionPolicy(String evictionPolicy) { this.evictionPolicy = evictionPolicy; }

        public boolean isEnableL1Cache() { return enableL1Cache; }
        public void setEnableL1Cache(boolean enableL1Cache) { this.enableL1Cache = enableL1Cache; }

        public int getL1MaxSize() { return l1MaxSize; }
        public void setL1MaxSize(int l1MaxSize) { this.l1MaxSize = l1MaxSize; }

        public boolean isPromoteToL1() { return promoteToL1; }
        public void setPromoteToL1(boolean promoteToL1) { this.promoteToL1 = promoteToL1; }
    }

    /**
     * Namespace-specific configuration.
     */
    public static class NamespaceConfig {
        private Double similarityThreshold;
        private Duration ttl;
        private Long maxEntries;

        public Double getSimilarityThreshold() { return similarityThreshold; }
        public void setSimilarityThreshold(Double similarityThreshold) { this.similarityThreshold = similarityThreshold; }

        public Duration getTtl() { return ttl; }
        public void setTtl(Duration ttl) { this.ttl = ttl; }

        public Long getMaxEntries() { return maxEntries; }
        public void setMaxEntries(Long maxEntries) { this.maxEntries = maxEntries; }
    }

    /**
     * Cost tracking configuration.
     */
    public static class CostTrackingProperties {
        private boolean enabled = true;
        private double costPerApiCall = 0.02;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }

        public double getCostPerApiCall() { return costPerApiCall; }
        public void setCostPerApiCall(double costPerApiCall) { this.costPerApiCall = costPerApiCall; }
    }
}
package io.github.jamalianpour.semanticcache.embedding.onnx;

import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;

/**
 * Fluent builder for creating ONNX embedding providers with various options.
 */
public class OnnxEmbeddingProviderBuilder {

    private Path modelPath;
    private Path tokenizerPath;
    private String modelName = "custom-model";
    private int maxSequenceLength = 512;
    private OnnxEmbeddingConfig.PoolingStrategy poolingStrategy = OnnxEmbeddingConfig.PoolingStrategy.MEAN;
    private boolean normalizeEmbeddings = true;
    private int numThreads = Runtime.getRuntime().availableProcessors();
    private OnnxEmbeddingConfig.ExecutionProvider executionProvider = OnnxEmbeddingConfig.ExecutionProvider.CPU;

    // Caching options
    private boolean enableCache = false;
    private int cacheMaxSize = 10_000;
    private Duration cacheTtl = Duration.ofHours(1);

    // Download options
    private String huggingFaceRepoId;
    private Path downloadTargetDir;

    private OnnxEmbeddingProviderBuilder() {
    }

    /**
     * Creates a new builder for constructing ONNX embedding providers.
     *
     * @return A new OnnxEmbeddingProviderBuilder instance
     */
    public static OnnxEmbeddingProviderBuilder builder() {
        return new OnnxEmbeddingProviderBuilder();
    }

    /**
     * Sets the model and tokenizer paths directly.
     *
     * @param modelPath Path to the ONNX model file
     * @param tokenizerPath Path to the tokenizer JSON file
     * @return This builder instance for method chaining
     */
    public OnnxEmbeddingProviderBuilder modelPath(Path modelPath, Path tokenizerPath) {
        this.modelPath = modelPath;
        this.tokenizerPath = tokenizerPath;
        return this;
    }

    /**
     * Sets the model directory containing model.onnx and tokenizer.json.
     *
     * @param directory Directory containing the model files
     * @return This builder instance for method chaining
     */
    public OnnxEmbeddingProviderBuilder modelDirectory(Path directory) {
        this.modelPath = directory.resolve("model.onnx");
        this.tokenizerPath = directory.resolve("tokenizer.json");
        return this;
    }

    /**
     * Configures the builder to use a pretrained model with recommended settings.
     *
     * @param model The pretrained model configuration
     * @return This builder instance for method chaining
     */
    public OnnxEmbeddingProviderBuilder pretrained(PretrainedModel model) {
        this.modelName = model.getModelName();
        this.maxSequenceLength = model.getMaxSequenceLength();
        this.poolingStrategy = model.getPoolingStrategy();
        this.normalizeEmbeddings = model.isNormalizeEmbeddings();
        return this;
    }

    /**
     * Downloads a model from HuggingFace Hub.
     *
     * @param repoId HuggingFace repository ID
     * @param targetDir Directory to download the model to
     * @return This builder instance for method chaining
     */
    public OnnxEmbeddingProviderBuilder fromHuggingFace(String repoId, Path targetDir) {
        this.huggingFaceRepoId = repoId;
        this.downloadTargetDir = targetDir;
        return this;
    }

    /**
     * Downloads a pretrained model from HuggingFace Hub with recommended settings.
     *
     * @param model The pretrained model to download
     * @param targetDir Directory to download the model to
     * @return This builder instance for method chaining
     */
    public OnnxEmbeddingProviderBuilder downloadPretrained(PretrainedModel model, Path targetDir) {
        this.huggingFaceRepoId = ModelDownloader.getRepoId(model);
        this.downloadTargetDir = targetDir;
        return pretrained(model);
    }

    /** Sets the model name. @param name The model name @return This builder */
    public OnnxEmbeddingProviderBuilder modelName(String name) {
        this.modelName = name;
        return this;
    }

    /** Sets the max sequence length. @param maxLength The maximum sequence length @return This builder */
    public OnnxEmbeddingProviderBuilder maxSequenceLength(int maxLength) {
        this.maxSequenceLength = maxLength;
        return this;
    }

    /** Sets the pooling strategy. @param strategy The pooling strategy @return This builder */
    public OnnxEmbeddingProviderBuilder poolingStrategy(OnnxEmbeddingConfig.PoolingStrategy strategy) {
        this.poolingStrategy = strategy;
        return this;
    }

    /** Sets whether to normalize embeddings. @param normalize true to normalize @return This builder */
    public OnnxEmbeddingProviderBuilder normalizeEmbeddings(boolean normalize) {
        this.normalizeEmbeddings = normalize;
        return this;
    }

    /** Sets the number of threads. @param threads The thread count @return This builder */
    public OnnxEmbeddingProviderBuilder numThreads(int threads) {
        this.numThreads = threads;
        return this;
    }

    /** Configures CPU execution provider. @return This builder */
    public OnnxEmbeddingProviderBuilder cpu() {
        this.executionProvider = OnnxEmbeddingConfig.ExecutionProvider.CPU;
        return this;
    }

    /** Configures CUDA GPU execution provider. @return This builder */
    public OnnxEmbeddingProviderBuilder cuda() {
        this.executionProvider = OnnxEmbeddingConfig.ExecutionProvider.CUDA;
        return this;
    }

    /** Configures CoreML execution provider (macOS/iOS). @return This builder */
    public OnnxEmbeddingProviderBuilder coreMl() {
        this.executionProvider = OnnxEmbeddingConfig.ExecutionProvider.CORE_ML;
        return this;
    }

    /** Configures DirectML execution provider (Windows). @return This builder */
    public OnnxEmbeddingProviderBuilder directMl() {
        this.executionProvider = OnnxEmbeddingConfig.ExecutionProvider.DIRECT_ML;
        return this;
    }

    /**
     * Enables embedding cache with default settings.
     *
     * @return This builder instance for method chaining
     */
    public OnnxEmbeddingProviderBuilder withCache() {
        this.enableCache = true;
        return this;
    }

    /**
     * Enables embedding cache with custom settings.
     *
     * @param maxSize Maximum number of embeddings to cache
     * @param ttl Time-to-live for cached entries
     * @return This builder instance for method chaining
     */
    public OnnxEmbeddingProviderBuilder withCache(int maxSize, Duration ttl) {
        this.enableCache = true;
        this.cacheMaxSize = maxSize;
        this.cacheTtl = ttl;
        return this;
    }

    /**
     * Builds the embedding provider with the configured settings.
     *
     * @return A new EmbeddingProvider instance
     * @throws IllegalStateException if model and tokenizer paths are not set
     * @throws RuntimeException if model download fails
     */
    public EmbeddingProvider build() {
        // Download model if needed
        if (huggingFaceRepoId != null && downloadTargetDir != null) {
            try {
                ModelDownloader downloader = new ModelDownloader();
                Path modelDir = downloader.ensureModel(huggingFaceRepoId, downloadTargetDir);
                this.modelPath = modelDir.resolve("model.onnx");
                this.tokenizerPath = modelDir.resolve("tokenizer.json");
            } catch (IOException | InterruptedException e) {
                throw new RuntimeException("Failed to download model: " + e.getMessage(), e);
            }
        }

        if (modelPath == null || tokenizerPath == null) {
            throw new IllegalStateException("Model and tokenizer paths must be set");
        }

        OnnxEmbeddingConfig config = OnnxEmbeddingConfig.builder(modelPath, tokenizerPath)
                .modelName(modelName)
                .maxSequenceLength(maxSequenceLength)
                .poolingStrategy(poolingStrategy)
                .normalizeEmbeddings(normalizeEmbeddings)
                .numThreads(numThreads)
                .executionProvider(executionProvider)
                .build();

        OnnxEmbeddingProvider provider = new OnnxEmbeddingProvider(config);

        if (enableCache) {
            return new CachedOnnxEmbeddingProvider(provider, cacheMaxSize, cacheTtl);
        }

        return provider;
    }
}
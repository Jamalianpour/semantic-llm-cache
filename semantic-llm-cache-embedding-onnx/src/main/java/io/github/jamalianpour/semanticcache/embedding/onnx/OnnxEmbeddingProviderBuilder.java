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

    public static OnnxEmbeddingProviderBuilder builder() {
        return new OnnxEmbeddingProviderBuilder();
    }

    /**
     * Set model and tokenizer paths directly.
     */
    public OnnxEmbeddingProviderBuilder modelPath(Path modelPath, Path tokenizerPath) {
        this.modelPath = modelPath;
        this.tokenizerPath = tokenizerPath;
        return this;
    }

    /**
     * Set model directory (expects model.onnx and tokenizer.json).
     */
    public OnnxEmbeddingProviderBuilder modelDirectory(Path directory) {
        this.modelPath = directory.resolve("model.onnx");
        this.tokenizerPath = directory.resolve("tokenizer.json");
        return this;
    }

    /**
     * Use a pretrained model with recommended settings.
     */
    public OnnxEmbeddingProviderBuilder pretrained(PretrainedModel model) {
        this.modelName = model.getModelName();
        this.maxSequenceLength = model.getMaxSequenceLength();
        this.poolingStrategy = model.getPoolingStrategy();
        this.normalizeEmbeddings = model.isNormalizeEmbeddings();
        return this;
    }

    /**
     * Download model from HuggingFace Hub.
     */
    public OnnxEmbeddingProviderBuilder fromHuggingFace(String repoId, Path targetDir) {
        this.huggingFaceRepoId = repoId;
        this.downloadTargetDir = targetDir;
        return this;
    }

    /**
     * Download pretrained model from HuggingFace Hub.
     */
    public OnnxEmbeddingProviderBuilder downloadPretrained(PretrainedModel model, Path targetDir) {
        this.huggingFaceRepoId = ModelDownloader.getRepoId(model);
        this.downloadTargetDir = targetDir;
        return pretrained(model);
    }

    public OnnxEmbeddingProviderBuilder modelName(String name) {
        this.modelName = name;
        return this;
    }

    public OnnxEmbeddingProviderBuilder maxSequenceLength(int maxLength) {
        this.maxSequenceLength = maxLength;
        return this;
    }

    public OnnxEmbeddingProviderBuilder poolingStrategy(OnnxEmbeddingConfig.PoolingStrategy strategy) {
        this.poolingStrategy = strategy;
        return this;
    }

    public OnnxEmbeddingProviderBuilder normalizeEmbeddings(boolean normalize) {
        this.normalizeEmbeddings = normalize;
        return this;
    }

    public OnnxEmbeddingProviderBuilder numThreads(int threads) {
        this.numThreads = threads;
        return this;
    }

    public OnnxEmbeddingProviderBuilder cpu() {
        this.executionProvider = OnnxEmbeddingConfig.ExecutionProvider.CPU;
        return this;
    }

    public OnnxEmbeddingProviderBuilder cuda() {
        this.executionProvider = OnnxEmbeddingConfig.ExecutionProvider.CUDA;
        return this;
    }

    public OnnxEmbeddingProviderBuilder coreMl() {
        this.executionProvider = OnnxEmbeddingConfig.ExecutionProvider.CORE_ML;
        return this;
    }

    public OnnxEmbeddingProviderBuilder directMl() {
        this.executionProvider = OnnxEmbeddingConfig.ExecutionProvider.DIRECT_ML;
        return this;
    }

    /**
     * Enable embedding cache.
     */
    public OnnxEmbeddingProviderBuilder withCache() {
        this.enableCache = true;
        return this;
    }

    /**
     * Enable embedding cache with custom settings.
     */
    public OnnxEmbeddingProviderBuilder withCache(int maxSize, Duration ttl) {
        this.enableCache = true;
        this.cacheMaxSize = maxSize;
        this.cacheTtl = ttl;
        return this;
    }

    /**
     * Build the embedding provider.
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
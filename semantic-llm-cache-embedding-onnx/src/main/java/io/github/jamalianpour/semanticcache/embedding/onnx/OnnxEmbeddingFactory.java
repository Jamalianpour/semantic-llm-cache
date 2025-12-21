package io.github.jamalianpour.semanticcache.embedding.onnx;

import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;

import java.nio.file.Path;

/**
 * Factory for creating ONNX embedding provider instances.
 */
public final class OnnxEmbeddingFactory {

    private OnnxEmbeddingFactory() {
    }

    /**
     * Create with model and tokenizer paths.
     */
    public static EmbeddingProvider create(Path modelPath, Path tokenizerPath) {
        return new OnnxEmbeddingProvider(
                OnnxEmbeddingConfig.builder(modelPath, tokenizerPath).build()
        );
    }

    /**
     * Create with model directory (expects model.onnx and tokenizer.json).
     */
    public static EmbeddingProvider create(Path modelDirectory) {
        Path modelPath = modelDirectory.resolve("model.onnx");
        Path tokenizerPath = modelDirectory.resolve("tokenizer.json");
        return new OnnxEmbeddingProvider(
                OnnxEmbeddingConfig.builder(modelPath, tokenizerPath).build()
        );
    }

    /**
     * Create with pretrained model configuration.
     */
    public static EmbeddingProvider create(Path modelDirectory, PretrainedModel pretrainedModel) {
        Path modelPath = modelDirectory.resolve("model.onnx");
        Path tokenizerPath = modelDirectory.resolve("tokenizer.json");

        return new OnnxEmbeddingProvider(
                OnnxEmbeddingConfig.builder(modelPath, tokenizerPath)
                        .modelName(pretrainedModel.getModelName())
                        .maxSequenceLength(pretrainedModel.getMaxSequenceLength())
                        .poolingStrategy(pretrainedModel.getPoolingStrategy())
                        .normalizeEmbeddings(pretrainedModel.isNormalizeEmbeddings())
                        .build()
        );
    }

    /**
     * Create with custom configuration.
     */
    public static EmbeddingProvider create(OnnxEmbeddingConfig config) {
        return new OnnxEmbeddingProvider(config);
    }

    /**
     * Create optimized for CPU performance.
     */
    public static EmbeddingProvider createCpuOptimized(Path modelPath, Path tokenizerPath) {
        return new OnnxEmbeddingProvider(
                OnnxEmbeddingConfig.builder(modelPath, tokenizerPath)
                        .executionProvider(OnnxEmbeddingConfig.ExecutionProvider.CPU)
                        .numThreads(Runtime.getRuntime().availableProcessors())
                        .build()
        );
    }

    /**
     * Create with CUDA GPU acceleration.
     */
    public static EmbeddingProvider createCuda(Path modelPath, Path tokenizerPath) {
        return new OnnxEmbeddingProvider(
                OnnxEmbeddingConfig.builder(modelPath, tokenizerPath)
                        .executionProvider(OnnxEmbeddingConfig.ExecutionProvider.CUDA)
                        .build()
        );
    }

    /**
     * Create with CoreML (macOS/iOS).
     */
    public static EmbeddingProvider createCoreMl(Path modelPath, Path tokenizerPath) {
        return new OnnxEmbeddingProvider(
                OnnxEmbeddingConfig.builder(modelPath, tokenizerPath)
                        .executionProvider(OnnxEmbeddingConfig.ExecutionProvider.CORE_ML)
                        .build()
        );
    }
}


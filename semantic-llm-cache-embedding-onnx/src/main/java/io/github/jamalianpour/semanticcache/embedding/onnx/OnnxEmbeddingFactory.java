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
     * Creates an ONNX embedding provider with model and tokenizer paths.
     *
     * @param modelPath Path to the ONNX model file
     * @param tokenizerPath Path to the tokenizer JSON file
     * @return A new EmbeddingProvider instance
     */
    public static EmbeddingProvider create(Path modelPath, Path tokenizerPath) {
        return new OnnxEmbeddingProvider(
                OnnxEmbeddingConfig.builder(modelPath, tokenizerPath).build()
        );
    }

    /**
     * Creates an ONNX embedding provider from a model directory.
     * Expects model.onnx and tokenizer.json files in the directory.
     *
     * @param modelDirectory Directory containing the model files
     * @return A new EmbeddingProvider instance
     */
    public static EmbeddingProvider create(Path modelDirectory) {
        Path modelPath = modelDirectory.resolve("model.onnx");
        Path tokenizerPath = modelDirectory.resolve("tokenizer.json");
        return new OnnxEmbeddingProvider(
                OnnxEmbeddingConfig.builder(modelPath, tokenizerPath).build()
        );
    }

    /**
     * Creates an ONNX embedding provider with pretrained model configuration.
     *
     * @param modelDirectory Directory containing the model files
     * @param pretrainedModel The pretrained model configuration to use
     * @return A new EmbeddingProvider instance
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
     * Creates an ONNX embedding provider with custom configuration.
     *
     * @param config The ONNX embedding configuration
     * @return A new EmbeddingProvider instance
     */
    public static EmbeddingProvider create(OnnxEmbeddingConfig config) {
        return new OnnxEmbeddingProvider(config);
    }

    /**
     * Creates an ONNX embedding provider optimized for CPU performance.
     *
     * @param modelPath Path to the ONNX model file
     * @param tokenizerPath Path to the tokenizer JSON file
     * @return A new EmbeddingProvider instance with CPU optimization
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
     * Creates an ONNX embedding provider with CUDA GPU acceleration.
     *
     * @param modelPath Path to the ONNX model file
     * @param tokenizerPath Path to the tokenizer JSON file
     * @return A new EmbeddingProvider instance with CUDA acceleration
     */
    public static EmbeddingProvider createCuda(Path modelPath, Path tokenizerPath) {
        return new OnnxEmbeddingProvider(
                OnnxEmbeddingConfig.builder(modelPath, tokenizerPath)
                        .executionProvider(OnnxEmbeddingConfig.ExecutionProvider.CUDA)
                        .build()
        );
    }

    /**
     * Creates an ONNX embedding provider with CoreML acceleration (macOS/iOS).
     *
     * @param modelPath Path to the ONNX model file
     * @param tokenizerPath Path to the tokenizer JSON file
     * @return A new EmbeddingProvider instance with CoreML acceleration
     */
    public static EmbeddingProvider createCoreMl(Path modelPath, Path tokenizerPath) {
        return new OnnxEmbeddingProvider(
                OnnxEmbeddingConfig.builder(modelPath, tokenizerPath)
                        .executionProvider(OnnxEmbeddingConfig.ExecutionProvider.CORE_ML)
                        .build()
        );
    }
}


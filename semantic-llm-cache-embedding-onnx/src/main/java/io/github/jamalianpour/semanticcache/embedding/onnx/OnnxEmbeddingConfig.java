package io.github.jamalianpour.semanticcache.embedding.onnx;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Configuration for ONNX embedding provider.
 */
public record OnnxEmbeddingConfig(
        Path modelPath,
        Path tokenizerPath,
        String modelName,
        int maxSequenceLength,
        PoolingStrategy poolingStrategy,
        boolean normalizeEmbeddings,
        int numThreads,
        ExecutionProvider executionProvider
) {
    public OnnxEmbeddingConfig {
        Objects.requireNonNull(modelPath, "modelPath must not be null");
        Objects.requireNonNull(tokenizerPath, "tokenizerPath must not be null");
        if (maxSequenceLength <= 0) {
            throw new IllegalArgumentException("maxSequenceLength must be positive");
        }
    }

    /**
     * Pooling strategy for token embeddings.
     */
    public enum PoolingStrategy {
        MEAN,       // Average all token embeddings
        CLS,        // Use [CLS] token embedding
        MAX,        // Max pooling
        MEAN_SQRT   // Mean with sqrt(length) normalization
    }

    /**
     * ONNX execution provider.
     */
    public enum ExecutionProvider {
        CPU,
        CUDA,
        CORE_ML,
        DIRECT_ML
    }

    public static Builder builder(Path modelPath, Path tokenizerPath) {
        return new Builder(modelPath, tokenizerPath);
    }

    public static class Builder {
        private final Path modelPath;
        private final Path tokenizerPath;
        private String modelName = "custom-onnx-model";
        private int maxSequenceLength = 512;
        private PoolingStrategy poolingStrategy = PoolingStrategy.MEAN;
        private boolean normalizeEmbeddings = true;
        private int numThreads = Runtime.getRuntime().availableProcessors();
        private ExecutionProvider executionProvider = ExecutionProvider.CPU;

        private Builder(Path modelPath, Path tokenizerPath) {
            this.modelPath = modelPath;
            this.tokenizerPath = tokenizerPath;
        }

        public Builder modelName(String modelName) {
            this.modelName = modelName;
            return this;
        }

        public Builder maxSequenceLength(int maxLength) {
            this.maxSequenceLength = maxLength;
            return this;
        }

        public Builder poolingStrategy(PoolingStrategy strategy) {
            this.poolingStrategy = strategy;
            return this;
        }

        public Builder normalizeEmbeddings(boolean normalize) {
            this.normalizeEmbeddings = normalize;
            return this;
        }

        public Builder numThreads(int threads) {
            this.numThreads = threads;
            return this;
        }

        public Builder executionProvider(ExecutionProvider provider) {
            this.executionProvider = provider;
            return this;
        }

        public OnnxEmbeddingConfig build() {
            return new OnnxEmbeddingConfig(
                    modelPath, tokenizerPath, modelName, maxSequenceLength,
                    poolingStrategy, normalizeEmbeddings, numThreads, executionProvider
            );
        }
    }
}

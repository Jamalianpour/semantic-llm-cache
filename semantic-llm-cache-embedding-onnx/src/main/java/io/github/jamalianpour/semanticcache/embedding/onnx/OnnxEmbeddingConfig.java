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

    /**
     * Creates a new builder for constructing OnnxEmbeddingConfig.
     *
     * @param modelPath Path to the ONNX model file
     * @param tokenizerPath Path to the tokenizer JSON file
     * @return A new Builder instance
     */
    public static Builder builder(Path modelPath, Path tokenizerPath) {
        return new Builder(modelPath, tokenizerPath);
    }

    /**
     * Builder class for constructing OnnxEmbeddingConfig instances.
     */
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

        /** Sets the model name. @param modelName The model name @return This builder */
        public Builder modelName(String modelName) {
            this.modelName = modelName;
            return this;
        }

        /** Sets the maximum sequence length. @param maxLength The max sequence length @return This builder */
        public Builder maxSequenceLength(int maxLength) {
            this.maxSequenceLength = maxLength;
            return this;
        }

        /** Sets the pooling strategy. @param strategy The pooling strategy @return This builder */
        public Builder poolingStrategy(PoolingStrategy strategy) {
            this.poolingStrategy = strategy;
            return this;
        }

        /** Sets whether to normalize embeddings. @param normalize true to normalize @return This builder */
        public Builder normalizeEmbeddings(boolean normalize) {
            this.normalizeEmbeddings = normalize;
            return this;
        }

        /** Sets the number of threads. @param threads The thread count @return This builder */
        public Builder numThreads(int threads) {
            this.numThreads = threads;
            return this;
        }

        /** Sets the execution provider. @param provider The execution provider @return This builder */
        public Builder executionProvider(ExecutionProvider provider) {
            this.executionProvider = provider;
            return this;
        }

        /**
         * Builds a new OnnxEmbeddingConfig with the configured values.
         *
         * @return A new OnnxEmbeddingConfig instance
         */
        public OnnxEmbeddingConfig build() {
            return new OnnxEmbeddingConfig(
                    modelPath, tokenizerPath, modelName, maxSequenceLength,
                    poolingStrategy, normalizeEmbeddings, numThreads, executionProvider
            );
        }
    }
}

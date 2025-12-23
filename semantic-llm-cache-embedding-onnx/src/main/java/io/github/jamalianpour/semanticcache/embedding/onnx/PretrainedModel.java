package io.github.jamalianpour.semanticcache.embedding.onnx;

/**
 * Pre-configured settings for popular embedding models.
 */
public enum PretrainedModel {

    // Sentence Transformers models
    ALL_MINILM_L6_V2(
            "all-MiniLM-L6-v2",
            384,
            256,
            OnnxEmbeddingConfig.PoolingStrategy.MEAN,
            true
    ),

    ALL_MPNET_BASE_V2(
            "all-mpnet-base-v2",
            768,
            384,
            OnnxEmbeddingConfig.PoolingStrategy.MEAN,
            true
    ),

    PARAPHRASE_MINILM_L6_V2(
            "paraphrase-MiniLM-L6-v2",
            384,
            128,
            OnnxEmbeddingConfig.PoolingStrategy.MEAN,
            true
    ),

    // BGE models
    BGE_M3(
            "bge-m3",
            1024,
            8192,
            OnnxEmbeddingConfig.PoolingStrategy.CLS,
            true
    ),

    BGE_SMALL_EN(
            "bge-small-en-v1.5",
            384,
            512,
            OnnxEmbeddingConfig.PoolingStrategy.CLS,
            true
    ),

    BGE_BASE_EN(
            "bge-base-en-v1.5",
            768,
            512,
            OnnxEmbeddingConfig.PoolingStrategy.CLS,
            true
    ),

    BGE_LARGE_EN(
            "bge-large-en-v1.5",
            1024,
            512,
            OnnxEmbeddingConfig.PoolingStrategy.CLS,
            true
    ),

    // E5 models
    E5_SMALL_V2(
            "e5-small-v2",
            384,
            512,
            OnnxEmbeddingConfig.PoolingStrategy.MEAN,
            true
    ),

    E5_BASE_V2(
            "e5-base-v2",
            768,
            512,
            OnnxEmbeddingConfig.PoolingStrategy.MEAN,
            true
    ),

    // Nomic
    NOMIC_EMBED_TEXT_V1(
            "nomic-embed-text-v1",
            768,
            8192,
            OnnxEmbeddingConfig.PoolingStrategy.MEAN,
            true
    ),

    NOMIC_EMBED_TEXT_V1_5(
            "nomic-embed-text-v1.5",
            768,
            8192,
            OnnxEmbeddingConfig.PoolingStrategy.MEAN,
            true
    ),

    // This model does not support onnx yet
//    NOMIC_EMBED_TEXT_V2_MOE(
//            "nomic-embed-text-v2-moe",
//            768,
//            512,
//            OnnxEmbeddingConfig.PoolingStrategy.MEAN,
//            true
//    ),

    // GTE
    GTE_SMALL(
            "gte-small",
            384,
            512,
            OnnxEmbeddingConfig.PoolingStrategy.MEAN,
            true
    ),

    GTE_BASE(
            "gte-base",
            768,
            512,
            OnnxEmbeddingConfig.PoolingStrategy.MEAN,
            true
    );

    private final String modelName;
    private final int dimensions;
    private final int maxSequenceLength;
    private final OnnxEmbeddingConfig.PoolingStrategy poolingStrategy;
    private final boolean normalizeEmbeddings;

    PretrainedModel(String modelName, int dimensions, int maxSequenceLength,
                    OnnxEmbeddingConfig.PoolingStrategy poolingStrategy, boolean normalizeEmbeddings) {
        this.modelName = modelName;
        this.dimensions = dimensions;
        this.maxSequenceLength = maxSequenceLength;
        this.poolingStrategy = poolingStrategy;
        this.normalizeEmbeddings = normalizeEmbeddings;
    }

    /** Returns the model name. @return The model name */
    public String getModelName() { return modelName; }
    /** Returns the embedding dimensions. @return The number of dimensions */
    public int getDimensions() { return dimensions; }
    /** Returns the maximum sequence length. @return The max sequence length */
    public int getMaxSequenceLength() { return maxSequenceLength; }
    /** Returns the pooling strategy. @return The pooling strategy */
    public OnnxEmbeddingConfig.PoolingStrategy getPoolingStrategy() { return poolingStrategy; }
    /** Returns whether embeddings should be normalized. @return true if normalization is enabled */
    public boolean isNormalizeEmbeddings() { return normalizeEmbeddings; }
}
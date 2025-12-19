package io.github.jamalianpour.semanticcache.embedding.openai;

/**
 * Available OpenAI embedding models.
 */
public enum OpenAiModel {
    TEXT_EMBEDDING_3_SMALL("text-embedding-3-small", 1536),
    TEXT_EMBEDDING_3_LARGE("text-embedding-3-large", 3072),
    TEXT_EMBEDDING_ADA_002("text-embedding-ada-002", 1536);

    private final String modelName;
    private final int dimensions;

    OpenAiModel(String modelName, int dimensions) {
        this.modelName = modelName;
        this.dimensions = dimensions;
    }

    public String getModelName() {
        return modelName;
    }

    public int getDimensions() {
        return dimensions;
    }
}
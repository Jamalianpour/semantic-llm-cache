package io.github.jamalianpour.semanticcache.core.embedding;

import java.util.List;

/**
 * Provider for generating text embeddings.
 */
public interface EmbeddingProvider {

    /**
     * Generate embedding for a single text.
     */
    float[] embed(String text);

    /**
     * Generate embeddings for multiple texts in batch.
     */
    List<float[]> embedBatch(List<String> texts);

    /**
     * Get the dimension of embeddings produced by this provider.
     */
    int getDimensions();

    /**
     * Get the model name used by this provider.
     */
    String getModelName();
}

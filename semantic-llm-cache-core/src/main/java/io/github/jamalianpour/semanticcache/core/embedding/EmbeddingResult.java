package io.github.jamalianpour.semanticcache.core.embedding;

/**
 * Result of an embedding operation.
 */
public record EmbeddingResult(
        float[] vector,
        int tokenCount,
        String model
) {
    /**
     * Returns the dimensionality of the embedding vector.
     *
     * @return The number of dimensions, or 0 if the vector is null
     */
    public int dimensions() {
        return vector != null ? vector.length : 0;
    }
}
package io.github.jamalianpour.semanticcache.core.embedding;

/**
 * Result of an embedding operation.
 */
public record EmbeddingResult(
        float[] vector,
        int tokenCount,
        String model
) {
    public int dimensions() {
        return vector != null ? vector.length : 0;
    }
}
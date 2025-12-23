package io.github.jamalianpour.semanticcache.core.similarity;

/**
 * Engine for computing vector similarity.
 */
public interface SimilarityEngine {

    /**
     * Computes the similarity between two vectors.
     *
     * @param vector1 The first vector
     * @param vector2 The second vector
     * @return A similarity score between 0.0 and 1.0, where 1.0 indicates identical vectors
     * @throws IllegalArgumentException if vectors have different dimensions
     */
    double similarity(float[] vector1, float[] vector2);

    /**
     * Returns the name of this similarity algorithm.
     *
     * @return The algorithm name
     */
    String getName();
}
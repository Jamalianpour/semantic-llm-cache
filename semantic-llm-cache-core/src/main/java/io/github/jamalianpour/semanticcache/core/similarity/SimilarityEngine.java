package io.github.jamalianpour.semanticcache.core.similarity;

/**
 * Engine for computing vector similarity.
 */
public interface SimilarityEngine {

    /**
     * Compute similarity between two vectors.
     * @return similarity score between 0.0 and 1.0
     */
    double similarity(float[] vector1, float[] vector2);

    /**
     * @return the name of this similarity method.
     */
    String getName();
}
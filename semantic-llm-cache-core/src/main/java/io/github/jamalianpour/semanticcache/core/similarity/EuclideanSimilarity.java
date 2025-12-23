package io.github.jamalianpour.semanticcache.core.similarity;

/**
 * Euclidean distance-based similarity implementation.
 * <p>
 * Converts Euclidean distance to a similarity score between 0 and 1.
 * Smaller distances result in higher similarity scores.
 * </p>
 * <p>
 * Formula: similarity = 1 / (1 + distance)
 * </p>
 */
public class EuclideanSimilarity implements SimilarityEngine {

    /** Singleton instance of the EuclideanSimilarity engine. */
    public static final EuclideanSimilarity INSTANCE = new EuclideanSimilarity();

    @Override
    public double similarity(float[] vector1, float[] vector2) {
        if (vector1.length != vector2.length) {
            throw new IllegalArgumentException("Vectors must have same dimensions");
        }

        double sumSquaredDiff = 0.0;
        for (int i = 0; i < vector1.length; i++) {
            double diff = vector1[i] - vector2[i];
            sumSquaredDiff += diff * diff;
        }

        double distance = Math.sqrt(sumSquaredDiff);

        // Convert distance to similarity: closer vectors = higher similarity
        return 1.0 / (1.0 + distance);
    }

    @Override
    public String getName() {
        return "euclidean";
    }
}
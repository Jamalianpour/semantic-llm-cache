package io.github.jamalianpour.semanticcache.core.similarity;

/**
 * Manhattan distance-based similarity implementation.
 * <p>
 * Also known as L1 distance or taxicab distance.
 * Measures the sum of absolute differences between vector components.
 * </p>
 * <p>
 * Converts Manhattan distance to a similarity score between 0 and 1.
 * Smaller distances result in higher similarity scores.
 * </p>
 * <p>
 * Formula: similarity = 1 / (1 + distance)
 * </p>
 * <p>
 * Manhattan distance can be more robust to outliers compared to Euclidean
 * distance, as it doesn't square the differences.
 * </p>
 */
public class ManhattanSimilarity implements SimilarityEngine {

    /** Singleton instance of the ManhattanSimilarity engine. */
    public static final ManhattanSimilarity INSTANCE = new ManhattanSimilarity();

    @Override
    public double similarity(float[] vector1, float[] vector2) {
        if (vector1.length != vector2.length) {
            throw new IllegalArgumentException("Vectors must have same dimensions");
        }

        double sumAbsDiff = 0.0;
        for (int i = 0; i < vector1.length; i++) {
            sumAbsDiff += Math.abs(vector1[i] - vector2[i]);
        }

        // Convert distance to similarity: closer vectors = higher similarity
        return 1.0 / (1.0 + sumAbsDiff);
    }

    @Override
    public String getName() {
        return "manhattan";
    }
}
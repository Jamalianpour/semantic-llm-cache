package io.github.jamalianpour.semanticcache.core.similarity;

/**
 * Cosine similarity implementation.
 */
public class CosineSimilarity implements SimilarityEngine {

    public static final CosineSimilarity INSTANCE = new CosineSimilarity();

    @Override
    public double similarity(float[] vector1, float[] vector2) {
        if (vector1.length != vector2.length) {
            throw new IllegalArgumentException("Vectors must have same dimensions");
        }

        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (int i = 0; i < vector1.length; i++) {
            dotProduct += vector1[i] * vector2[i];
            norm1 += vector1[i] * vector1[i];
            norm2 += vector2[i] * vector2[i];
        }

        double denominator = Math.sqrt(norm1) * Math.sqrt(norm2);
        if (denominator == 0.0) {
            return 0.0;
        }

        return dotProduct / denominator;
    }

    @Override
    public String getName() {
        return "cosine";
    }
}
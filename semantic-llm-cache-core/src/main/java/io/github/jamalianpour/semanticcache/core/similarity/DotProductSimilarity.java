package io.github.jamalianpour.semanticcache.core.similarity;

/**
 * Dot product similarity implementation.
 * <p>
 * Best suited for normalized vectors (unit vectors with magnitude 1).
 * For normalized vectors, dot product equals cosine similarity.
 * </p>
 * <p>
 * For unnormalized vectors, this measures both directional alignment
 * and magnitude, which can be useful when vector magnitude carries meaning.
 * </p>
 * <p>
 * The result is normalized to [0, 1] range using sigmoid transformation
 * to ensure compatibility with threshold-based filtering.
 * </p>
 */
public class DotProductSimilarity implements SimilarityEngine {

    public static final DotProductSimilarity INSTANCE = new DotProductSimilarity();

    private final boolean normalizeOutput;

    public DotProductSimilarity() {
        this(true);
    }

    public DotProductSimilarity(boolean normalizeOutput) {
        this.normalizeOutput = normalizeOutput;
    }

    @Override
    public double similarity(float[] vector1, float[] vector2) {
        if (vector1.length != vector2.length) {
            throw new IllegalArgumentException("Vectors must have same dimensions");
        }

        double dotProduct = 0.0;
        for (int i = 0; i < vector1.length; i++) {
            dotProduct += vector1[i] * vector2[i];
        }

        if (normalizeOutput) {
            // Normalize to [0, 1] using sigmoid function
            return 1.0 / (1.0 + Math.exp(-dotProduct));
        }

        return dotProduct;
    }

    @Override
    public String getName() {
        return "dot_product";
    }
}
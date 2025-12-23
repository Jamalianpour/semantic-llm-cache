package io.github.jamalianpour.semanticcache.core.similarity;

/**
 * Enumeration of available similarity algorithms.
 * <p>
 * Each algorithm has different characteristics suitable for different use cases:
 * </p>
 * <ul>
 *   <li><b>COSINE</b> - Best for text embeddings. Measures angle between vectors,
 *       ignoring magnitude. Most commonly used for semantic similarity.</li>
 *   <li><b>EUCLIDEAN</b> - Measures straight-line distance. Sensitive to both
 *       direction and magnitude. Good when vector magnitude is meaningful.</li>
 *   <li><b>DOT_PRODUCT</b> - Fast computation. For normalized vectors, equivalent
 *       to cosine similarity. Best for pre-normalized embeddings.</li>
 *   <li><b>MANHATTAN</b> - More robust to outliers than Euclidean. Uses sum of
 *       absolute differences instead of squared differences.</li>
 * </ul>
 */
public enum SimilarityAlgorithm {

    /**
     * Cosine similarity - measures the cosine of the angle between vectors.
     * Range: [-1, 1] for general vectors, [0, 1] for non-negative vectors.
     * Best for: Text embeddings, semantic similarity.
     */
    COSINE(CosineSimilarity.INSTANCE),

    /**
     * Euclidean similarity - based on Euclidean (L2) distance.
     * Converted to similarity using: 1 / (1 + distance).
     * Best for: When vector magnitude matters.
     */
    EUCLIDEAN(EuclideanSimilarity.INSTANCE),

    /**
     * Dot product similarity - raw inner product of vectors.
     * Normalized to [0, 1] using sigmoid transformation.
     * Best for: Pre-normalized vectors, maximum performance.
     */
    DOT_PRODUCT(DotProductSimilarity.INSTANCE),

    /**
     * Manhattan similarity - based on Manhattan (L1) distance.
     * Converted to similarity using: 1 / (1 + distance).
     * Best for: Sparse vectors, outlier resistance.
     */
    MANHATTAN(ManhattanSimilarity.INSTANCE);

    private final SimilarityEngine engine;

    SimilarityAlgorithm(SimilarityEngine engine) {
        this.engine = engine;
    }

    /**
     * Returns the similarity engine instance for this algorithm.
     *
     * @return The SimilarityEngine implementation
     */
    public SimilarityEngine getEngine() {
        return engine;
    }

    /**
     * Computes the similarity between two vectors using this algorithm.
     *
     * @param vector1 The first vector
     * @param vector2 The second vector
     * @return The similarity score between 0.0 and 1.0
     */
    public double compute(float[] vector1, float[] vector2) {
        return engine.similarity(vector1, vector2);
    }

    /**
     * Returns the default similarity algorithm (COSINE).
     *
     * @return The COSINE similarity algorithm
     */
    public static SimilarityAlgorithm getDefault() {
        return COSINE;
    }
}
package io.github.jamalianpour.semanticcache.core.similarity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Similarity Algorithm Tests")
class SimilarityAlgorithmTest {

    @Test
    @DisplayName("Should have COSINE as default algorithm")
    void shouldHaveCosineAsDefault() {
        assertEquals(SimilarityAlgorithm.COSINE, SimilarityAlgorithm.getDefault());
    }

    @ParameterizedTest
    @EnumSource(SimilarityAlgorithm.class)
    @DisplayName("Each algorithm should have a non-null engine")
    void eachAlgorithmShouldHaveEngine(SimilarityAlgorithm algorithm) {
        assertNotNull(algorithm.getEngine());
    }

    @ParameterizedTest
    @EnumSource(SimilarityAlgorithm.class)
    @DisplayName("Each algorithm should compute similarity for identical vectors")
    void eachAlgorithmShouldComputeForIdenticalVectors(SimilarityAlgorithm algorithm) {
        float[] vector = {1.0f, 2.0f, 3.0f};

        double result = algorithm.compute(vector, vector);

        // All algorithms should return high similarity for identical vectors
        assertTrue(result >= 0.99,
            () -> algorithm.name() + " should return high similarity for identical vectors, got: " + result);
    }

    @Test
    @DisplayName("COSINE should use CosineSimilarity engine")
    void cosineShouldUseCosineSimilarityEngine() {
        assertEquals(CosineSimilarity.INSTANCE, SimilarityAlgorithm.COSINE.getEngine());
    }

    @Test
    @DisplayName("EUCLIDEAN should use EuclideanSimilarity engine")
    void euclideanShouldUseEuclideanSimilarityEngine() {
        assertEquals(EuclideanSimilarity.INSTANCE, SimilarityAlgorithm.EUCLIDEAN.getEngine());
    }

    @Test
    @DisplayName("DOT_PRODUCT should use DotProductSimilarity engine")
    void dotProductShouldUseDotProductSimilarityEngine() {
        assertEquals(DotProductSimilarity.INSTANCE, SimilarityAlgorithm.DOT_PRODUCT.getEngine());
    }

    @Test
    @DisplayName("MANHATTAN should use ManhattanSimilarity engine")
    void manhattanShouldUseManhattanSimilarityEngine() {
        assertEquals(ManhattanSimilarity.INSTANCE, SimilarityAlgorithm.MANHATTAN.getEngine());
    }

    @Test
    @DisplayName("compute() should delegate to engine")
    void computeShouldDelegateToEngine() {
        float[] vector1 = {1.0f, 0.0f};
        float[] vector2 = {0.0f, 1.0f};

        double algorithmResult = SimilarityAlgorithm.COSINE.compute(vector1, vector2);
        double engineResult = SimilarityAlgorithm.COSINE.getEngine().similarity(vector1, vector2);

        assertEquals(engineResult, algorithmResult);
    }

    @Test
    @DisplayName("Should have exactly four algorithms")
    void shouldHaveFourAlgorithms() {
        assertEquals(4, SimilarityAlgorithm.values().length);
    }
}

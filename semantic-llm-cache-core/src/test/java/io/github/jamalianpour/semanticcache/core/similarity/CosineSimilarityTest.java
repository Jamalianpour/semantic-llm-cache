package io.github.jamalianpour.semanticcache.core.similarity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Cosine Similarity Tests")
class CosineSimilarityTest {

    private final CosineSimilarity similarity = CosineSimilarity.INSTANCE;

    @Test
    @DisplayName("Should return 1.0 for identical vectors")
    void shouldReturnOneForIdenticalVectors() {
        float[] vector = {1.0f, 2.0f, 3.0f};

        double result = similarity.similarity(vector, vector);

        assertEquals(1.0, result, 0.0001);
    }

    @Test
    @DisplayName("Should return 0.0 for orthogonal vectors")
    void shouldReturnZeroForOrthogonalVectors() {
        float[] vector1 = {1.0f, 0.0f};
        float[] vector2 = {0.0f, 1.0f};

        double result = similarity.similarity(vector1, vector2);

        assertEquals(0.0, result, 0.0001);
    }

    @Test
    @DisplayName("Should return -1.0 for opposite vectors")
    void shouldReturnNegativeOneForOppositeVectors() {
        float[] vector1 = {1.0f, 0.0f};
        float[] vector2 = {-1.0f, 0.0f};

        double result = similarity.similarity(vector1, vector2);

        assertEquals(-1.0, result, 0.0001);
    }

    @Test
    @DisplayName("Should handle normalized vectors correctly")
    void shouldHandleNormalizedVectors() {
        float[] vector1 = {0.6f, 0.8f};
        float[] vector2 = {0.8f, 0.6f};

        double result = similarity.similarity(vector1, vector2);

        // cos(angle) = 0.6*0.8 + 0.8*0.6 = 0.96
        assertEquals(0.96, result, 0.0001);
    }

    @Test
    @DisplayName("Should return 0.0 for zero vectors")
    void shouldReturnZeroForZeroVectors() {
        float[] vector1 = {0.0f, 0.0f, 0.0f};
        float[] vector2 = {1.0f, 2.0f, 3.0f};

        double result = similarity.similarity(vector1, vector2);

        assertEquals(0.0, result, 0.0001);
    }

    @Test
    @DisplayName("Should throw exception for different dimension vectors")
    void shouldThrowExceptionForDifferentDimensions() {
        float[] vector1 = {1.0f, 2.0f};
        float[] vector2 = {1.0f, 2.0f, 3.0f};

        assertThrows(IllegalArgumentException.class,
            () -> similarity.similarity(vector1, vector2));
    }

    @Test
    @DisplayName("Should handle high dimensional vectors")
    void shouldHandleHighDimensionalVectors() {
        int dimensions = 1536; // OpenAI embedding dimension
        float[] vector1 = new float[dimensions];
        float[] vector2 = new float[dimensions];

        for (int i = 0; i < dimensions; i++) {
            vector1[i] = (float) Math.random();
            vector2[i] = vector1[i]; // Same vector
        }

        double result = similarity.similarity(vector1, vector2);

        assertEquals(1.0, result, 0.0001);
    }

    @Test
    @DisplayName("Should return correct name")
    void shouldReturnCorrectName() {
        assertEquals("cosine", similarity.getName());
    }

    @Test
    @DisplayName("Should be commutative")
    void shouldBeCommutative() {
        float[] vector1 = {1.0f, 2.0f, 3.0f};
        float[] vector2 = {4.0f, 5.0f, 6.0f};

        double result1 = similarity.similarity(vector1, vector2);
        double result2 = similarity.similarity(vector2, vector1);

        assertEquals(result1, result2, 0.0001);
    }
}

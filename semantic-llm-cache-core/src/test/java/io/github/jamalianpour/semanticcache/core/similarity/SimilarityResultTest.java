package io.github.jamalianpour.semanticcache.core.similarity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Similarity Result Tests")
class SimilarityResultTest {

    @Test
    @DisplayName("Should create SimilarityResult with all fields")
    void shouldCreateWithAllFields() {
        Map<String, String> metadata = Map.of("key", "value");

        SimilarityResult result = new SimilarityResult(
            "id-1",
            "test query",
            "test response",
            0.95,
            metadata
        );

        assertEquals("id-1", result.id());
        assertEquals("test query", result.query());
        assertEquals("test response", result.response());
        assertEquals(0.95, result.similarity());
        assertEquals(metadata, result.metadata());
    }

    @Test
    @DisplayName("Should meet threshold when similarity is equal")
    void shouldMeetThresholdWhenEqual() {
        SimilarityResult result = new SimilarityResult("id", "q", "r", 0.92, Map.of());

        assertTrue(result.meetsThreshold(0.92));
    }

    @Test
    @DisplayName("Should meet threshold when similarity is greater")
    void shouldMeetThresholdWhenGreater() {
        SimilarityResult result = new SimilarityResult("id", "q", "r", 0.95, Map.of());

        assertTrue(result.meetsThreshold(0.92));
    }

    @Test
    @DisplayName("Should not meet threshold when similarity is less")
    void shouldNotMeetThresholdWhenLess() {
        SimilarityResult result = new SimilarityResult("id", "q", "r", 0.85, Map.of());

        assertFalse(result.meetsThreshold(0.92));
    }

    @Test
    @DisplayName("Should meet zero threshold")
    void shouldMeetZeroThreshold() {
        SimilarityResult result = new SimilarityResult("id", "q", "r", 0.01, Map.of());

        assertTrue(result.meetsThreshold(0.0));
    }

    @Test
    @DisplayName("Should handle 1.0 threshold with exact match")
    void shouldHandleOneThresholdWithExactMatch() {
        SimilarityResult result = new SimilarityResult("id", "q", "r", 1.0, Map.of());

        assertTrue(result.meetsThreshold(1.0));
    }
}

package io.github.jamalianpour.semanticcache.core.similarity;

import java.util.Map;

/**
 * Result of a similarity search.
 */
public record SimilarityResult(
        String id,
        String query,
        String response,
        double similarity,
        Map<String, String> metadata
) {
    /**
     * Checks if this result meets the specified similarity threshold.
     *
     * @param threshold The minimum similarity score required
     * @return true if the similarity score is at or above the threshold
     */
    public boolean meetsThreshold(double threshold) {
        return similarity >= threshold;
    }
}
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
    public boolean meetsThreshold(double threshold) {
        return similarity >= threshold;
    }
}
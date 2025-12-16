package io.github.jamalianpour.semanticcache.core;

import java.time.Instant;
import java.util.Map;

/**
 * Result of a cache lookup containing the matched entry and similarity score.
 */
public record CacheHit(
        String originalQuery,
        String matchedQuery,
        String response,
        double similarity,
        Instant cachedAt,
        Map<String, String> metadata
) {
    public static CacheHit from(String originalQuery, CacheEntry entry, double similarity) {
        return new CacheHit(
                originalQuery,
                entry.query(),
                entry.response(),
                similarity,
                entry.createdAt(),
                entry.metadata()
        );
    }

    public boolean isExactMatch() {
        return similarity >= 0.9999;
    }
}

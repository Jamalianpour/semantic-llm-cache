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
    /**
     * Creates a CacheHit from a CacheEntry and similarity score.
     *
     * @param originalQuery The original query that was searched for
     * @param entry The matched cache entry
     * @param similarity The similarity score between the query and the matched entry
     * @return A new CacheHit instance
     */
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

    /**
     * Checks if this cache hit represents an exact match (similarity >= 0.9999).
     *
     * @return true if this is an exact match, false otherwise
     */
    public boolean isExactMatch() {
        return similarity >= 0.9999;
    }
}

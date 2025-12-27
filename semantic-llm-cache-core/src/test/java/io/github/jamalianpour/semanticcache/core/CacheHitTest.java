package io.github.jamalianpour.semanticcache.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Cache Hit Tests")
class CacheHitTest {

    @Test
    @DisplayName("Should create CacheHit with all fields")
    void shouldCreateWithAllFields() {
        Instant cachedAt = Instant.now();
        Map<String, String> metadata = Map.of("key", "value");

        CacheHit hit = new CacheHit(
            "original query",
            "matched query",
            "response",
            0.95,
            cachedAt,
            metadata
        );

        assertEquals("original query", hit.originalQuery());
        assertEquals("matched query", hit.matchedQuery());
        assertEquals("response", hit.response());
        assertEquals(0.95, hit.similarity());
        assertEquals(cachedAt, hit.cachedAt());
        assertEquals(metadata, hit.metadata());
    }

    @Test
    @DisplayName("Should detect exact match when similarity is 1.0")
    void shouldDetectExactMatchWhenSimilarityIsOne() {
        CacheHit hit = new CacheHit(
            "query", "query", "response", 1.0, Instant.now(), Map.of()
        );

        assertTrue(hit.isExactMatch());
    }

    @Test
    @DisplayName("Should detect exact match when similarity is >= 0.9999")
    void shouldDetectExactMatchWhenSimilarityIsVeryHigh() {
        CacheHit hit = new CacheHit(
            "query", "query", "response", 0.9999, Instant.now(), Map.of()
        );

        assertTrue(hit.isExactMatch());
    }

    @Test
    @DisplayName("Should not detect exact match when similarity is below threshold")
    void shouldNotDetectExactMatchWhenSimilarityIsBelowThreshold() {
        CacheHit hit = new CacheHit(
            "query", "similar query", "response", 0.95, Instant.now(), Map.of()
        );

        assertFalse(hit.isExactMatch());
    }

    @Test
    @DisplayName("Should create from CacheEntry")
    void shouldCreateFromCacheEntry() {
        CacheEntry entry = CacheEntry.builder()
            .id("entry-1")
            .query("cached query")
            .response("cached response")
            .metadata(Map.of("meta", "data"))
            .build();

        CacheHit hit = CacheHit.from("original query", entry, 0.92);

        assertEquals("original query", hit.originalQuery());
        assertEquals("cached query", hit.matchedQuery());
        assertEquals("cached response", hit.response());
        assertEquals(0.92, hit.similarity());
        assertEquals(entry.createdAt(), hit.cachedAt());
        assertEquals(entry.metadata(), hit.metadata());
    }

    @Test
    @DisplayName("Should implement equals correctly")
    void shouldImplementEquals() {
        Instant now = Instant.now();
        Map<String, String> metadata = Map.of("key", "value");

        CacheHit hit1 = new CacheHit("q", "m", "r", 0.9, now, metadata);
        CacheHit hit2 = new CacheHit("q", "m", "r", 0.9, now, metadata);

        assertEquals(hit1, hit2);
    }

    @Test
    @DisplayName("Should implement hashCode correctly")
    void shouldImplementHashCode() {
        Instant now = Instant.now();
        Map<String, String> metadata = Map.of("key", "value");

        CacheHit hit1 = new CacheHit("q", "m", "r", 0.9, now, metadata);
        CacheHit hit2 = new CacheHit("q", "m", "r", 0.9, now, metadata);

        assertEquals(hit1.hashCode(), hit2.hashCode());
    }
}

package io.github.jamalianpour.semanticcache.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Cache Entry Tests")
class CacheEntryTest {

    @Test
    @DisplayName("Should create entry with builder")
    void shouldCreateEntryWithBuilder() {
        float[] embedding = {1.0f, 2.0f, 3.0f};
        Instant now = Instant.now();
        Instant expires = now.plus(1, ChronoUnit.HOURS);

        CacheEntry entry = CacheEntry.builder()
            .id("entry-1")
            .query("test query")
            .response("test response")
            .embedding(embedding)
            .namespace("test-ns")
            .context(Map.of("key", "value"))
            .metadata(Map.of("meta", "data"))
            .createdAt(now)
            .expiresAt(expires)
            .build();

        assertEquals("entry-1", entry.id());
        assertEquals("test query", entry.query());
        assertEquals("test response", entry.response());
        assertArrayEquals(embedding, entry.embedding());
        assertEquals("test-ns", entry.namespace());
        assertEquals(Map.of("key", "value"), entry.context());
        assertEquals(Map.of("meta", "data"), entry.metadata());
        assertEquals(now, entry.createdAt());
        assertEquals(expires, entry.expiresAt());
    }

    @Test
    @DisplayName("Should throw exception for null id")
    void shouldThrowExceptionForNullId() {
        assertThrows(NullPointerException.class, () ->
            CacheEntry.builder()
                .query("query")
                .response("response")
                .build()
        );
    }

    @Test
    @DisplayName("Should throw exception for null query")
    void shouldThrowExceptionForNullQuery() {
        assertThrows(NullPointerException.class, () ->
            CacheEntry.builder()
                .id("id")
                .response("response")
                .build()
        );
    }

    @Test
    @DisplayName("Should throw exception for null response")
    void shouldThrowExceptionForNullResponse() {
        assertThrows(NullPointerException.class, () ->
            CacheEntry.builder()
                .id("id")
                .query("query")
                .build()
        );
    }

    @Test
    @DisplayName("Should use default namespace")
    void shouldUseDefaultNamespace() {
        CacheEntry entry = CacheEntry.builder()
            .id("id")
            .query("query")
            .response("response")
            .build();

        assertEquals("default", entry.namespace());
    }

    @Test
    @DisplayName("Should handle null context as empty map")
    void shouldHandleNullContextAsEmptyMap() {
        CacheEntry entry = CacheEntry.builder()
            .id("id")
            .query("query")
            .response("response")
            .context(null)
            .build();

        assertNotNull(entry.context());
        assertTrue(entry.context().isEmpty());
    }

    @Test
    @DisplayName("Should handle null metadata as empty map")
    void shouldHandleNullMetadataAsEmptyMap() {
        CacheEntry entry = CacheEntry.builder()
            .id("id")
            .query("query")
            .response("response")
            .metadata(null)
            .build();

        assertNotNull(entry.metadata());
        assertTrue(entry.metadata().isEmpty());
    }

    @Test
    @DisplayName("Should set createdAt to now if null")
    void shouldSetCreatedAtToNowIfNull() {
        Instant before = Instant.now();

        CacheEntry entry = CacheEntry.builder()
            .id("id")
            .query("query")
            .response("response")
            .createdAt(null)
            .build();

        Instant after = Instant.now();

        assertNotNull(entry.createdAt());
        assertFalse(entry.createdAt().isBefore(before));
        assertFalse(entry.createdAt().isAfter(after));
    }

    @Test
    @DisplayName("Should detect expired entry")
    void shouldDetectExpiredEntry() {
        CacheEntry entry = CacheEntry.builder()
            .id("id")
            .query("query")
            .response("response")
            .expiresAt(Instant.now().minus(1, ChronoUnit.HOURS))
            .build();

        assertTrue(entry.isExpired());
    }

    @Test
    @DisplayName("Should detect non-expired entry")
    void shouldDetectNonExpiredEntry() {
        CacheEntry entry = CacheEntry.builder()
            .id("id")
            .query("query")
            .response("response")
            .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
            .build();

        assertFalse(entry.isExpired());
    }

    @Test
    @DisplayName("Should not be expired when expiresAt is null")
    void shouldNotBeExpiredWhenExpiresAtIsNull() {
        CacheEntry entry = CacheEntry.builder()
            .id("id")
            .query("query")
            .response("response")
            .expiresAt(null)
            .build();

        assertFalse(entry.isExpired());
    }

    @Test
    @DisplayName("Context should be immutable")
    void contextShouldBeImmutable() {
        CacheEntry entry = CacheEntry.builder()
            .id("id")
            .query("query")
            .response("response")
            .context(Map.of("key", "value"))
            .build();

        assertThrows(UnsupportedOperationException.class, () ->
            entry.context().put("newKey", "newValue")
        );
    }

    @Test
    @DisplayName("Metadata should be immutable")
    void metadataShouldBeImmutable() {
        CacheEntry entry = CacheEntry.builder()
            .id("id")
            .query("query")
            .response("response")
            .metadata(Map.of("key", "value"))
            .build();

        assertThrows(UnsupportedOperationException.class, () ->
            entry.metadata().put("newKey", "newValue")
        );
    }
}

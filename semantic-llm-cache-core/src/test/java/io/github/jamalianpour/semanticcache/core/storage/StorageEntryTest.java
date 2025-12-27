package io.github.jamalianpour.semanticcache.core.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Storage Entry Tests")
class StorageEntryTest {

    @Test
    @DisplayName("Should create entry with builder")
    void shouldCreateEntryWithBuilder() {
        float[] vector = {1.0f, 2.0f, 3.0f};
        Instant now = Instant.now();
        Instant expires = now.plus(1, ChronoUnit.HOURS);

        StorageEntry entry = StorageEntry.builder()
            .id("entry-1")
            .query("test query")
            .response("test response")
            .vector(vector)
            .namespace("test-ns")
            .contextHash("hash-123")
            .metadata(Map.of("key", "value"))
            .createdAt(now)
            .expiresAt(expires)
            .build();

        assertEquals("entry-1", entry.id());
        assertEquals("test query", entry.query());
        assertEquals("test response", entry.response());
        assertArrayEquals(vector, entry.vector());
        assertEquals("test-ns", entry.namespace());
        assertEquals("hash-123", entry.contextHash());
        assertEquals(Map.of("key", "value"), entry.metadata());
        assertEquals(now, entry.createdAt());
        assertEquals(expires, entry.expiresAt());
    }

    @Test
    @DisplayName("Should throw exception for null id")
    void shouldThrowExceptionForNullId() {
        assertThrows(NullPointerException.class, () ->
            StorageEntry.builder()
                .vector(new float[]{1.0f})
                .build()
        );
    }

    @Test
    @DisplayName("Should throw exception for null vector")
    void shouldThrowExceptionForNullVector() {
        assertThrows(NullPointerException.class, () ->
            StorageEntry.builder()
                .id("id")
                .build()
        );
    }

    @Test
    @DisplayName("Should use default namespace")
    void shouldUseDefaultNamespace() {
        StorageEntry entry = StorageEntry.builder()
            .id("id")
            .vector(new float[]{1.0f})
            .build();

        assertEquals("default", entry.namespace());
    }

    @Test
    @DisplayName("Should use empty string as default contextHash")
    void shouldUseEmptyContextHashByDefault() {
        StorageEntry entry = StorageEntry.builder()
            .id("id")
            .vector(new float[]{1.0f})
            .build();

        assertEquals("", entry.contextHash());
    }

    @Test
    @DisplayName("Should handle null metadata as empty map")
    void shouldHandleNullMetadataAsEmptyMap() {
        StorageEntry entry = StorageEntry.builder()
            .id("id")
            .vector(new float[]{1.0f})
            .metadata(null)
            .build();

        assertNotNull(entry.metadata());
        assertTrue(entry.metadata().isEmpty());
    }

    @Test
    @DisplayName("Should set default createdAt")
    void shouldSetDefaultCreatedAt() {
        Instant before = Instant.now();

        StorageEntry entry = StorageEntry.builder()
            .id("id")
            .vector(new float[]{1.0f})
            .build();

        Instant after = Instant.now();

        assertNotNull(entry.createdAt());
        assertFalse(entry.createdAt().isBefore(before));
        assertFalse(entry.createdAt().isAfter(after));
    }

    @Test
    @DisplayName("Metadata should be immutable")
    void metadataShouldBeImmutable() {
        StorageEntry entry = StorageEntry.builder()
            .id("id")
            .vector(new float[]{1.0f})
            .metadata(Map.of("key", "value"))
            .build();

        assertThrows(UnsupportedOperationException.class, () ->
            entry.metadata().put("newKey", "newValue")
        );
    }

    @Test
    @DisplayName("Should allow null query and response")
    void shouldAllowNullQueryAndResponse() {
        StorageEntry entry = StorageEntry.builder()
            .id("id")
            .vector(new float[]{1.0f})
            .query(null)
            .response(null)
            .build();

        assertNull(entry.query());
        assertNull(entry.response());
    }
}

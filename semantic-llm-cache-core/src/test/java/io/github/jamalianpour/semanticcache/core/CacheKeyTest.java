package io.github.jamalianpour.semanticcache.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Cache Key Tests")
class CacheKeyTest {

    @Test
    @DisplayName("Should create simple key with query only")
    void shouldCreateSimpleKey() {
        CacheKey key = CacheKey.of("test query");

        assertEquals("test query", key.query());
        assertTrue(key.context().isEmpty());
    }

    @Test
    @DisplayName("Should create key with context using builder")
    void shouldCreateKeyWithContext() {
        Map<String, String> context = Map.of("userId", "123", "tenant", "acme");

        CacheKey key = CacheKey.builder("test query")
            .context(context)
            .build();

        assertEquals("test query", key.query());
        assertEquals(context, key.context());
    }

    @Test
    @DisplayName("Should create key with single context entry using builder")
    void shouldCreateKeyWithSingleContextEntry() {
        CacheKey key = CacheKey.builder("test query")
            .context("userId", "123")
            .build();

        assertEquals("test query", key.query());
        assertEquals(Map.of("userId", "123"), key.context());
    }

    @Test
    @DisplayName("Should throw exception for null query")
    void shouldThrowExceptionForNullQuery() {
        assertThrows(NullPointerException.class, () -> CacheKey.of(null));
    }

    @Test
    @DisplayName("Should handle null context as empty map")
    void shouldHandleNullContextAsEmptyMap() {
        CacheKey key = new CacheKey("query", null);

        assertNotNull(key.context());
        assertTrue(key.context().isEmpty());
    }

    @Test
    @DisplayName("Should return empty contextHash for empty context")
    void shouldReturnEmptyContextHashForEmptyContext() {
        CacheKey key = CacheKey.of("query");

        assertEquals("", key.contextHash());
    }

    @Test
    @DisplayName("Should return non-empty contextHash for non-empty context")
    void shouldReturnNonEmptyContextHashForNonEmptyContext() {
        CacheKey key = CacheKey.builder("query")
            .context("key", "value")
            .build();

        assertFalse(key.contextHash().isEmpty());
    }

    @Test
    @DisplayName("Same context should produce same hash")
    void sameContextShouldProduceSameHash() {
        CacheKey key1 = CacheKey.builder("query1")
            .context("userId", "123")
            .build();

        CacheKey key2 = CacheKey.builder("query2")
            .context("userId", "123")
            .build();

        assertEquals(key1.contextHash(), key2.contextHash());
    }

    @Test
    @DisplayName("Different context should produce different hash")
    void differentContextShouldProduceDifferentHash() {
        CacheKey key1 = CacheKey.builder("query")
            .context("userId", "123")
            .build();

        CacheKey key2 = CacheKey.builder("query")
            .context("userId", "456")
            .build();

        assertNotEquals(key1.contextHash(), key2.contextHash());
    }

    @Test
    @DisplayName("Context should be immutable")
    void contextShouldBeImmutable() {
        CacheKey key = CacheKey.builder("query")
            .context("key", "value")
            .build();

        assertThrows(UnsupportedOperationException.class, () ->
            key.context().put("newKey", "newValue")
        );
    }

    @Test
    @DisplayName("Should implement equals and hashCode correctly")
    void shouldImplementEqualsAndHashCode() {
        CacheKey key1 = CacheKey.builder("query")
            .context("key", "value")
            .build();

        CacheKey key2 = CacheKey.builder("query")
            .context("key", "value")
            .build();

        assertEquals(key1, key2);
        assertEquals(key1.hashCode(), key2.hashCode());
    }
}

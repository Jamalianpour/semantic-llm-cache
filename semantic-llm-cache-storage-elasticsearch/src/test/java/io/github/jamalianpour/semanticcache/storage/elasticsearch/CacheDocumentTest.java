package io.github.jamalianpour.semanticcache.storage.elasticsearch;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Cache Document Tests")
class CacheDocumentTest {

    @Test
    @DisplayName("Should create document with builder")
    void shouldCreateDocumentWithBuilder() {
        Instant now = Instant.now();
        Instant expires = now.plusSeconds(3600);

        CacheDocument doc = CacheDocument.builder()
            .id("doc-1")
            .query("test query")
            .response("test response")
            .embedding(List.of(1.0f, 2.0f, 3.0f))
            .namespace("test-ns")
            .contextHash("hash-123")
            .metadata(Map.of("key", "value"))
            .createdAt(now)
            .expiresAt(expires)
            .build();

        assertEquals("doc-1", doc.getId());
        assertEquals("test query", doc.getQuery());
        assertEquals("test response", doc.getResponse());
        assertEquals(List.of(1.0f, 2.0f, 3.0f), doc.getEmbedding());
        assertEquals("test-ns", doc.getNamespace());
        assertEquals("hash-123", doc.getContextHash());
        assertEquals(Map.of("key", "value"), doc.getMetadata());
        assertEquals(now, doc.getCreatedAt());
        assertEquals(expires, doc.getExpiresAt());
    }

    @Test
    @DisplayName("Should create empty document with default constructor")
    void shouldCreateEmptyDocumentWithDefaultConstructor() {
        CacheDocument doc = new CacheDocument();

        assertNull(doc.getId());
        assertNull(doc.getQuery());
        assertNull(doc.getResponse());
        assertNull(doc.getEmbedding());
    }

    @Test
    @DisplayName("Should create document with all-args constructor")
    void shouldCreateDocumentWithAllArgsConstructor() {
        Instant now = Instant.now();

        CacheDocument doc = new CacheDocument(
            "id-1", "query", "response",
            List.of(1.0f), "ns", "ctx",
            Map.of("k", "v"), now, null
        );

        assertEquals("id-1", doc.getId());
        assertEquals("query", doc.getQuery());
        assertEquals("response", doc.getResponse());
        assertEquals(List.of(1.0f), doc.getEmbedding());
        assertEquals("ns", doc.getNamespace());
        assertEquals("ctx", doc.getContextHash());
        assertEquals(Map.of("k", "v"), doc.getMetadata());
        assertEquals(now, doc.getCreatedAt());
        assertNull(doc.getExpiresAt());
    }

    @Test
    @DisplayName("Should set and get all properties")
    void shouldSetAndGetAllProperties() {
        CacheDocument doc = new CacheDocument();
        Instant now = Instant.now();

        doc.setId("id");
        doc.setQuery("query");
        doc.setResponse("response");
        doc.setEmbedding(List.of(1.0f, 2.0f));
        doc.setNamespace("ns");
        doc.setContextHash("ctx");
        doc.setMetadata(Map.of("k", "v"));
        doc.setCreatedAt(now);
        doc.setExpiresAt(now.plusSeconds(60));

        assertEquals("id", doc.getId());
        assertEquals("query", doc.getQuery());
        assertEquals("response", doc.getResponse());
        assertEquals(List.of(1.0f, 2.0f), doc.getEmbedding());
        assertEquals("ns", doc.getNamespace());
        assertEquals("ctx", doc.getContextHash());
        assertEquals(Map.of("k", "v"), doc.getMetadata());
        assertEquals(now, doc.getCreatedAt());
        assertEquals(now.plusSeconds(60), doc.getExpiresAt());
    }

    @Test
    @DisplayName("Builder should allow chaining")
    void builderShouldAllowChaining() {
        CacheDocument.Builder builder = CacheDocument.builder();

        assertSame(builder, builder.id("id"));
        assertSame(builder, builder.query("query"));
        assertSame(builder, builder.response("response"));
        assertSame(builder, builder.embedding(List.of(1.0f)));
        assertSame(builder, builder.namespace("ns"));
        assertSame(builder, builder.contextHash("ctx"));
        assertSame(builder, builder.metadata(Map.of()));
        assertSame(builder, builder.createdAt(Instant.now()));
        assertSame(builder, builder.expiresAt(Instant.now()));
    }
}

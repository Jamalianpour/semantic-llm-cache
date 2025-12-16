package io.github.jamalianpour.semanticcache.core;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

/**
 * Represents a cached query-response pair with metadata.
 */
public record CacheEntry(
        String id,
        String query,
        String response,
        float[] embedding,
        String namespace,
        Map<String, String> context,
        Map<String, String> metadata,
        Instant createdAt,
        Instant expiresAt
) {
    public CacheEntry {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(query, "query must not be null");
        Objects.requireNonNull(response, "response must not be null");
        context = context == null ? Map.of() : Map.copyOf(context);
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
        createdAt = createdAt == null ? Instant.now() : createdAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public boolean isExpired() {
        return expiresAt != null && Instant.now().isAfter(expiresAt);
    }

    public static class Builder {
        private String id;
        private String query;
        private String response;
        private float[] embedding;
        private String namespace = "default";
        private Map<String, String> context = Map.of();
        private Map<String, String> metadata = Map.of();
        private Instant createdAt;
        private Instant expiresAt;

        public Builder id(String id) { this.id = id; return this; }
        public Builder query(String query) { this.query = query; return this; }
        public Builder response(String response) { this.response = response; return this; }
        public Builder embedding(float[] embedding) { this.embedding = embedding; return this; }
        public Builder namespace(String namespace) { this.namespace = namespace; return this; }
        public Builder context(Map<String, String> context) { this.context = context; return this; }
        public Builder metadata(Map<String, String> metadata) { this.metadata = metadata; return this; }
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }
        public Builder expiresAt(Instant expiresAt) { this.expiresAt = expiresAt; return this; }

        public CacheEntry build() {
            return new CacheEntry(id, query, response, embedding, namespace, context, metadata, createdAt, expiresAt);
        }
    }
}

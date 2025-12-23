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

    /**
     * Creates a new builder for constructing a CacheEntry.
     *
     * @return A new Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Checks if this cache entry has expired based on its expiration time.
     *
     * @return true if the entry has expired, false otherwise
     */
    public boolean isExpired() {
        return expiresAt != null && Instant.now().isAfter(expiresAt);
    }

    /**
     * Builder class for constructing CacheEntry instances.
     */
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

        /** Sets the unique identifier. @param id The entry ID @return This builder */
        public Builder id(String id) { this.id = id; return this; }
        /** Sets the query text. @param query The query string @return This builder */
        public Builder query(String query) { this.query = query; return this; }
        /** Sets the response text. @param response The response string @return This builder */
        public Builder response(String response) { this.response = response; return this; }
        /** Sets the embedding vector. @param embedding The float array embedding @return This builder */
        public Builder embedding(float[] embedding) { this.embedding = embedding; return this; }
        /** Sets the namespace. @param namespace The namespace identifier @return This builder */
        public Builder namespace(String namespace) { this.namespace = namespace; return this; }
        /** Sets the context map. @param context The context key-value pairs @return This builder */
        public Builder context(Map<String, String> context) { this.context = context; return this; }
        /** Sets the metadata map. @param metadata The metadata key-value pairs @return This builder */
        public Builder metadata(Map<String, String> metadata) { this.metadata = metadata; return this; }
        /** Sets the creation timestamp. @param createdAt The creation instant @return This builder */
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }
        /** Sets the expiration timestamp. @param expiresAt The expiration instant @return This builder */
        public Builder expiresAt(Instant expiresAt) { this.expiresAt = expiresAt; return this; }

        /**
         * Builds a new CacheEntry with the configured values.
         *
         * @return A new CacheEntry instance
         */
        public CacheEntry build() {
            return new CacheEntry(id, query, response, embedding, namespace, context, metadata, createdAt, expiresAt);
        }
    }
}

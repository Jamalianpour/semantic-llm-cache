package io.github.jamalianpour.semanticcache.core.storage;


import java.time.Instant;
import java.util.Map;
import java.util.Objects;

/**
 * Entry stored in vector storage.
 */
public record StorageEntry(
        String id,
        String query,
        String response,
        float[] vector,
        String namespace,
        String contextHash,
        Map<String, String> metadata,
        Instant createdAt,
        Instant expiresAt
) {
    public StorageEntry {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(vector, "vector must not be null");
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }

    /**
     * Creates a new builder for constructing a StorageEntry.
     *
     * @return A new Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder class for constructing StorageEntry instances.
     */
    public static class Builder {
        private String id;
        private String query;
        private String response;
        private float[] vector;
        private String namespace = "default";
        private String contextHash = "";
        private Map<String, String> metadata = Map.of();
        private Instant createdAt = Instant.now();
        private Instant expiresAt;

        /** Sets the unique identifier. @param id The entry ID @return This builder */
        public Builder id(String id) { this.id = id; return this; }
        /** Sets the query text. @param query The query string @return This builder */
        public Builder query(String query) { this.query = query; return this; }
        /** Sets the response text. @param response The response string @return This builder */
        public Builder response(String response) { this.response = response; return this; }
        /** Sets the embedding vector. @param vector The float array vector @return This builder */
        public Builder vector(float[] vector) { this.vector = vector; return this; }
        /** Sets the namespace. @param namespace The namespace identifier @return This builder */
        public Builder namespace(String namespace) { this.namespace = namespace; return this; }
        /** Sets the context hash. @param contextHash The context hash string @return This builder */
        public Builder contextHash(String contextHash) { this.contextHash = contextHash; return this; }
        /** Sets the metadata map. @param metadata The metadata key-value pairs @return This builder */
        public Builder metadata(Map<String, String> metadata) { this.metadata = metadata; return this; }
        /** Sets the creation timestamp. @param createdAt The creation instant @return This builder */
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }
        /** Sets the expiration timestamp. @param expiresAt The expiration instant @return This builder */
        public Builder expiresAt(Instant expiresAt) { this.expiresAt = expiresAt; return this; }

        /**
         * Builds a new StorageEntry with the configured values.
         *
         * @return A new StorageEntry instance
         */
        public StorageEntry build() {
            return new StorageEntry(id, query, response, vector, namespace, contextHash, metadata, createdAt, expiresAt);
        }
    }
}
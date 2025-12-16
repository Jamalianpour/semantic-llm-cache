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

    public static Builder builder() {
        return new Builder();
    }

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

        public Builder id(String id) { this.id = id; return this; }
        public Builder query(String query) { this.query = query; return this; }
        public Builder response(String response) { this.response = response; return this; }
        public Builder vector(float[] vector) { this.vector = vector; return this; }
        public Builder namespace(String namespace) { this.namespace = namespace; return this; }
        public Builder contextHash(String contextHash) { this.contextHash = contextHash; return this; }
        public Builder metadata(Map<String, String> metadata) { this.metadata = metadata; return this; }
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }
        public Builder expiresAt(Instant expiresAt) { this.expiresAt = expiresAt; return this; }

        public StorageEntry build() {
            return new StorageEntry(id, query, response, vector, namespace, contextHash, metadata, createdAt, expiresAt);
        }
    }
}
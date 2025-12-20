package io.github.jamalianpour.semanticcache.storage.elasticsearch;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Document model for Elasticsearch storage.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CacheDocument {

    @JsonProperty("id")
    private String id;

    @JsonProperty("query")
    private String query;

    @JsonProperty("response")
    private String response;

    @JsonProperty("embedding")
    private List<Float> embedding;

    @JsonProperty("namespace")
    private String namespace;

    @JsonProperty("context_hash")
    private String contextHash;

    @JsonProperty("metadata")
    private Map<String, String> metadata;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("expires_at")
    private Instant expiresAt;

    public CacheDocument() {}

    public CacheDocument(
            String id,
            String query,
            String response,
            List<Float> embedding,
            String namespace,
            String contextHash,
            Map<String, String> metadata,
            Instant createdAt,
            Instant expiresAt) {
        this.id = id;
        this.query = query;
        this.response = response;
        this.embedding = embedding;
        this.namespace = namespace;
        this.contextHash = contextHash;
        this.metadata = metadata;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    // Getters and Setters

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }

    public String getResponse() { return response; }
    public void setResponse(String response) { this.response = response; }

    public List<Float> getEmbedding() { return embedding; }
    public void setEmbedding(List<Float> embedding) { this.embedding = embedding; }

    public String getNamespace() { return namespace; }
    public void setNamespace(String namespace) { this.namespace = namespace; }

    public String getContextHash() { return contextHash; }
    public void setContextHash(String contextHash) { this.contextHash = contextHash; }

    public Map<String, String> getMetadata() { return metadata; }
    public void setMetadata(Map<String, String> metadata) { this.metadata = metadata; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String id;
        private String query;
        private String response;
        private List<Float> embedding;
        private String namespace;
        private String contextHash;
        private Map<String, String> metadata;
        private Instant createdAt;
        private Instant expiresAt;

        public Builder id(String id) { this.id = id; return this; }
        public Builder query(String query) { this.query = query; return this; }
        public Builder response(String response) { this.response = response; return this; }
        public Builder embedding(List<Float> embedding) { this.embedding = embedding; return this; }
        public Builder namespace(String namespace) { this.namespace = namespace; return this; }
        public Builder contextHash(String contextHash) { this.contextHash = contextHash; return this; }
        public Builder metadata(Map<String, String> metadata) { this.metadata = metadata; return this; }
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }
        public Builder expiresAt(Instant expiresAt) { this.expiresAt = expiresAt; return this; }

        public CacheDocument build() {
            return new CacheDocument(id, query, response, embedding, namespace,
                    contextHash, metadata, createdAt, expiresAt);
        }
    }
}
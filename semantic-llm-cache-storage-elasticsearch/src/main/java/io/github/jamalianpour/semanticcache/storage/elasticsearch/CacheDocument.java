package io.github.jamalianpour.semanticcache.storage.elasticsearch;

import com.fasterxml.jackson.annotation.JsonFormat;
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
    @JsonFormat(shape = JsonFormat.Shape.NUMBER, without = JsonFormat.Feature.WRITE_DATE_TIMESTAMPS_AS_NANOSECONDS)
    private Instant createdAt;

    @JsonProperty("expires_at")
    @JsonFormat(shape = JsonFormat.Shape.NUMBER, without = JsonFormat.Feature.WRITE_DATE_TIMESTAMPS_AS_NANOSECONDS)
    private Instant expiresAt;

    /** Default constructor for Jackson deserialization. */
    public CacheDocument() {}

    /**
     * Creates a new CacheDocument with all fields.
     *
     * @param id the unique identifier
     * @param query the cached query text
     * @param response the cached response text
     * @param embedding the embedding vector
     * @param namespace the namespace for organization
     * @param contextHash the hash of the context
     * @param metadata additional metadata
     * @param createdAt the creation timestamp
     * @param expiresAt the expiration timestamp
     */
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

    /**
     * Gets the document ID.
     * @return the document ID
     */
    public String getId() { return id; }

    /**
     * Sets the document ID.
     * @param id the document ID to set
     */
    public void setId(String id) { this.id = id; }

    /**
     * Gets the query text.
     * @return the query text
     */
    public String getQuery() { return query; }

    /**
     * Sets the query text.
     * @param query the query text to set
     */
    public void setQuery(String query) { this.query = query; }

    /**
     * Gets the response text.
     * @return the response text
     */
    public String getResponse() { return response; }

    /**
     * Sets the response text.
     * @param response the response text to set
     */
    public void setResponse(String response) { this.response = response; }

    /**
     * Gets the embedding vector.
     * @return the embedding vector
     */
    public List<Float> getEmbedding() { return embedding; }

    /**
     * Sets the embedding vector.
     * @param embedding the embedding vector to set
     */
    public void setEmbedding(List<Float> embedding) { this.embedding = embedding; }

    /**
     * Gets the namespace.
     * @return the namespace
     */
    public String getNamespace() { return namespace; }

    /**
     * Sets the namespace.
     * @param namespace the namespace to set
     */
    public void setNamespace(String namespace) { this.namespace = namespace; }

    /**
     * Gets the context hash.
     * @return the context hash
     */
    public String getContextHash() { return contextHash; }

    /**
     * Sets the context hash.
     * @param contextHash the context hash to set
     */
    public void setContextHash(String contextHash) { this.contextHash = contextHash; }

    /**
     * Gets the metadata map.
     * @return the metadata map
     */
    public Map<String, String> getMetadata() { return metadata; }

    /**
     * Sets the metadata.
     * @param metadata the metadata to set
     */
    public void setMetadata(Map<String, String> metadata) { this.metadata = metadata; }

    /**
     * Gets the creation timestamp.
     * @return the creation timestamp
     */
    public Instant getCreatedAt() { return createdAt; }

    /**
     * Sets the creation timestamp.
     * @param createdAt the creation timestamp to set
     */
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    /**
     * Gets the expiration timestamp.
     * @return the expiration timestamp
     */
    public Instant getExpiresAt() { return expiresAt; }

    /**
     * Sets the expiration timestamp.
     * @param expiresAt the expiration timestamp to set
     */
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }

    /**
     * Creates a new builder for constructing CacheDocument.
     *
     * @return A new Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder class for constructing CacheDocument instances.
     */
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

        /** Creates a new Builder instance. */
        public Builder() {}

        /**
         * Sets the document ID.
         * @param id the document ID
         * @return this builder
         */
        public Builder id(String id) { this.id = id; return this; }

        /**
         * Sets the query text.
         * @param query the query string
         * @return this builder
         */
        public Builder query(String query) { this.query = query; return this; }

        /**
         * Sets the response text.
         * @param response the response string
         * @return this builder
         */
        public Builder response(String response) { this.response = response; return this; }

        /**
         * Sets the embedding vector.
         * @param embedding the embedding list
         * @return this builder
         */
        public Builder embedding(List<Float> embedding) { this.embedding = embedding; return this; }

        /**
         * Sets the namespace.
         * @param namespace the namespace
         * @return this builder
         */
        public Builder namespace(String namespace) { this.namespace = namespace; return this; }

        /**
         * Sets the context hash.
         * @param contextHash the context hash
         * @return this builder
         */
        public Builder contextHash(String contextHash) { this.contextHash = contextHash; return this; }

        /**
         * Sets the metadata.
         * @param metadata the metadata map
         * @return this builder
         */
        public Builder metadata(Map<String, String> metadata) { this.metadata = metadata; return this; }

        /**
         * Sets the creation timestamp.
         * @param createdAt the creation instant
         * @return this builder
         */
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }

        /**
         * Sets the expiration timestamp.
         * @param expiresAt the expiration instant
         * @return this builder
         */
        public Builder expiresAt(Instant expiresAt) { this.expiresAt = expiresAt; return this; }

        /**
         * Builds a new CacheDocument with the configured values.
         *
         * @return A new CacheDocument instance
         */
        public CacheDocument build() {
            return new CacheDocument(id, query, response, embedding, namespace,
                    contextHash, metadata, createdAt, expiresAt);
        }
    }
}
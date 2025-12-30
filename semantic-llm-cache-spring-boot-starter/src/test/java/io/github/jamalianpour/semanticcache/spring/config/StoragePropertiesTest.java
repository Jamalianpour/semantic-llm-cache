package io.github.jamalianpour.semanticcache.spring.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Storage Properties Tests")
class StoragePropertiesTest {

    @Test
    @DisplayName("Should have default values")
    void shouldHaveDefaultValues() {
        SemanticCacheProperties.StorageProperties props = new SemanticCacheProperties.StorageProperties();

        assertEquals("memory", props.getType());
        assertEquals(50_000L, props.getMaxEntries());
    }

    @Test
    @DisplayName("Should set storage type")
    void shouldSetStorageType() {
        SemanticCacheProperties.StorageProperties props = new SemanticCacheProperties.StorageProperties();
        props.setType("redis");

        assertEquals("redis", props.getType());
    }

    @Test
    @DisplayName("Should set max entries")
    void shouldSetMaxEntries() {
        SemanticCacheProperties.StorageProperties props = new SemanticCacheProperties.StorageProperties();
        props.setMaxEntries(100_000L);

        assertEquals(100_000L, props.getMaxEntries());
    }

    @Test
    @DisplayName("Should have Redis defaults")
    void shouldHaveRedisDefaults() {
        SemanticCacheProperties.StorageProperties props = new SemanticCacheProperties.StorageProperties();

        assertEquals("redis://localhost:6379", props.getRedisUri());
        assertEquals("semantic-cache", props.getRedisIndexName());
    }

    @Test
    @DisplayName("Should set Redis URI")
    void shouldSetRedisUri() {
        SemanticCacheProperties.StorageProperties props = new SemanticCacheProperties.StorageProperties();
        props.setRedisUri("redis://redis-cluster:6379");

        assertEquals("redis://redis-cluster:6379", props.getRedisUri());
    }

    @Test
    @DisplayName("Should set Redis index name")
    void shouldSetRedisIndexName() {
        SemanticCacheProperties.StorageProperties props = new SemanticCacheProperties.StorageProperties();
        props.setRedisIndexName("custom-cache-index");

        assertEquals("custom-cache-index", props.getRedisIndexName());
    }

    @Test
    @DisplayName("Should have Elasticsearch defaults")
    void shouldHaveElasticsearchDefaults() {
        SemanticCacheProperties.StorageProperties props = new SemanticCacheProperties.StorageProperties();

        assertEquals("http://localhost:9200", props.getElasticsearchUri());
        assertEquals("semantic-cache", props.getElasticsearchIndexName());
        assertNull(props.getElasticsearchUsername());
        assertNull(props.getElasticsearchPassword());
    }

    @Test
    @DisplayName("Should set Elasticsearch URI")
    void shouldSetElasticsearchUri() {
        SemanticCacheProperties.StorageProperties props = new SemanticCacheProperties.StorageProperties();
        props.setElasticsearchUri("https://elasticsearch.example.com:9200");

        assertEquals("https://elasticsearch.example.com:9200", props.getElasticsearchUri());
    }

    @Test
    @DisplayName("Should set Elasticsearch index name")
    void shouldSetElasticsearchIndexName() {
        SemanticCacheProperties.StorageProperties props = new SemanticCacheProperties.StorageProperties();
        props.setElasticsearchIndexName("llm-cache-index");

        assertEquals("llm-cache-index", props.getElasticsearchIndexName());
    }

    @Test
    @DisplayName("Should set Elasticsearch credentials")
    void shouldSetElasticsearchCredentials() {
        SemanticCacheProperties.StorageProperties props = new SemanticCacheProperties.StorageProperties();
        props.setElasticsearchUsername("elastic");
        props.setElasticsearchPassword("secret-password");

        assertEquals("elastic", props.getElasticsearchUsername());
        assertEquals("secret-password", props.getElasticsearchPassword());
    }
}

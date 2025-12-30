package io.github.jamalianpour.semanticcache.spring.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Semantic Cache Properties Tests")
class SemanticCachePropertiesTest {

    @Test
    @DisplayName("Should have default values")
    void shouldHaveDefaultValues() {
        SemanticCacheProperties properties = new SemanticCacheProperties();

        assertTrue(properties.isEnabled());
        assertNotNull(properties.getEmbedding());
        assertNotNull(properties.getStorage());
        assertNotNull(properties.getDefaults());
        assertNotNull(properties.getNamespaces());
        assertNotNull(properties.getCostTracking());
    }

    @Test
    @DisplayName("Should allow disabling cache")
    void shouldAllowDisablingCache() {
        SemanticCacheProperties properties = new SemanticCacheProperties();
        properties.setEnabled(false);

        assertFalse(properties.isEnabled());
    }

    @Test
    @DisplayName("Should set embedding properties")
    void shouldSetEmbeddingProperties() {
        SemanticCacheProperties properties = new SemanticCacheProperties();
        SemanticCacheProperties.EmbeddingProperties embedding = new SemanticCacheProperties.EmbeddingProperties();
        properties.setEmbedding(embedding);

        assertSame(embedding, properties.getEmbedding());
    }

    @Test
    @DisplayName("Should set storage properties")
    void shouldSetStorageProperties() {
        SemanticCacheProperties properties = new SemanticCacheProperties();
        SemanticCacheProperties.StorageProperties storage = new SemanticCacheProperties.StorageProperties();
        properties.setStorage(storage);

        assertSame(storage, properties.getStorage());
    }

    @Test
    @DisplayName("Should set defaults properties")
    void shouldSetDefaultsProperties() {
        SemanticCacheProperties properties = new SemanticCacheProperties();
        SemanticCacheProperties.CacheDefaults defaults = new SemanticCacheProperties.CacheDefaults();
        properties.setDefaults(defaults);

        assertSame(defaults, properties.getDefaults());
    }

    @Test
    @DisplayName("Should set cost tracking properties")
    void shouldSetCostTrackingProperties() {
        SemanticCacheProperties properties = new SemanticCacheProperties();
        SemanticCacheProperties.CostTrackingProperties costTracking = new SemanticCacheProperties.CostTrackingProperties();
        properties.setCostTracking(costTracking);

        assertSame(costTracking, properties.getCostTracking());
    }

    @Test
    @DisplayName("Should manage namespace configurations")
    void shouldManageNamespaceConfigurations() {
        SemanticCacheProperties properties = new SemanticCacheProperties();
        SemanticCacheProperties.NamespaceConfig config = new SemanticCacheProperties.NamespaceConfig();
        config.setSimilarityThreshold(0.85);

        properties.getNamespaces().put("test-namespace", config);

        assertEquals(1, properties.getNamespaces().size());
        assertEquals(0.85, properties.getNamespaces().get("test-namespace").getSimilarityThreshold());
    }
}

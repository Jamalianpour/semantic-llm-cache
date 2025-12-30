package io.github.jamalianpour.semanticcache.spring.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Namespace Config Tests")
class NamespaceConfigTest {

    @Test
    @DisplayName("Should have null defaults")
    void shouldHaveNullDefaults() {
        SemanticCacheProperties.NamespaceConfig config = new SemanticCacheProperties.NamespaceConfig();

        assertNull(config.getSimilarityThreshold());
        assertNull(config.getTtl());
        assertNull(config.getMaxEntries());
    }

    @Test
    @DisplayName("Should set similarity threshold")
    void shouldSetSimilarityThreshold() {
        SemanticCacheProperties.NamespaceConfig config = new SemanticCacheProperties.NamespaceConfig();
        config.setSimilarityThreshold(0.95);

        assertEquals(0.95, config.getSimilarityThreshold());
    }

    @Test
    @DisplayName("Should set TTL")
    void shouldSetTtl() {
        SemanticCacheProperties.NamespaceConfig config = new SemanticCacheProperties.NamespaceConfig();
        config.setTtl(Duration.ofHours(12));

        assertEquals(Duration.ofHours(12), config.getTtl());
    }

    @Test
    @DisplayName("Should set max entries")
    void shouldSetMaxEntries() {
        SemanticCacheProperties.NamespaceConfig config = new SemanticCacheProperties.NamespaceConfig();
        config.setMaxEntries(20_000L);

        assertEquals(20_000L, config.getMaxEntries());
    }

    @Test
    @DisplayName("Should allow partial configuration")
    void shouldAllowPartialConfiguration() {
        SemanticCacheProperties.NamespaceConfig config = new SemanticCacheProperties.NamespaceConfig();
        config.setSimilarityThreshold(0.88);
        // Leave ttl and maxEntries as null

        assertEquals(0.88, config.getSimilarityThreshold());
        assertNull(config.getTtl());
        assertNull(config.getMaxEntries());
    }
}
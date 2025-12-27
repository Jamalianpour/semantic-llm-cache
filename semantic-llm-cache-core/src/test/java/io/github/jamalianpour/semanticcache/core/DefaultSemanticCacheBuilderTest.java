package io.github.jamalianpour.semanticcache.core;

import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;
import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Default Semantic Cache Builder Tests")
class DefaultSemanticCacheBuilderTest {

    @Test
    @DisplayName("Should build cache with required parameters")
    void shouldBuildCacheWithRequiredParameters() {
        EmbeddingProvider embeddingProvider = mock(EmbeddingProvider.class);
        VectorStorage storage = mock(VectorStorage.class);

        SemanticCache cache = SemanticCache.builder()
            .embeddingProvider(embeddingProvider)
            .storage(storage)
            .build();

        assertNotNull(cache);
        assertEquals("default", cache.getNamespace());
    }

    @Test
    @DisplayName("Should build cache with custom namespace")
    void shouldBuildCacheWithCustomNamespace() {
        EmbeddingProvider embeddingProvider = mock(EmbeddingProvider.class);
        VectorStorage storage = mock(VectorStorage.class);

        SemanticCache cache = SemanticCache.builder()
            .embeddingProvider(embeddingProvider)
            .storage(storage)
            .namespace("custom")
            .build();

        assertEquals("custom", cache.getNamespace());
    }

    @Test
    @DisplayName("Should build cache with custom config")
    void shouldBuildCacheWithCustomConfig() {
        EmbeddingProvider embeddingProvider = mock(EmbeddingProvider.class);
        VectorStorage storage = mock(VectorStorage.class);
        CacheConfig config = CacheConfig.builder()
            .similarityThreshold(0.85)
            .build();

        SemanticCache cache = SemanticCache.builder()
            .embeddingProvider(embeddingProvider)
            .storage(storage)
            .config(config)
            .build();

        assertNotNull(cache);
    }

    @Test
    @DisplayName("Should throw exception when embedding provider is null")
    void shouldThrowExceptionWhenEmbeddingProviderIsNull() {
        VectorStorage storage = mock(VectorStorage.class);

        assertThrows(NullPointerException.class, () ->
            SemanticCache.builder()
                .storage(storage)
                .build()
        );
    }

    @Test
    @DisplayName("Should throw exception when storage is null")
    void shouldThrowExceptionWhenStorageIsNull() {
        EmbeddingProvider embeddingProvider = mock(EmbeddingProvider.class);

        assertThrows(NullPointerException.class, () ->
            SemanticCache.builder()
                .embeddingProvider(embeddingProvider)
                .build()
        );
    }

    @Test
    @DisplayName("Should use default config if not specified")
    void shouldUseDefaultConfigIfNotSpecified() {
        EmbeddingProvider embeddingProvider = mock(EmbeddingProvider.class);
        VectorStorage storage = mock(VectorStorage.class);
        when(storage.count(anyString())).thenReturn(0L);

        SemanticCache cache = SemanticCache.builder()
            .embeddingProvider(embeddingProvider)
            .storage(storage)
            .build();

        // The cache should work with default config
        assertNotNull(cache.getStats());
    }

    @Test
    @DisplayName("Builder should be chainable")
    void builderShouldBeChainable() {
        EmbeddingProvider embeddingProvider = mock(EmbeddingProvider.class);
        VectorStorage storage = mock(VectorStorage.class);

        Builder builder = SemanticCache.builder();

        assertSame(builder, builder.embeddingProvider(embeddingProvider));
        assertSame(builder, builder.storage(storage));
        assertSame(builder, builder.namespace("test"));
        assertSame(builder, builder.config(CacheConfig.defaults()));
    }
}

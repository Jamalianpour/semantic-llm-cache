package io.github.jamalianpour.semanticcache.embedding.openai;

import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OpenAI Embedding Factory Tests")
class OpenAiEmbeddingFactoryTest {

    @Test
    @DisplayName("Factory should have private constructor")
    void factoryShouldHavePrivateConstructor() throws Exception {
        var constructor = OpenAiEmbeddingFactory.class.getDeclaredConstructor();
        assertTrue(java.lang.reflect.Modifier.isPrivate(constructor.getModifiers()));
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "OPENAI_API_KEY", matches = ".+")
    @DisplayName("Should create provider with API key when available")
    void shouldCreateProviderWithApiKey() {
        EmbeddingProvider provider = OpenAiEmbeddingFactory.create(System.getenv("OPENAI_API_KEY"));

        assertNotNull(provider);
        assertTrue(provider instanceof OpenAiEmbeddingProvider);
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "OPENAI_API_KEY", matches = ".+")
    @DisplayName("Should create provider with custom config when API available")
    void shouldCreateProviderWithCustomConfig() {
        OpenAiEmbeddingConfig config = OpenAiEmbeddingConfig.builder(System.getenv("OPENAI_API_KEY"))
            .model("text-embedding-3-small")
            .build();

        EmbeddingProvider provider = OpenAiEmbeddingFactory.create(config);

        assertNotNull(provider);
        assertEquals("text-embedding-3-small", provider.getModelName());
    }
}

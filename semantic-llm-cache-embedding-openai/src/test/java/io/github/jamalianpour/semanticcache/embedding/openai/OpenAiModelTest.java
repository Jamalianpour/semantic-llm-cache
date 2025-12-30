package io.github.jamalianpour.semanticcache.embedding.openai;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OpenAI Model Tests")
class OpenAiModelTest {

    @Test
    @DisplayName("Should have exactly three models")
    void shouldHaveThreeModels() {
        assertEquals(3, OpenAiModel.values().length);
    }

    @Test
    @DisplayName("TEXT_EMBEDDING_3_SMALL should have correct properties")
    void textEmbedding3SmallShouldHaveCorrectProperties() {
        OpenAiModel model = OpenAiModel.TEXT_EMBEDDING_3_SMALL;

        assertEquals("text-embedding-3-small", model.getModelName());
        assertEquals(1536, model.getDimensions());
    }

    @Test
    @DisplayName("TEXT_EMBEDDING_3_LARGE should have correct properties")
    void textEmbedding3LargeShouldHaveCorrectProperties() {
        OpenAiModel model = OpenAiModel.TEXT_EMBEDDING_3_LARGE;

        assertEquals("text-embedding-3-large", model.getModelName());
        assertEquals(3072, model.getDimensions());
    }

    @Test
    @DisplayName("TEXT_EMBEDDING_ADA_002 should have correct properties")
    void textEmbeddingAda002ShouldHaveCorrectProperties() {
        OpenAiModel model = OpenAiModel.TEXT_EMBEDDING_ADA_002;

        assertEquals("text-embedding-ada-002", model.getModelName());
        assertEquals(1536, model.getDimensions());
    }

    @ParameterizedTest
    @EnumSource(OpenAiModel.class)
    @DisplayName("Each model should have non-null model name")
    void eachModelShouldHaveNonNullModelName(OpenAiModel model) {
        assertNotNull(model.getModelName());
        assertFalse(model.getModelName().isEmpty());
    }

    @ParameterizedTest
    @EnumSource(OpenAiModel.class)
    @DisplayName("Each model should have positive dimensions")
    void eachModelShouldHavePositiveDimensions(OpenAiModel model) {
        assertTrue(model.getDimensions() > 0);
    }
}

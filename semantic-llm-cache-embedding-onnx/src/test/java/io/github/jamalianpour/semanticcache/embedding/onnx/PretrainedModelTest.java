package io.github.jamalianpour.semanticcache.embedding.onnx;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pretrained Model Tests")
class PretrainedModelTest {

    @Test
    @DisplayName("Should have eleven pretrained models")
    void shouldHaveElevenPretrainedModels() {
        assertEquals(13, PretrainedModel.values().length);
    }

    @ParameterizedTest
    @EnumSource(PretrainedModel.class)
    @DisplayName("Each model should have non-null model name")
    void eachModelShouldHaveNonNullModelName(PretrainedModel model) {
        assertNotNull(model.getModelName());
        assertFalse(model.getModelName().isEmpty());
    }

    @ParameterizedTest
    @EnumSource(PretrainedModel.class)
    @DisplayName("Each model should have positive dimensions")
    void eachModelShouldHavePositiveDimensions(PretrainedModel model) {
        assertTrue(model.getDimensions() > 0);
    }

    @ParameterizedTest
    @EnumSource(PretrainedModel.class)
    @DisplayName("Each model should have positive max sequence length")
    void eachModelShouldHavePositiveMaxSequenceLength(PretrainedModel model) {
        assertTrue(model.getMaxSequenceLength() > 0);
    }

    @ParameterizedTest
    @EnumSource(PretrainedModel.class)
    @DisplayName("Each model should have non-null pooling strategy")
    void eachModelShouldHaveNonNullPoolingStrategy(PretrainedModel model) {
        assertNotNull(model.getPoolingStrategy());
    }

    @Test
    @DisplayName("ALL_MINILM_L6_V2 should have correct properties")
    void allMiniLmL6V2ShouldHaveCorrectProperties() {
        PretrainedModel model = PretrainedModel.ALL_MINILM_L6_V2;

        assertEquals("all-MiniLM-L6-v2", model.getModelName());
        assertEquals(384, model.getDimensions());
        assertEquals(256, model.getMaxSequenceLength());
        assertEquals(OnnxEmbeddingConfig.PoolingStrategy.MEAN, model.getPoolingStrategy());
        assertTrue(model.isNormalizeEmbeddings());
    }

    @Test
    @DisplayName("BGE_SMALL_EN should use CLS pooling")
    void bgeSmallEnShouldUseClsPooling() {
        PretrainedModel model = PretrainedModel.BGE_SMALL_EN;

        assertEquals(OnnxEmbeddingConfig.PoolingStrategy.CLS, model.getPoolingStrategy());
    }

    @Test
    @DisplayName("NOMIC_EMBED_TEXT_V1 should have large sequence length")
    void nomicEmbedTextV1ShouldHaveLargeSequenceLength() {
        PretrainedModel model = PretrainedModel.NOMIC_EMBED_TEXT_V1;

        assertEquals(8192, model.getMaxSequenceLength());
    }

    @Test
    @DisplayName("Model dimensions should be consistent with model size naming")
    void modelDimensionsShouldBeConsistentWithNaming() {
        // Small models should have 384 dimensions
        assertEquals(384, PretrainedModel.ALL_MINILM_L6_V2.getDimensions());
        assertEquals(384, PretrainedModel.BGE_SMALL_EN.getDimensions());
        assertEquals(384, PretrainedModel.E5_SMALL_V2.getDimensions());
        assertEquals(384, PretrainedModel.GTE_SMALL.getDimensions());

        // Base models should have 768 dimensions
        assertEquals(768, PretrainedModel.ALL_MPNET_BASE_V2.getDimensions());
        assertEquals(768, PretrainedModel.BGE_BASE_EN.getDimensions());
        assertEquals(768, PretrainedModel.E5_BASE_V2.getDimensions());
        assertEquals(768, PretrainedModel.GTE_BASE.getDimensions());

        // Large models should have 1024 dimensions
        assertEquals(1024, PretrainedModel.BGE_LARGE_EN.getDimensions());
    }
}

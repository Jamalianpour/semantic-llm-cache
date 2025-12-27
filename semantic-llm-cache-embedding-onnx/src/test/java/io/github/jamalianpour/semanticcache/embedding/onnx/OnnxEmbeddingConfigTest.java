package io.github.jamalianpour.semanticcache.embedding.onnx;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ONNX Embedding Config Tests")
class OnnxEmbeddingConfigTest {

    private final Path modelPath = Path.of("/tmp/model.onnx");
    private final Path tokenizerPath = Path.of("/tmp/tokenizer.json");

    @Test
    @DisplayName("Should create config with builder defaults")
    void shouldCreateConfigWithBuilderDefaults() {
        OnnxEmbeddingConfig config = OnnxEmbeddingConfig.builder(modelPath, tokenizerPath).build();

        assertEquals(modelPath, config.modelPath());
        assertEquals(tokenizerPath, config.tokenizerPath());
        assertEquals("custom-onnx-model", config.modelName());
        assertEquals(512, config.maxSequenceLength());
        assertEquals(OnnxEmbeddingConfig.PoolingStrategy.MEAN, config.poolingStrategy());
        assertTrue(config.normalizeEmbeddings());
        assertTrue(config.numThreads() > 0);
        assertEquals(OnnxEmbeddingConfig.ExecutionProvider.CPU, config.executionProvider());
    }

    @Test
    @DisplayName("Should create config with custom values")
    void shouldCreateConfigWithCustomValues() {
        OnnxEmbeddingConfig config = OnnxEmbeddingConfig.builder(modelPath, tokenizerPath)
            .modelName("custom-model")
            .maxSequenceLength(256)
            .poolingStrategy(OnnxEmbeddingConfig.PoolingStrategy.CLS)
            .normalizeEmbeddings(false)
            .numThreads(4)
            .executionProvider(OnnxEmbeddingConfig.ExecutionProvider.CUDA)
            .build();

        assertEquals("custom-model", config.modelName());
        assertEquals(256, config.maxSequenceLength());
        assertEquals(OnnxEmbeddingConfig.PoolingStrategy.CLS, config.poolingStrategy());
        assertFalse(config.normalizeEmbeddings());
        assertEquals(4, config.numThreads());
        assertEquals(OnnxEmbeddingConfig.ExecutionProvider.CUDA, config.executionProvider());
    }

    @Test
    @DisplayName("Should throw exception for null modelPath")
    void shouldThrowExceptionForNullModelPath() {
        assertThrows(NullPointerException.class, () ->
            OnnxEmbeddingConfig.builder(null, tokenizerPath).build()
        );
    }

    @Test
    @DisplayName("Should throw exception for null tokenizerPath")
    void shouldThrowExceptionForNullTokenizerPath() {
        assertThrows(NullPointerException.class, () ->
            OnnxEmbeddingConfig.builder(modelPath, null).build()
        );
    }

    @Test
    @DisplayName("Should throw exception for zero maxSequenceLength")
    void shouldThrowExceptionForZeroMaxSequenceLength() {
        assertThrows(IllegalArgumentException.class, () ->
            OnnxEmbeddingConfig.builder(modelPath, tokenizerPath)
                .maxSequenceLength(0)
                .build()
        );
    }

    @Test
    @DisplayName("Should throw exception for negative maxSequenceLength")
    void shouldThrowExceptionForNegativeMaxSequenceLength() {
        assertThrows(IllegalArgumentException.class, () ->
            OnnxEmbeddingConfig.builder(modelPath, tokenizerPath)
                .maxSequenceLength(-1)
                .build()
        );
    }

    @Test
    @DisplayName("Should have all pooling strategies")
    void shouldHaveAllPoolingStrategies() {
        OnnxEmbeddingConfig.PoolingStrategy[] strategies =
            OnnxEmbeddingConfig.PoolingStrategy.values();

        assertEquals(4, strategies.length);
        assertNotNull(OnnxEmbeddingConfig.PoolingStrategy.valueOf("MEAN"));
        assertNotNull(OnnxEmbeddingConfig.PoolingStrategy.valueOf("CLS"));
        assertNotNull(OnnxEmbeddingConfig.PoolingStrategy.valueOf("MAX"));
        assertNotNull(OnnxEmbeddingConfig.PoolingStrategy.valueOf("MEAN_SQRT"));
    }

    @Test
    @DisplayName("Should have all execution providers")
    void shouldHaveAllExecutionProviders() {
        OnnxEmbeddingConfig.ExecutionProvider[] providers =
            OnnxEmbeddingConfig.ExecutionProvider.values();

        assertEquals(4, providers.length);
        assertNotNull(OnnxEmbeddingConfig.ExecutionProvider.valueOf("CPU"));
        assertNotNull(OnnxEmbeddingConfig.ExecutionProvider.valueOf("CUDA"));
        assertNotNull(OnnxEmbeddingConfig.ExecutionProvider.valueOf("CORE_ML"));
        assertNotNull(OnnxEmbeddingConfig.ExecutionProvider.valueOf("DIRECT_ML"));
    }

    @Test
    @DisplayName("Builder should allow chaining")
    void builderShouldAllowChaining() {
        OnnxEmbeddingConfig.Builder builder = OnnxEmbeddingConfig.builder(modelPath, tokenizerPath);

        assertSame(builder, builder.modelName("name"));
        assertSame(builder, builder.maxSequenceLength(256));
        assertSame(builder, builder.poolingStrategy(OnnxEmbeddingConfig.PoolingStrategy.MAX));
        assertSame(builder, builder.normalizeEmbeddings(false));
        assertSame(builder, builder.numThreads(2));
        assertSame(builder, builder.executionProvider(OnnxEmbeddingConfig.ExecutionProvider.CORE_ML));
    }
}

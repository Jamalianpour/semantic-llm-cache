package io.github.jamalianpour.semanticcache.embedding.onnx;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ONNX Model Info Tests")
class OnnxModelInfoTest {

    @Test
    @DisplayName("ModelInfo should have all fields")
    void modelInfoShouldHaveAllFields() {
        List<OnnxModelInfo.TensorInfo> inputs = List.of(
            new OnnxModelInfo.TensorInfo("input_ids", "INT64", List.of(1L, 512L))
        );
        List<OnnxModelInfo.TensorInfo> outputs = List.of(
            new OnnxModelInfo.TensorInfo("embeddings", "FLOAT", List.of(1L, 384L))
        );

        OnnxModelInfo.ModelInfo info = new OnnxModelInfo.ModelInfo("model.onnx", inputs, outputs);

        assertEquals("model.onnx", info.name());
        assertEquals(inputs, info.inputs());
        assertEquals(outputs, info.outputs());
    }

    @Test
    @DisplayName("TensorInfo should have all fields")
    void tensorInfoShouldHaveAllFields() {
        OnnxModelInfo.TensorInfo info = new OnnxModelInfo.TensorInfo(
            "tensor_name", "FLOAT", List.of(1L, 768L)
        );

        assertEquals("tensor_name", info.name());
        assertEquals("FLOAT", info.type());
        assertEquals(List.of(1L, 768L), info.shape());
    }

    @Test
    @DisplayName("TensorInfo with empty shape should be valid")
    void tensorInfoWithEmptyShapeShouldBeValid() {
        OnnxModelInfo.TensorInfo info = new OnnxModelInfo.TensorInfo(
            "unknown", "unknown", List.of()
        );

        assertEquals("unknown", info.name());
        assertEquals("unknown", info.type());
        assertTrue(info.shape().isEmpty());
    }

    @Test
    @DisplayName("ModelInfo with empty inputs and outputs should be valid")
    void modelInfoWithEmptyInputsAndOutputsShouldBeValid() {
        OnnxModelInfo.ModelInfo info = new OnnxModelInfo.ModelInfo(
            "empty-model.onnx", List.of(), List.of()
        );

        assertTrue(info.inputs().isEmpty());
        assertTrue(info.outputs().isEmpty());
    }
}

package io.github.jamalianpour.semanticcache.embedding.onnx;

import ai.onnxruntime.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.*;

/**
 * Utility to inspect ONNX model information.
 */
public class OnnxModelInfo {

    private static final Logger log = LoggerFactory.getLogger(OnnxModelInfo.class);

    /**
     * Get model input/output information.
     */
    public static ModelInfo inspect(Path modelPath) throws OrtException {
        OrtEnvironment env = OrtEnvironment.getEnvironment();
        OrtSession session = env.createSession(modelPath.toString());

        List<TensorInfo> inputs = new ArrayList<>();
        List<TensorInfo> outputs = new ArrayList<>();

        for (String name : session.getInputNames()) {
            NodeInfo nodeInfo = session.getInputInfo().get(name);
            inputs.add(extractTensorInfo(name, nodeInfo));
        }

        for (String name : session.getOutputNames()) {
            NodeInfo nodeInfo = session.getOutputInfo().get(name);
            outputs.add(extractTensorInfo(name, nodeInfo));
        }

        session.close();

        return new ModelInfo(modelPath.getFileName().toString(), inputs, outputs);
    }

    private static TensorInfo extractTensorInfo(String name, NodeInfo nodeInfo) {
        if (nodeInfo.getInfo() instanceof ai.onnxruntime.TensorInfo tensorInfo) {
            return new TensorInfo(
                    name,
                    tensorInfo.type.toString(),
                    Arrays.stream(tensorInfo.getShape()).boxed().toList()
            );
        }
        return new TensorInfo(name, "unknown", List.of());
    }

    /**
     * Print model info to log.
     */
    public static void logModelInfo(Path modelPath) {
        try {
            ModelInfo info = inspect(modelPath);
            log.info("Model: {}", info.name());
            log.info("Inputs:");
            for (TensorInfo input : info.inputs()) {
                log.info("  - {}: {} {}", input.name(), input.type(), input.shape());
            }
            log.info("Outputs:");
            for (TensorInfo output : info.outputs()) {
                log.info("  - {}: {} {}", output.name(), output.type(), output.shape());
            }
        } catch (OrtException e) {
            log.error("Failed to inspect model: {}", e.getMessage());
        }
    }

    public record ModelInfo(
            String name,
            List<TensorInfo> inputs,
            List<TensorInfo> outputs
    ) {
    }

    public record TensorInfo(
            String name,
            String type,
            List<Long> shape
    ) {
    }
}


package io.github.jamalianpour.semanticcache.embedding.onnx;

import ai.djl.huggingface.tokenizers.HuggingFaceTokenizer;
import ai.djl.huggingface.tokenizers.Encoding;
import ai.onnxruntime.*;
import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;
import io.github.jamalianpour.semanticcache.core.exception.EmbeddingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.LongBuffer;
import java.nio.file.Path;
import java.util.*;

/**
 * ONNX-based local embedding provider.
 * Runs embedding models locally without external API calls.
 */
public class OnnxEmbeddingProvider implements EmbeddingProvider, AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(OnnxEmbeddingProvider.class);

    private final OnnxEmbeddingConfig config;
    private final OrtEnvironment env;
    private final OrtSession session;
    private final HuggingFaceTokenizer tokenizer;
    private final int dimensions;

    /**
     * Creates a new OnnxEmbeddingProvider with the specified configuration.
     *
     * @param config The ONNX embedding configuration
     * @throws EmbeddingException if the model or tokenizer cannot be loaded
     */
    public OnnxEmbeddingProvider(OnnxEmbeddingConfig config) {
        this.config = config;

        try {
            // Initialize ONNX Runtime environment
            this.env = OrtEnvironment.getEnvironment();

            // Configure session options
            OrtSession.SessionOptions sessionOptions = new OrtSession.SessionOptions();
            sessionOptions.setIntraOpNumThreads(config.numThreads());

            // Set execution provider
            switch (config.executionProvider()) {
                case CUDA -> sessionOptions.addCUDA();
                case CORE_ML -> sessionOptions.addCoreML();
                case DIRECT_ML -> sessionOptions.addDirectML(0);
                default -> {} // CPU is default
            }

            // Load model
            this.session = env.createSession(config.modelPath().toString(), sessionOptions);

            // Load tokenizer
            this.tokenizer = HuggingFaceTokenizer.newInstance(config.tokenizerPath());

            // Detect dimensions from model output
            this.dimensions = detectDimensions();

            log.info("Initialized ONNX embedding provider: model={}, dims={}, threads={}",
                    config.modelName(), dimensions, config.numThreads());

        } catch (OrtException | java.io.IOException e) {
            throw new EmbeddingException("Failed to initialize ONNX model: " + e.getMessage(), e);
        }
    }

    @Override
    public float[] embed(String text) {
        try {
            // Tokenize
            Encoding encoding = tokenizer.encode(text);

            // Truncate if necessary
            long[] inputIds = truncate(encoding.getIds(), config.maxSequenceLength());
            long[] attentionMask = truncate(encoding.getAttentionMask(), config.maxSequenceLength());
            long[] tokenTypeIds = createTokenTypeIds(inputIds.length);

            // Create input tensors
            Map<String, OnnxTensor> inputs = createInputs(inputIds, attentionMask, tokenTypeIds);

            // Run inference
            OrtSession.Result result = session.run(inputs);

            // Extract embeddings
            float[] embedding = extractEmbedding(result, attentionMask);

            // Normalize if configured
            if (config.normalizeEmbeddings()) {
                normalize(embedding);
            }

            // Cleanup
            inputs.values().forEach(OnnxTensor::close);
            result.close();

            return embedding;

        } catch (OrtException e) {
            throw new EmbeddingException("ONNX inference failed: " + e.getMessage(), e);
        }
    }

    @Override
    public List<float[]> embedBatch(List<String> texts) {
        List<float[]> embeddings = new ArrayList<>(texts.size());
        for (String text : texts) {
            embeddings.add(embed(text));
        }
        return embeddings;
    }

    @Override
    public int getDimensions() {
        return dimensions;
    }

    @Override
    public String getModelName() {
        return config.modelName();
    }

    private int detectDimensions() throws OrtException {
        // Run a test inference to detect output dimensions
        float[] testEmbedding = embed("test");
        return testEmbedding.length;
    }

    private long[] truncate(long[] array, int maxLength) {
        if (array.length <= maxLength) {
            return array;
        }
        return Arrays.copyOf(array, maxLength);
    }

    private long[] createTokenTypeIds(int length) {
        // All zeros for single-sequence input
        return new long[length];
    }

    private Map<String, OnnxTensor> createInputs(
            long[] inputIds,
            long[] attentionMask,
            long[] tokenTypeIds) throws OrtException {

        Map<String, OnnxTensor> inputs = new HashMap<>();
        long[] shape = {1, inputIds.length};

        inputs.put("input_ids", OnnxTensor.createTensor(env,
                LongBuffer.wrap(inputIds), shape));
        inputs.put("attention_mask", OnnxTensor.createTensor(env,
                LongBuffer.wrap(attentionMask), shape));

        // Some models require token_type_ids
        Set<String> inputNames = session.getInputNames();
        if (inputNames.contains("token_type_ids")) {
            inputs.put("token_type_ids", OnnxTensor.createTensor(env,
                    LongBuffer.wrap(tokenTypeIds), shape));
        }

        return inputs;
    }

    private float[] extractEmbedding(OrtSession.Result result, long[] attentionMask) throws OrtException {
        // Get output tensor - usually "last_hidden_state" or direct embeddings
        OnnxValue outputValue = result.get(0);
        float[][][] output = (float[][][]) outputValue.getValue();

        // output shape: [batch, sequence_length, hidden_size]
        float[][] tokenEmbeddings = output[0];

        return switch (config.poolingStrategy()) {
            case CLS -> tokenEmbeddings[0]; // First token
            case MEAN -> meanPooling(tokenEmbeddings, attentionMask);
            case MAX -> maxPooling(tokenEmbeddings, attentionMask);
            case MEAN_SQRT -> meanSqrtPooling(tokenEmbeddings, attentionMask);
        };
    }

    private float[] meanPooling(float[][] tokenEmbeddings, long[] attentionMask) {
        int hiddenSize = tokenEmbeddings[0].length;
        float[] pooled = new float[hiddenSize];
        float maskSum = 0;

        for (int i = 0; i < tokenEmbeddings.length; i++) {
            if (attentionMask[i] == 1) {
                for (int j = 0; j < hiddenSize; j++) {
                    pooled[j] += tokenEmbeddings[i][j];
                }
                maskSum += 1;
            }
        }

        if (maskSum > 0) {
            for (int j = 0; j < hiddenSize; j++) {
                pooled[j] /= maskSum;
            }
        }

        return pooled;
    }

    private float[] maxPooling(float[][] tokenEmbeddings, long[] attentionMask) {
        int hiddenSize = tokenEmbeddings[0].length;
        float[] pooled = new float[hiddenSize];
        Arrays.fill(pooled, Float.NEGATIVE_INFINITY);

        for (int i = 0; i < tokenEmbeddings.length; i++) {
            if (attentionMask[i] == 1) {
                for (int j = 0; j < hiddenSize; j++) {
                    pooled[j] = Math.max(pooled[j], tokenEmbeddings[i][j]);
                }
            }
        }

        return pooled;
    }

    private float[] meanSqrtPooling(float[][] tokenEmbeddings, long[] attentionMask) {
        float[] pooled = meanPooling(tokenEmbeddings, attentionMask);
        float sqrtLen = (float) Math.sqrt(countMasked(attentionMask));

        for (int i = 0; i < pooled.length; i++) {
            pooled[i] *= sqrtLen;
        }

        return pooled;
    }

    private int countMasked(long[] attentionMask) {
        int count = 0;
        for (long mask : attentionMask) {
            if (mask == 1) count++;
        }
        return count;
    }

    private void normalize(float[] vector) {
        float norm = 0;
        for (float v : vector) {
            norm += v * v;
        }
        norm = (float) Math.sqrt(norm);

        if (norm > 0) {
            for (int i = 0; i < vector.length; i++) {
                vector[i] /= norm;
            }
        }
    }

    @Override
    public void close() {
        try {
            session.close();
            tokenizer.close();
            log.info("ONNX provider closed");
        } catch (Exception e) {
            log.warn("Error closing ONNX provider: {}", e.getMessage());
        }
    }
}
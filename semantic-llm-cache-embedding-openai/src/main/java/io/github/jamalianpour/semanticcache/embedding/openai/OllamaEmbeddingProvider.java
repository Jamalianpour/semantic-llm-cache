package io.github.jamalianpour.semanticcache.embedding.openai;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;
import io.github.jamalianpour.semanticcache.core.exception.EmbeddingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

/**
 * Ollama embedding provider implementation.
 * Uses Ollama's native /api/embeddings endpoint.
 */
public class OllamaEmbeddingProvider implements EmbeddingProvider {

    private static final Logger log = LoggerFactory.getLogger(OllamaEmbeddingProvider.class);

    private final OllamaEmbeddingConfig config;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private int cachedDimensions = -1;

    /**
     * Creates a new OllamaEmbeddingProvider with the specified configuration.
     *
     * @param config The Ollama embedding configuration
     */
    public OllamaEmbeddingProvider(OllamaEmbeddingConfig config) {
        this.config = config;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(config.timeout())
                .build();
        this.objectMapper = new ObjectMapper();
        log.info("Initialized Ollama embedding provider: {} at {}", config.model(), config.baseUrl());
    }

    @Override
    public float[] embed(String text) {
        try {
            return callApi(text);
        } catch (Exception e) {
            throw new EmbeddingException("Ollama embedding failed: " + e.getMessage(), e);
        }
    }

    @Override
    public List<float[]> embedBatch(List<String> texts) {
        // Ollama doesn't support batch embedding natively, process one by one
        List<float[]> embeddings = new ArrayList<>(texts.size());
        for (String text : texts) {
            embeddings.add(embed(text));
        }
        return embeddings;
    }

    private float[] callApi(String text) throws Exception {
        // Build request body
        String requestBody = objectMapper.writeValueAsString(new EmbeddingRequest(config.model(), text));

        // Build HTTP request
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(config.baseUrl() + "/api/embeddings"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .timeout(config.timeout())
                .build();

        HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            log.error("Ollama API error: {} - {}", response.statusCode(), response.body());
            throw new EmbeddingException("Ollama API error: " + response.statusCode());
        }

        EmbeddingResponse embeddingResponse = objectMapper.readValue(response.body(), EmbeddingResponse.class);

        float[] embedding = toFloatArray(embeddingResponse.embedding());

        // Cache dimensions on first call
        if (cachedDimensions < 0) {
            cachedDimensions = embedding.length;
            log.debug("Detected embedding dimensions: {}", cachedDimensions);
        }

        return embedding;
    }

    @Override
    public int getDimensions() {
        if (cachedDimensions < 0) {
            // Make a test call to detect dimensions
            try {
                float[] test = embed("test");
                cachedDimensions = test.length;
            } catch (Exception e) {
                log.warn("Could not detect dimensions, using default: 4096");
                cachedDimensions = 4096;
            }
        }
        return cachedDimensions;
    }

    @Override
    public String getModelName() {
        return config.model();
    }

    private float[] toFloatArray(List<Double> doubles) {
        float[] floats = new float[doubles.size()];
        for (int i = 0; i < doubles.size(); i++) {
            floats[i] = doubles.get(i).floatValue();
        }
        return floats;
    }

    private record EmbeddingRequest(String model, String prompt) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record EmbeddingResponse(List<Double> embedding) {}
}


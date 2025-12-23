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
 * Azure OpenAI embedding provider implementation.
 */
public class AzureOpenAiEmbeddingProvider implements EmbeddingProvider {

    private static final Logger log = LoggerFactory.getLogger(AzureOpenAiEmbeddingProvider.class);

    private final AzureOpenAiConfig config;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    /**
     * Creates a new AzureOpenAiEmbeddingProvider with the specified configuration.
     *
     * @param config The Azure OpenAI configuration
     */
    public AzureOpenAiEmbeddingProvider(AzureOpenAiConfig config) {
        this.config = config;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(config.timeout())
                .build();
        this.objectMapper = new ObjectMapper();
        log.info("Initialized Azure OpenAI embedding provider: {}", config.deploymentName());
    }

    @Override
    public float[] embed(String text) {
        return embedBatch(List.of(text)).get(0);
    }

    @Override
    public List<float[]> embedBatch(List<String> texts) {
        if (texts.isEmpty()) {
            return List.of();
        }

        try {
            return callApi(texts);
        } catch (Exception e) {
            throw new EmbeddingException("Azure OpenAI embedding failed: " + e.getMessage(), e);
        }
    }

    private List<float[]> callApi(List<String> texts) throws Exception {
        // Build request body
        String requestBody = objectMapper.writeValueAsString(new EmbeddingRequest(texts));

        // Build Azure-specific URL
        String url = String.format("%s/openai/deployments/%s/embeddings?api-version=%s",
                config.endpoint(), config.deploymentName(), config.apiVersion());

        // Build HTTP request with Azure auth header
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("api-key", config.apiKey())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .timeout(config.timeout())
                .build();

        HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            log.error("Azure OpenAI API error: {} - {}", response.statusCode(), response.body());
            throw new EmbeddingException("Azure API error: " + response.statusCode());
        }

        EmbeddingResponse embeddingResponse = objectMapper.readValue(response.body(), EmbeddingResponse.class);

        List<float[]> embeddings = new ArrayList<>(texts.size());
        for (int i = 0; i < texts.size(); i++) {
            embeddings.add(null);
        }

        for (EmbeddingData data : embeddingResponse.data()) {
            embeddings.set(data.index(), toFloatArray(data.embedding()));
        }

        return embeddings;
    }

    @Override
    public int getDimensions() {
        return config.dimensions();
    }

    @Override
    public String getModelName() {
        return config.deploymentName();
    }

    private float[] toFloatArray(List<Double> doubles) {
        float[] floats = new float[doubles.size()];
        for (int i = 0; i < doubles.size(); i++) {
            floats[i] = doubles.get(i).floatValue();
        }
        return floats;
    }

    private record EmbeddingRequest(List<String> input) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record EmbeddingResponse(List<EmbeddingData> data) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record EmbeddingData(int index, List<Double> embedding) {}
}

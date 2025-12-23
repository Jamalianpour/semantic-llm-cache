package io.github.jamalianpour.semanticcache.embedding.openai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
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
 * OpenAI embedding provider implementation.
 */
public class OpenAiEmbeddingProvider implements EmbeddingProvider {

    private static final Logger log = LoggerFactory.getLogger(OpenAiEmbeddingProvider.class);

    private final OpenAiEmbeddingConfig config;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    /**
     * Creates a new OpenAiEmbeddingProvider with the specified configuration.
     *
     * @param config The OpenAI embedding configuration
     */
    public OpenAiEmbeddingProvider(OpenAiEmbeddingConfig config) {
        this.config = config;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(config.timeout())
                .build();
        this.objectMapper = new ObjectMapper();
        log.info("Initialized OpenAI embedding provider with model: {}", config.model());
    }

    @Override
    public float[] embed(String text) {
        List<float[]> results = embedBatch(List.of(text));
        return results.get(0);
    }

    @Override
    public List<float[]> embedBatch(List<String> texts) {
        if (texts.isEmpty()) {
            return List.of();
        }

        List<float[]> allEmbeddings = new ArrayList<>();

        // Process in batches
        for (int i = 0; i < texts.size(); i += config.batchSize()) {
            int end = Math.min(i + config.batchSize(), texts.size());
            List<String> batch = texts.subList(i, end);

            List<float[]> batchEmbeddings = embedBatchInternal(batch);
            allEmbeddings.addAll(batchEmbeddings);
        }

        return allEmbeddings;
    }

    private List<float[]> embedBatchInternal(List<String> texts) {
        int attempt = 0;
        Exception lastException = null;

        while (attempt < config.maxRetries()) {
            try {
                return callApi(texts);
            } catch (RateLimitException e) {
                attempt++;
                lastException = e;
                if (attempt < config.maxRetries()) {
                    long delay = config.retryDelay().toMillis() * attempt;
                    log.warn("Rate limited, retrying in {}ms (attempt {}/{})", delay, attempt, config.maxRetries());
                    sleep(delay);
                }
            } catch (Exception e) {
                throw new EmbeddingException("Failed to generate embeddings: " + e.getMessage(), e);
            }
        }

        throw new EmbeddingException("Failed after " + config.maxRetries() + " retries", lastException);
    }

    private List<float[]> callApi(List<String> texts) throws Exception {
        // Build request body
        EmbeddingRequest request = new EmbeddingRequest(config.model(), texts);
        String requestBody = objectMapper.writeValueAsString(request);

        // Build HTTP request
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(config.baseUrl() + "/embeddings"))
                .header("Authorization", "Bearer " + config.apiKey())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .timeout(config.timeout())
                .build();

        // Send request
        HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        // Handle response
        if (response.statusCode() == 429) {
            throw new RateLimitException("Rate limit exceeded");
        }

        if (response.statusCode() != 200) {
            log.error("OpenAI API error: {} - {}", response.statusCode(), response.body());
            throw new EmbeddingException("API error: " + response.statusCode());
        }

        // Parse response
        EmbeddingResponse embeddingResponse = objectMapper.readValue(response.body(), EmbeddingResponse.class);

        // Extract embeddings in correct order
        List<float[]> embeddings = new ArrayList<>(texts.size());
        for (int i = 0; i < texts.size(); i++) {
            embeddings.add(null);
        }

        for (EmbeddingData data : embeddingResponse.data()) {
            embeddings.set(data.index(), toFloatArray(data.embedding()));
        }

        log.debug("Generated {} embeddings, tokens used: {}", texts.size(), embeddingResponse.usage().totalTokens());

        return embeddings;
    }

    @Override
    public int getDimensions() {
        return config.getDimensions();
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

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new EmbeddingException("Interrupted during retry delay", e);
        }
    }

    // Request/Response DTOs

    private record EmbeddingRequest(
            String model,
            List<String> input
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record EmbeddingResponse(
            List<EmbeddingData> data,
            Usage usage
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record EmbeddingData(
            int index,
            List<Double> embedding
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Usage(
            @JsonProperty("prompt_tokens") int promptTokens,
            @JsonProperty("total_tokens") int totalTokens
    ) {}

    private static class RateLimitException extends Exception {
        RateLimitException(String message) {
            super(message);
        }
    }
}
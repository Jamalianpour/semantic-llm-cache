package io.github.jamalianpour.semanticcache.demo.service;

import io.github.jamalianpour.semanticcache.spring.annotation.SemanticCacheable;
import io.github.jamalianpour.semanticcache.spring.annotation.SemanticCacheEvict;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Demo service that simulates LLM API calls with semantic caching.
 *
 * The @SemanticCacheable annotation enables semantic caching, which means
 * semantically similar questions will return cached responses instead of
 * making expensive API calls.
 */
@Service
public class QAService {

    private static final Logger log = LoggerFactory.getLogger(QAService.class);

    /**
     * Simulates an LLM API call to answer a question.
     *
     * With semantic caching:
     * - "What is the capital of France?"
     * - "What's France's capital city?"
     * - "Tell me the capital of France"
     *
     * These semantically similar questions will return the same cached response
     * after the first call, saving API costs and reducing latency.
     */
    @SemanticCacheable(namespace = "qa", similarity = 0.85)
    public String answerQuestion(String question) {
        log.info("Cache MISS - Making expensive API call for: {}", question);

        // Simulate API latency
        simulateApiLatency();

        // Simulated responses (in real app, this would call OpenAI, Anthropic, etc.)
        return generateMockResponse(question);
    }

    /**
     * Another example with different namespace and higher similarity threshold.
     */
    @SemanticCacheable(namespace = "code-help", similarity = 0.90, ttl = "PT1H")
    public String getCodeExplanation(String codeSnippet) {
        log.info("Cache MISS - Generating code explanation for: {}",
                codeSnippet.substring(0, Math.min(50, codeSnippet.length())) + "...");

        simulateApiLatency();

        return "This code " + codeSnippet.hashCode() + " performs the following operations:\n" +
               "1. Initializes variables\n" +
               "2. Processes input data\n" +
               "3. Returns the computed result\n" +
               "(This is a simulated explanation)";
    }

    /**
     * Translation service with semantic caching.
     * Similar translation requests (e.g., "translate hello to Spanish" and
     * "how do you say hello in Spanish") will return cached results.
     */
    @SemanticCacheable(namespace = "translation", similarity = 0.88, ttl = "P7D")
    public String translate(String text, String targetLanguage) {
        log.info("Cache MISS - Translating '{}' to {}", text, targetLanguage);

        simulateApiLatency();

        return generateMockTranslation(text, targetLanguage);
    }

    /**
     * Text summarization with semantic caching.
     * Similar texts will return cached summaries.
     */
    @SemanticCacheable(namespace = "summarization", similarity = 0.92, ttl = "PT12H")
    public String summarize(String text) {
        log.info("Cache MISS - Summarizing text of length: {}", text.length());

        simulateApiLatency();

        int wordCount = text.split("\\s+").length;
        return String.format("Summary: This text contains approximately %d words. " +
                "Key points extracted from the content include the main topic " +
                "and supporting details. (Simulated summary)", wordCount);
    }

    /**
     * Demonstrates cache eviction for a specific namespace.
     * When called, this clears all entries in the 'qa' namespace.
     */
    @SemanticCacheEvict(namespace = "qa", allEntries = true)
    public void clearQACache() {
        log.info("Evicting all entries from 'qa' namespace");
    }

    /**
     * Demonstrates selective cache eviction based on similarity.
     * Evicts entries similar to the provided query.
     */
    @SemanticCacheEvict(namespace = "qa", key = "#query", similarity = 0.85)
    public void evictSimilar(String query) {
        log.info("Evicting entries similar to: {}", query);
    }

    private void simulateApiLatency() {
        try {
            Thread.sleep(1000); // Simulate 1 second API latency
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private String generateMockResponse(String question) {
        String lowerQuestion = question.toLowerCase();

        if (lowerQuestion.contains("capital") && lowerQuestion.contains("france")) {
            return "The capital of France is Paris. Paris is not only the capital but also " +
                   "the largest city in France, known for the Eiffel Tower, Louvre Museum, " +
                   "and its rich cultural heritage.";
        }
        if (lowerQuestion.contains("weather")) {
            return "Weather conditions vary by location and time. Please provide a specific " +
                   "location for accurate weather information.";
        }
        if (lowerQuestion.contains("java")) {
            return "Java is a high-level, class-based, object-oriented programming language " +
                   "designed to have as few implementation dependencies as possible.";
        }

        return "Thank you for your question: '" + question + "'. " +
               "This is a simulated response from the demo service. " +
               "In a real application, this would be powered by an LLM API.";
    }

    private String generateMockTranslation(String text, String targetLanguage) {
        Map<String, Map<String, String>> translations = Map.of(
                "hello", Map.of(
                        "spanish", "hola",
                        "french", "bonjour",
                        "german", "hallo",
                        "italian", "ciao"
                ),
                "goodbye", Map.of(
                        "spanish", "adiós",
                        "french", "au revoir",
                        "german", "auf wiedersehen",
                        "italian", "arrivederci"
                ),
                "thank you", Map.of(
                        "spanish", "gracias",
                        "french", "merci",
                        "german", "danke",
                        "italian", "grazie"
                )
        );

        String lowerText = text.toLowerCase().trim();
        String lowerLang = targetLanguage.toLowerCase().trim();

        if (translations.containsKey(lowerText) && translations.get(lowerText).containsKey(lowerLang)) {
            return translations.get(lowerText).get(lowerLang);
        }

        return String.format("[%s translated to %s] (simulated)", text, targetLanguage);
    }
}

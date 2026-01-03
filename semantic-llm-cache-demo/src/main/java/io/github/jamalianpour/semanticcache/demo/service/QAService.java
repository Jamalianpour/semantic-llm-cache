package io.github.jamalianpour.semanticcache.demo.service;

import io.github.jamalianpour.semanticcache.spring.annotation.SemanticCacheable;
import io.github.jamalianpour.semanticcache.spring.annotation.SemanticCacheEvict;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Service class that demonstrates semantic caching for LLM API calls.
 * <p>
 * This service simulates interactions with an LLM API while leveraging semantic caching
 * to improve performance and reduce costs. The caching mechanism uses semantic similarity
 * to identify and reuse responses for similar queries.
 *
 * <p>Key features:
 * <ul>
 *   <li>Semantic caching of question-answering</li>
 *   <li>Code explanation with caching</li>
 *   <li>Translation service with language-specific caching</li>
 *   <li>Text summarization with semantic similarity</li>
 * </ul>
 *
 * @see SemanticCacheable
 * @see SemanticCacheEvict
 */
@Service
public class QAService {

    private static final Logger log = LoggerFactory.getLogger(QAService.class);

    /**
     * Answers a question using a simulated LLM API call with semantic caching.
     * <p>
     * This method demonstrates semantic caching where semantically similar questions
     * will return the same cached response after the first call, significantly
     * reducing API costs and improving response times for similar queries.
     * <p><b>Example usage:</b>
     * <pre>
     * {@code
     * // First call (cache miss)
     * answerQuestion("What is the capital of France?");
     *
     * // Subsequent similar calls (cache hits)
     * answerQuestion("What's France's capital city?");
     * answerQuestion("Tell me the capital of France");
     * }
     * </pre>
     *
     * @param question The question to be answered
     * @return A detailed response to the question
     * @throws RuntimeException if there's an error during processing
     *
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
     * Provides explanations for code snippets with semantic caching.
     * <p>
     * This method analyzes and explains code snippets with a higher similarity threshold (90%)
     * and a time-to-live of 1 hour. It's designed for code explanation scenarios where
     * precision is important but the content might be updated occasionally.
     *
     * @param codeSnippet The source code to be explained
     * @return A structured explanation of the code's functionality
     * @throws IllegalArgumentException if the codeSnippet is null or empty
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
     * Translates text to a target language with semantic caching.
     * <p>
     * This method provides translation services with a 7-day cache duration.
     * It caches translations based on both the source text and target language,
     * and can handle semantically similar translation requests efficiently.
     *
     * <p><b>Example usage:</b>
     * <pre>
     * {@code
     * // First call (cache miss)
     * translate("hello", "spanish"); // Returns "hola"
     *
     * // Similar request (cache hit)
     * translate("Hello there!", "Spanish"); // Returns "hola"
     * }
     * </pre>
     *
     * @param text The text to be translated
     * @param targetLanguage The target language for translation (e.g., "spanish", "french")
     * @return The translated text
     * @throws IllegalArgumentException if either text or targetLanguage is null or empty
     *
     */
    @SemanticCacheable(namespace = "translation", similarity = 0.88, ttl = "P7D")
    public String translate(String text, String targetLanguage) {
        log.info("Cache MISS - Translating '{}' to {}", text, targetLanguage);

        simulateApiLatency();

        return generateMockTranslation(text, targetLanguage);
    }

    /**
     * Generates a summary of the provided text with semantic caching.
     * <p>
     * This method creates concise summaries of input text with a high similarity
     * threshold (92%) and a 12-hour cache duration. It's optimized for content
     * that might have minor variations but conveys similar meaning.
     *
     * @param text The text to be summarized
     * @return A summary of the input text
     * @throws IllegalArgumentException if the input text is null or empty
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
     * Clears all entries in the QA cache namespace.
     * <p>
     * This method evicts all cached question-answer pairs from the 'qa' namespace.
     * Subsequent requests will be processed as cache misses until new entries are added.
     *
     * @see #answerQuestion(String)
     */
    @SemanticCacheEvict(namespace = "qa", allEntries = true)
    public void clearQACache() {
        log.info("Evicting all entries from 'qa' namespace");
    }

    /**
     * Evicts cache entries that are semantically similar to the provided query.
     * <p>
     * This method removes cached entries that are considered semantically similar
     * to the provided query based on the configured similarity threshold (85%).
     *
     * @param query The reference query for finding similar cache entries to evict
     * @see #answerQuestion(String)
     */
    @SemanticCacheEvict(namespace = "qa", key = "#query", similarity = 0.85)
    public void evictSimilar(String query) {
        log.info("Evicting entries similar to: {}", query);
    }

    /**
     * Simulates API call latency.
     * <p>
     * This method introduces an artificial delay to simulate network or processing latency
     * typically experienced when making external API calls.
     *
     * @throws RuntimeException if the current thread is interrupted
     */
    private void simulateApiLatency() {
        try {
            Thread.sleep(1000); // Simulate 1 second API latency
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Generates a mock response for a given question.
     * <p>
     * This is a simulation method that returns predefined responses for specific
     * question patterns. In a real application, this would call an actual LLM API.
     *
     * @param question The question to generate a response for
     * @return A simulated response to the question
     * @throws IllegalArgumentException if the question is null or empty
     */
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

    /**
     * Generates a mock translation for demonstration purposes.
     * <p>
     * This method simulates a translation service with a limited vocabulary.
     * It supports a small set of common phrases in a few languages.
     *
     * @param text The text to translate
     * @param targetLanguage The target language for translation
     * @return The translated text, or a placeholder if translation not available
     * @throws IllegalArgumentException if either parameter is null or empty
     */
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

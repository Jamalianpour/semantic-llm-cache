package io.github.jamalianpour.semanticcache.demo.controller;

import io.github.jamalianpour.semanticcache.core.CacheStats;
import io.github.jamalianpour.semanticcache.core.SemanticCacheManager;
import io.github.jamalianpour.semanticcache.demo.service.QAService;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * REST controller to demonstrate semantic caching in action.
 * <p>
 * This controller provides endpoints for various AI-powered operations with built-in semantic caching.
 * The caching mechanism intelligently identifies and retrieves semantically similar queries,
 * improving response times for repeated or similar requests.
 *
 * <p>Example requests:
 * <ol>
 *   <li>First call (cache miss - slow):
 *       GET /api/ask?q=What is the capital of France?</li>
 *   <li>Same question (exact cache hit - fast):
 *       GET /api/ask?q=What is the capital of France?</li>
 *   <li>Similar question (semantic cache hit - fast):
 *       GET /api/ask?q=What's France's capital city?</li>
 *   <li>Different question (cache miss - slow):
 *       GET /api/ask?q=Tell me about Java programming</li>
 * </ol>
 *
 * @see QAService
 * @see SemanticCacheManager
 */
@RestController
@RequestMapping("/api")
public class DemoController {

    private final QAService qaService;
    private final SemanticCacheManager cacheManager;

    /**
     * Constructs a new DemoController with the specified dependencies.
     *
     * @param qaService the QAService for handling question-answering operations
     * @param cacheManager the SemanticCacheManager for managing cache operations
     */
    public DemoController(QAService qaService, SemanticCacheManager cacheManager) {
        this.qaService = qaService;
        this.cacheManager = cacheManager;
    }

    /**
     * Handles a question-answering request with semantic caching.
     * <p>
     * This endpoint processes natural language questions and returns answers. Subsequent similar questions
     * will be served from cache if they are semantically equivalent based on the configured similarity threshold.
     *
     * @param question the question to be answered
     * @return a map containing the question, answer, response time, and cache hit/miss status
     */
    @GetMapping("/ask")
    public Map<String, Object> ask(@RequestParam("q") String question) {
        long startTime = System.currentTimeMillis();
        String answer = qaService.answerQuestion(question);
        long duration = System.currentTimeMillis() - startTime;

        return Map.of(
                "question", question,
                "answer", answer,
                "responseTimeMs", duration,
                "hint", duration < 999 ? "CACHE HIT" : "CACHE MISS (or first call)"
        );
    }

    /**
     * Provides explanations for code snippets with semantic caching.
     * <p>
     * This endpoint takes a code snippet and returns a natural language explanation.
     * Similar code snippets will be served from cache based on semantic similarity.
     *
     * @param code the source code to be explained
     * @return a map containing the explanation, original code length, response time, and cache status
     */
    @PostMapping("/explain-code")
    public Map<String, Object> explainCode(@RequestBody String code) {
        long startTime = System.currentTimeMillis();
        String explanation = qaService.getCodeExplanation(code);
        long duration = System.currentTimeMillis() - startTime;

        return Map.of(
                "codeLength", code.length(),
                "explanation", explanation,
                "responseTimeMs", duration,
                "hint", duration < 999 ? "CACHE HIT" : "CACHE MISS (or first call)"
        );
    }

    /**
     * Translates text to a target language with semantic caching.
     * <p>
     * This endpoint translates the provided text to the specified target language.
     * The translation is cached based on both the source text and target language.
     *
     * @param text the text to be translated
     * @param targetLanguage the target language code (e.g., 'Spanish', 'French')
     * @return a map containing the original text, translation, target language, response time, and cache status
     *
     */
    @GetMapping("/translate")
    public Map<String, Object> translate(
            @RequestParam("text") String text,
            @RequestParam("to") String targetLanguage) {
        long startTime = System.currentTimeMillis();
        String translation = qaService.translate(text, targetLanguage);
        long duration = System.currentTimeMillis() - startTime;

        return Map.of(
                "original", text,
                "targetLanguage", targetLanguage,
                "translation", translation,
                "responseTimeMs", duration,
                "hint", duration < 999 ? "CACHE HIT" : "CACHE MISS (or first call)"
        );
    }

    /**
     * Generates a summary of the provided text with semantic caching.
     * <p>
     * This endpoint creates a concise summary of the input text. The summarization
     * is cached based on the semantic content of the input text.
     *
     * @param text the text to be summarized
     * @return a map containing the summary, original text length, response time, and cache status
     */
    @PostMapping("/summarize")
    public Map<String, Object> summarize(@RequestBody String text) {
        long startTime = System.currentTimeMillis();
        String summary = qaService.summarize(text);
        long duration = System.currentTimeMillis() - startTime;

        return Map.of(
                "originalLength", text.length(),
                "summary", summary,
                "responseTimeMs", duration,
                "hint", duration < 999 ? "CACHE HIT" : "CACHE MISS (or first call)"
        );
    }

    /**
     * Processes multiple questions in a single batch request with caching.
     * <p>
     * This endpoint accepts a list of questions and returns their answers in a single response.
     * Each question is processed with the same semantic caching as the individual /ask endpoint.
     * The response includes detailed cache statistics for the entire batch.
     *
     * @param questions list of questions to be answered
     * @return a map containing:
     *         - totalQuestions: total number of questions processed
     *         - cacheHits: number of questions served from cache
     *         - cacheMisses: number of questions that required new processing
     *         - hitRate: cache hit rate as a percentage
     *         - totalTimeMs: total processing time in milliseconds
     *         - results: list of individual question results with answers and timing
     */
    @PostMapping("/batch-ask")
    public Map<String, Object> batchAsk(@RequestBody List<String> questions) {
        long totalStartTime = System.currentTimeMillis();
        List<Map<String, Object>> results = new ArrayList<>();
        int cacheHits = 0;
        int cacheMisses = 0;

        for (String question : questions) {
            long startTime = System.currentTimeMillis();
            String answer = qaService.answerQuestion(question);
            long duration = System.currentTimeMillis() - startTime;

            boolean isCacheHit = duration < 999;
            if (isCacheHit) cacheHits++;
            else cacheMisses++;

            results.add(Map.of(
                    "question", question,
                    "answer", answer,
                    "responseTimeMs", duration,
                    "cacheHit", isCacheHit
            ));
        }

        long totalDuration = System.currentTimeMillis() - totalStartTime;

        return Map.of(
                "totalQuestions", questions.size(),
                "cacheHits", cacheHits,
                "cacheMisses", cacheMisses,
                "hitRate", String.format("%.1f%%", (cacheHits * 100.0) / questions.size()),
                "totalTimeMs", totalDuration,
                "results", results
        );
    }

    /**
     * Retrieves detailed cache statistics for all namespaces.
     * <p>
     * This endpoint provides comprehensive cache metrics including hit rates, eviction counts,
     * and performance statistics. The response includes both aggregated statistics across all
     * namespaces and detailed statistics for each individual namespace.
     *
     * @return a map containing:
     *         - aggregated: combined statistics across all namespaces
     *         - namespaces: per-namespace statistics including hits, misses, hit rate, and more
     */
    @GetMapping("/stats")
    public Map<String, Object> stats() {
        Map<String, Object> result = new LinkedHashMap<>();

        // Aggregated stats
        CacheStats aggregated = cacheManager.getAggregatedStats();
        result.put("aggregated", formatStats(aggregated));

        // Per-namespace stats
        Map<String, Object> namespaces = new LinkedHashMap<>();
        for (String namespace : cacheManager.getCacheNames()) {
            CacheStats stats = cacheManager.getCache(namespace).getStats();
            namespaces.put(namespace, formatStats(stats));
        }
        result.put("namespaces", namespaces);

        return result;
    }

    /**
     * Clears all entries in the QA cache namespace.
     * <p>
     * This endpoint removes all cached question-answer pairs from the QA namespace.
     * Subsequent requests will be processed as cache misses until new entries are added.
     *
     * @return a map containing the operation status and details
     */
    @DeleteMapping("/cache/qa")
    public Map<String, Object> clearQACache() {
        qaService.clearQACache();
        return Map.of(
                "status", "success",
                "message", "QA cache namespace cleared",
                "namespace", "qa"
        );
    }

    /**
     * Evicts cache entries that are semantically similar to the provided query.
     * <p>
     * This endpoint removes all cached entries that are considered semantically
     * similar to the provided query based on the configured similarity threshold.
     *
     * @param query the reference query for finding similar cache entries to evict
     * @return a map containing the operation status and details about the eviction
     */
    @DeleteMapping("/cache/evict-similar")
    public Map<String, Object> evictSimilar(@RequestParam("q") String query) {
        qaService.evictSimilar(query);
        return Map.of(
                "status", "success",
                "message", "Evicted entries similar to: " + query,
                "query", query,
                "namespace", "qa"
        );
    }

    /**
     * Formats cache statistics into a more readable map structure.
     *
     * @param stats the cache statistics to format
     * @return a map containing formatted statistics including hits, misses, hit rate, and more
     */
    private Map<String, Object> formatStats(CacheStats stats) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("hits", stats.hits());
        map.put("misses", stats.misses());
        map.put("l1Hits", stats.l1Hits());
        map.put("l2Hits", stats.l2Hits());
        map.put("hitRate", String.format("%.2f%%", stats.hitRate() * 100));
        map.put("puts", stats.puts());
        map.put("evictions", stats.evictions());
        map.put("size", stats.size());
        map.put("uptime", stats.uptime().toString());
        map.put("estimatedCostSaved", String.format("$%.2f", stats.estimatedCostSaved()));
        return map;
    }

    /**
     * Provides a welcome endpoint with API documentation and examples.
     * <p>
     * This endpoint serves as the root of the API and provides a comprehensive
     * list of available endpoints, their descriptions, and usage examples.
     *
     * @return a map containing API documentation, available endpoints, and examples
     */
    @GetMapping("/")
    public Map<String, Object> home() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("service", "Semantic LLM Cache Demo");

        Map<String, String> endpoints = new LinkedHashMap<>();
        endpoints.put("GET /api/ask?q={question}", "Ask a question with semantic caching");
        endpoints.put("POST /api/explain-code", "Get code explanation with semantic caching");
        endpoints.put("GET /api/translate?text={text}&to={language}", "Translate text with caching");
        endpoints.put("POST /api/summarize", "Summarize text with semantic caching");
        endpoints.put("POST /api/batch-ask", "Ask multiple questions (JSON array)");
        endpoints.put("GET /api/stats", "View detailed cache statistics");
        endpoints.put("DELETE /api/cache/qa", "Clear the QA cache namespace");
        endpoints.put("DELETE /api/cache/evict-similar?q={query}", "Evict similar entries");
        endpoints.put("GET /actuator/semanticcache", "Actuator cache endpoint");
        result.put("endpoints", endpoints);

        Map<String, Object> examples = new LinkedHashMap<>();
        examples.put("similarQuestions", new String[]{
                "/api/ask?q=What is the capital of France?",
                "/api/ask?q=What's France's capital city?",
                "/api/ask?q=Tell me the capital of France"
        });
        examples.put("translation", new String[]{
                "/api/translate?text=hello&to=spanish",
                "/api/translate?text=hello&to=french"
        });
        examples.put("batchRequest", "POST /api/batch-ask with body: [\"What is Java?\", \"Tell me about Java\", \"Explain Java programming\"]");
        result.put("examples", examples);

        result.put("namespaces", Map.of(
                "qa", "Q&A responses (similarity: 0.85, TTL: 24h)",
                "code-help", "Code explanations (similarity: 0.90, TTL: 1h)",
                "translation", "Translations (similarity: 0.88, TTL: 7 days)",
                "summarization", "Text summaries (similarity: 0.92, TTL: 12h)"
        ));

        return result;
    }
}

package io.github.jamalianpour.semanticcache.demo.controller;

import io.github.jamalianpour.semanticcache.core.CacheStats;
import io.github.jamalianpour.semanticcache.core.SemanticCacheManager;
import io.github.jamalianpour.semanticcache.demo.service.QAService;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * REST controller to demonstrate semantic caching in action.
 *
 * Try these example requests:
 *
 * 1. First call (cache miss - slow):
 *    GET /api/ask?q=What is the capital of France?
 *
 * 2. Same question (exact cache hit - fast):
 *    GET /api/ask?q=What is the capital of France?
 *
 * 3. Similar question (semantic cache hit - fast):
 *    GET /api/ask?q=What's France's capital city?
 *
 * 4. Different question (cache miss - slow):
 *    GET /api/ask?q=Tell me about Java programming
 */
@RestController
@RequestMapping("/api")
public class DemoController {

    private final QAService qaService;
    private final SemanticCacheManager cacheManager;

    public DemoController(QAService qaService, SemanticCacheManager cacheManager) {
        this.qaService = qaService;
        this.cacheManager = cacheManager;
    }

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
     * Translation endpoint with semantic caching.
     * Try: /api/translate?text=hello&to=spanish
     * Then: /api/translate?text=hello&to=Spanish (same result, cache hit)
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
     * Text summarization endpoint with semantic caching.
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
     * Batch query endpoint for testing multiple questions at once.
     * Useful for demonstrating cache efficiency across multiple similar questions.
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
     * Cache statistics endpoint with detailed metrics per namespace.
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
     * Clear all entries in the QA cache namespace.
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
     * Evict cache entries similar to the provided query.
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

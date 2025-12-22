package io.github.jamalianpour.semanticcache.demo.controller;

import io.github.jamalianpour.semanticcache.demo.service.QAService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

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

    public DemoController(QAService qaService) {
        this.qaService = qaService;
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
                "hint", duration < 100 ? "CACHE HIT" : "CACHE MISS (or first call)"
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
                "hint", duration < 100 ? "CACHE HIT" : "CACHE MISS (or first call)"
        );
    }

    @GetMapping("/")
    public Map<String, Object> home() {
        return Map.of(
                "service", "Semantic LLM Cache Demo",
                "endpoints", Map.of(
                        "GET /api/ask?q={question}", "Ask a question with semantic caching",
                        "POST /api/explain-code", "Get code explanation with semantic caching",
                        "GET /actuator/semanticcache", "View cache statistics"
                ),
                "examples", Map.of(
                        "Try these similar questions", new String[]{
                                "/api/ask?q=What is the capital of France?",
                                "/api/ask?q=What's France's capital city?",
                                "/api/ask?q=Tell me the capital of France"
                        }
                )
        );
    }
}

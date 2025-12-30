# Semantic LLM Cache Demo

A Spring Boot application demonstrating the semantic-llm-cache library in action. This demo showcases how semantic caching can reduce LLM API costs by returning cached responses for semantically similar queries.

## Features

- **Semantic Q&A Caching** - Similar questions return cached answers
- **Translation Caching** - Translate text with semantic similarity matching
- **Text Summarization** - Cache summaries for similar content
- **Batch Processing** - Process multiple questions with cache statistics
- **Cache Management** - Clear caches and evict similar entries
- **Detailed Statistics** - Monitor cache performance per namespace

## Prerequisites

- Java 17+
- Maven 3.6+
- One of the following storage backends:
  - **In-memory** (default, no setup required)
  - **Elasticsearch** 8.x (for production use)
  - **Redis** (alternative option)

## Quick Start

### 1. Clone and Build

```bash
cd semantic-llm-cache
./mvnw clean install -DskipTests
```

### 2. Configure Storage Backend

Edit `src/main/resources/application.yml`:

**Option A: In-Memory (simplest, for testing)**
```yaml
semantic-cache:
  storage:
    type: in-memory
```

**Option B: Elasticsearch (recommended for production)**
```yaml
semantic-cache:
  storage:
    type: elasticsearch
    elasticsearch:
      uris: http://localhost:9200
```

### 3. Run the Application

```bash
./mvnw spring-boot:run -pl semantic-llm-cache-demo
```

The application starts at `http://localhost:8080`

## API Endpoints

### Core Caching Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/ask?q={question}` | Ask a question with semantic caching |
| `POST` | `/api/explain-code` | Get code explanation (body: code snippet) |
| `GET` | `/api/translate?text={text}&to={language}` | Translate text with caching |
| `POST` | `/api/summarize` | Summarize text (body: text content) |
| `POST` | `/api/batch-ask` | Ask multiple questions (body: JSON array) |

### Cache Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/stats` | View detailed cache statistics |
| `DELETE` | `/api/cache/qa` | Clear the QA cache namespace |
| `DELETE` | `/api/cache/evict-similar?q={query}` | Evict semantically similar entries |
| `GET` | `/actuator/semanticcache` | Spring Actuator cache endpoint |

### Service Info

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/` | API documentation and examples |

## Usage Examples

### 1. Basic Q&A Caching

```bash
# First call (cache miss - ~1 second)
curl "http://localhost:8080/api/ask?q=What%20is%20the%20capital%20of%20France?"

# Same question (exact cache hit - instant)
curl "http://localhost:8080/api/ask?q=What%20is%20the%20capital%20of%20France?"

# Similar question (semantic cache hit - instant)
curl "http://localhost:8080/api/ask?q=What's%20France's%20capital%20city?"
```

### 2. Translation

```bash
# Translate to Spanish
curl "http://localhost:8080/api/translate?text=hello&to=spanish"

# Similar request (cache hit)
curl "http://localhost:8080/api/translate?text=Hello&to=Spanish"
```

### 3. Text Summarization

```bash
curl -X POST "http://localhost:8080/api/summarize" \
  -H "Content-Type: text/plain" \
  -d "Spring Boot makes it easy to create stand-alone, production-grade Spring based Applications that you can just run."
```

### 4. Batch Processing

```bash
curl -X POST "http://localhost:8080/api/batch-ask" \
  -H "Content-Type: application/json" \
  -d '["What is Java?", "Tell me about Java", "Explain Java programming"]'
```

Response shows cache efficiency:
```json
{
  "totalQuestions": 3,
  "cacheHits": 2,
  "cacheMisses": 1,
  "hitRate": "66.7%",
  "totalTimeMs": 1050,
  "results": [...]
}
```

### 5. View Cache Statistics

```bash
curl "http://localhost:8080/api/stats"
```

Response:
```json
{
  "aggregated": {
    "hits": 15,
    "misses": 5,
    "hitRate": "75.00%",
    "estimatedCostSaved": "$0.03"
  },
  "namespaces": {
    "qa": { "hits": 10, "misses": 3, ... },
    "translation": { "hits": 5, "misses": 2, ... }
  }
}
```

### 6. Cache Eviction

```bash
# Clear entire QA namespace
curl -X DELETE "http://localhost:8080/api/cache/qa"

# Evict entries similar to a specific query
curl -X DELETE "http://localhost:8080/api/cache/evict-similar?q=capital%20of%20France"
```

## Cache Namespaces

The demo uses different namespaces with tailored configurations:

| Namespace | Similarity | TTL | Use Case |
|-----------|------------|-----|----------|
| `qa` | 0.85 | 24 hours | General Q&A responses |
| `code-help` | 0.90 | 1 hour | Code explanations (stricter matching) |
| `translation` | 0.88 | 7 days | Translations (stable content) |
| `summarization` | 0.92 | 12 hours | Text summaries (high precision) |

## Configuration Reference

```yaml
semantic-cache:
  # Embedding provider configuration
  embedding:
    provider: onnx                    # Options: onnx, openai
    onnx:
      model-name: ALL_MINILM_L6_V2   # Local model (no API key needed)
      model-path: ~/.cache/semantic-cache/models
    # openai:
    #   api-key: ${OPENAI_API_KEY}
    #   model: text-embedding-3-small

  # Storage backend configuration
  storage:
    type: in-memory                   # Options: in-memory, elasticsearch, redis
    # elasticsearch:
    #   uris: http://localhost:9200
    # redis:
    #   host: localhost
    #   port: 6379

  # Default cache settings
  defaults:
    similarity-threshold: 0.85        # Minimum similarity for cache hits
    ttl: PT24H                        # Time-to-live (ISO 8601 duration)

  # Cost tracking
  cost-tracking:
    enabled: true
    cost-per-api-call: 0.002          # Estimated cost per LLM API call

# Spring Actuator
management:
  endpoints:
    web:
      exposure:
        include: health,semanticcache
```

## Understanding Cache Behavior

### Response Time Indicates Cache Status

- **< 100ms** - Cache hit (instant response)
- **~1000ms** - Cache miss (simulated API latency)

### Semantic Similarity Matching

The cache uses vector embeddings to find semantically similar queries:

```
Query: "What is the capital of France?"
├── Exact match: "What is the capital of France?" → HIT
├── Similar (0.92): "What's France's capital city?" → HIT
├── Similar (0.87): "Tell me the capital of France" → HIT
└── Different (0.45): "What is the population of France?" → MISS
```

## Annotations Reference

### @SemanticCacheable

```java
@SemanticCacheable(
    namespace = "qa",           // Cache namespace
    similarity = 0.85,          // Minimum similarity threshold
    ttl = "PT24H"              // Time-to-live (ISO 8601)
)
public String answerQuestion(String question) {
    // Expensive LLM API call
}
```

### @SemanticCacheEvict

```java
// Clear entire namespace
@SemanticCacheEvict(namespace = "qa", allEntries = true)
public void clearCache() { }

// Evict similar entries
@SemanticCacheEvict(namespace = "qa", key = "#query", similarity = 0.85)
public void evictSimilar(String query) { }
```

## Docker Setup (Optional)

For Elasticsearch backend:

```bash
docker run -d --name elasticsearch \
  -p 9200:9200 \
  -e "discovery.type=single-node" \
  -e "xpack.security.enabled=false" \
  docker.elastic.co/elasticsearch/elasticsearch:8.11.0
```

## Troubleshooting

### ONNX Model Download

On first run, the ONNX embedding model downloads automatically (~90MB). If you see connection issues:

```bash
# Manually download to cache directory
mkdir -p ~/.cache/semantic-cache/models
# Model will be downloaded on first embedding request
```

### Elasticsearch Connection

If using Elasticsearch and connection fails:

1. Verify Elasticsearch is running: `curl http://localhost:9200`
2. Check the configured URI in `application.yml`
3. For Docker: ensure port 9200 is exposed

### Cache Not Working

1. Check similarity threshold isn't too high (try 0.80)
2. Verify the embedding provider is configured correctly
3. Check logs for cache miss reasons: `logging.level.io.github.jamalianpour.semanticcache=DEBUG`

## Learn More

- [Semantic LLM Cache Documentation](../README.md)
- [Spring Boot Starter Guide](../semantic-llm-cache-spring-boot-starter/README.md)
- [Embedding Providers](../semantic-llm-cache-embedding-onnx/README.md)

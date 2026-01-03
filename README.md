# Semantic LLM Cache

[![Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://openjdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-green.svg)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)
[![codecov](https://codecov.io/gh/jamalianpour/persian-utils/branch/main/graph/badge.svg)](https://codecov.io/gh/jamalianpour/persian-utils)

**Semantic caching library for Java and Spring Boot** that reduces LLM API costs and latency by reusing semantically similar responses.

Modern AI apps often make repeated calls to LLM services like OpenAI or Azure. Even when different users ask essentially the same thing in different words, each call can cost time and money. Semantic LLM Cache transforms queries into vector embeddings and uses similarity search to serve cached responses based on meaning, **not just exact text matches**.

> **Use Cases**: ChatGPT integrations, AI chatbots, FAQ systems, customer support automation, RAG applications, AI-powered search

## 🚀 Why Semantic Caching?

Traditional caching uses exact string matching — it only works when queries are identical. But users ask the same question in different ways:

| Query | Traditional Cache | Semantic Cache |
|-------|-------------------|----------------|
| "How do I reset my password?" | ✅ Hit (stored) | ✅ Hit |
| "What's the password reset process?" | ❌ Miss | ✅ Hit (92% similar) |
| "I forgot my password, help!" | ❌ Miss | ✅ Hit (89% similar) |

**Semantic LLM Cache** converts queries to vector embeddings and uses cosine similarity to find matches — returning cached responses for queries with the same *meaning*, not just the same text.

### 🌟 Benefits

- **Reduce LLM API costs** — Cache hits avoid expensive API calls ($0.01-0.10 per call)
- **Lower latency** — Cached responses return in ~5ms vs 1-5 seconds for API calls
- **Scale AI applications** — Handle more traffic without increasing API spend
- **Simple integration** — One annotation for Spring Boot, or use programmatically
- **Multiple storage backends** — In-Memory, Redis (RediSearch), Elasticsearch (vector search)
- **Multi-tenant isolation** — Context-aware caching with user/tenant isolation

## 📦 Quick Start

### 1. Add Dependencies

```xml
<dependency>
    <groupId>io.github.jamalianpour</groupId>
    <artifactId>semantic-llm-cache-spring-boot-starter</artifactId>
    <version>0.0.1</version>
</dependency>

<!-- Storage: memory, redis, or elasticsearch -->
<dependency>
    <groupId>io.github.jamalianpour</groupId>
    <artifactId>semantic-llm-cache-storage-memory</artifactId>
    <version>0.0.1</version>
</dependency>

<!-- Embeddings: openai, onnx (local), or ollama -->
<dependency>
    <groupId>io.github.jamalianpour</groupId>
    <artifactId>semantic-llm-cache-embedding-openai</artifactId>
    <version>0.0.1</version>
</dependency>
```

### ⚙️ 2. Configure
Set your preferred embedding provider, storage, and defaults:
```yaml
semantic-cache:
  embedding:
    provider: openai
    api-key: ${OPENAI_API_KEY}
  storage:
    type: memory
  defaults:
    similarity-threshold: 0.92
    ttl: 24h
```

### 3. Add the Annotation
Use a single annotation to enable semantic caching:
```java
@Service
public class ChatService {

    @SemanticCache(namespace = "chat", similarity = 0.92)
    public String chat(String message) {
        return openAiClient.complete(message);  // Only called on cache miss
    }
}
```

That's it! Similar queries now return cached responses automatically.

## Features

| Feature | Description |
|---------|-------------|
| **@SemanticCache annotation** | Declarative caching with Spring AOP |
| **Multi-level caching** | L1 exact-match + L2 semantic similarity |
| **Vector storage backends** | In-Memory, Redis (RediSearch), Elasticsearch |
| **Embedding providers** | OpenAI, Azure OpenAI, Ollama, ONNX (local/offline) |
| **Multi-tenant support** | Context-aware caching with user/tenant isolation |
| **Namespace isolation** | Separate caches with different thresholds and TTLs |
| **Cost tracking** | Monitor estimated savings via Spring Actuator |
| **Programmatic API** | Use without Spring, in any Java application |

## Modules

| Module | Description |
|--------|-------------|
| `semantic-llm-cache-core` | Core interfaces and cache implementation |
| `semantic-llm-cache-spring-boot-starter` | Spring Boot auto-configuration |
| `semantic-llm-cache-storage-memory` | In-memory vector storage (development) |
| `semantic-llm-cache-storage-redis` | Redis with RediSearch (production) |
| `semantic-llm-cache-storage-elasticsearch` | Elasticsearch 8.x (large scale) |
| `semantic-llm-cache-embedding-openai` | OpenAI, Azure OpenAI, Ollama embeddings |
| `semantic-llm-cache-embedding-onnx` | Local ONNX models (offline capable) |

## Configuration Examples

### Embedding Providers

```yaml
# OpenAI (recommended for quality)
semantic-cache:
  embedding:
    provider: openai
    api-key: ${OPENAI_API_KEY}
    model: text-embedding-3-small

# Azure OpenAI (enterprise)
semantic-cache:
  embedding:
    provider: azure
    api-key: ${AZURE_API_KEY}
    azure-endpoint: https://your-resource.openai.azure.com
    azure-deployment: your-embedding-deployment

# Ollama (self-hosted, free)
semantic-cache:
  embedding:
    provider: ollama
    model: nomic-embed-text
    ollama-base-url: http://localhost:11434

# ONNX (local, offline, free)
semantic-cache:
  embedding:
    provider: onnx
    onnx:
      pretrained-model: ALL_MINILM_L6_V2
```

### Storage Backends

```yaml
# In-Memory (development/testing)
semantic-cache:
  storage:
    type: memory

# Redis with RediSearch (production)
semantic-cache:
  storage:
    type: redis
    redis-uri: redis://localhost:6379

# Elasticsearch (large scale)
semantic-cache:
  storage:
    type: elasticsearch
    elasticsearch-uri: http://localhost:9200
```

### Per-Namespace Settings

```yaml
semantic-cache:
  defaults:
    similarity-threshold: 0.92
    ttl: 24h
  namespaces:
    faq:
      similarity-threshold: 0.95  # Stricter for FAQs
      ttl: 7d
    chat:
      similarity-threshold: 0.85  # More lenient for chat
      ttl: 4h
```

## Annotation Reference

### @SemanticCache

```java
@SemanticCache(
    namespace = "chat",           // Cache namespace
    similarity = 0.92,            // Similarity threshold (0.0-1.0)
    ttl = "24h",                  // Time to live
    key = "#message",             // SpEL for cache key
    contextKeys = {"#userId"},    // Multi-tenant isolation
    condition = "#msg.length()>10", // When to cache
    unless = "#result==null"      // Skip caching condition
)
public String chat(String message) { ... }
```

### @SemanticCacheEvict

```java
@SemanticCacheEvict(
    namespace = "faq",
    key = "#topic",
    similarity = 0.85,           // Evict similar entries
    allEntries = false           // Or clear entire namespace
)
public void updateFaq(String topic, String content) { ... }
```

## Programmatic Usage

Use without Spring Boot:

```java
// Create components
EmbeddingProvider embeddings = OpenAiEmbeddingFactory.create(apiKey);
VectorStorage storage = RedisVectorStorageFactory.create("redis://localhost:6379", 1536);

// Build cache
SemanticCache cache = SemanticCache.builder()
    .embeddingProvider(embeddings)
    .storage(storage)
    .config(CacheConfig.builder()
        .similarityThreshold(0.92)
        .ttl(Duration.ofHours(24))
        .build())
    .build();

// Use cache
cache.put("How do I reset my password?", "Go to Settings > Security...");

Optional<CacheHit> hit = cache.get("What's the password reset process?");
// hit.get().similarity() = 0.94, hit.get().response() = "Go to Settings > Security..."
```

## 📊 Monitoring

Spring Boot Actuator endpoint for cache statistics:

```bash
curl http://localhost:8080/actuator/semanticcache
```

```json
{
  "aggregated": {
    "hits": 1542,
    "misses": 238,
    "hitRate": "86.63%",
    "estimatedCostSaved": "$30.84"
  }
}
```

## 🐳 Optional: Docker Setup

```bash
# Redis Stack (includes RediSearch)
docker run -d --name redis-stack -p 6379:6379 redis/redis-stack:latest

# Elasticsearch
docker run -d --name elasticsearch -p 9200:9200 \
  -e "discovery.type=single-node" \
  -e "xpack.security.enabled=false" \
  docker.elastic.co/elasticsearch/elasticsearch:8.13.0

# Ollama (for local embeddings)
docker run -d --name ollama -p 11434:11434 ollama/ollama
docker exec ollama ollama pull nomic-embed-text
```

## 📖 Documentation

- [Getting Started](docs/0.getting-started.md) — Installation and first steps
- [Configuration Guide](docs/1.configuration.md) — All configuration options
- [Storage Backends](docs/2.storage-backends.md) — Redis, Elasticsearch, Memory
- [Embedding Providers](docs/3.embedding-providers.md) — OpenAI, ONNX, Ollama
- [Spring Boot Integration](docs/4.spring-boot-integration.md) — Annotations and AOP
- [Programmatic Usage](docs/5.programmatic-usage.md) — Non-Spring usage

## 🤝 Contributing

Contributions welcome! Open issues or submit PRs. Let’s make semantic caching for LLMs in Java even better.

## 📜 License

Apache License 2.0 — see [LICENSE](LICENSE) for details.

---

**Keywords**: semantic cache, LLM cache, vector cache, embedding cache, OpenAI cache, ChatGPT cache, Spring Boot cache, Redis vector search, Elasticsearch vector search, similarity search, cosine similarity, text embeddings, AI cost optimization, RAG cache, chatbot cache, Java LLM, Spring AI
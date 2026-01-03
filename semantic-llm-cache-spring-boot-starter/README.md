# Semantic LLM Cache - Spring Boot Starter

Autoconfiguration and annotations for Spring Boot integration.

## What It Does

Provides seamless Spring Boot integration:

- **Auto-configuration** - Automatic setup of cache, storage, and embedding
- **Annotations** - `@SemanticCacheable` and `@SemanticCacheEvict`
- **Actuator endpoint** - Monitor cache statistics
- **Context resolvers** - Multi-tenant and request-scoped caching

## Quick Start

### 1. Add Dependency

```xml
<dependency>
    <groupId>io.github.jamalianpour</groupId>
    <artifactId>semantic-llm-cache-spring-boot-starter</artifactId>
    <version>${version}</version>
</dependency>
```

### 2. Enable Semantic Cache

```java
@SpringBootApplication
@EnableSemanticCache
public class Application { }
```

### 3. Use Annotations

```java
@Service
public class QAService {

    @SemanticCacheable(namespace = "qa", similarity = 0.85)
    public String answer(String question) {
        // Expensive LLM API call
        return llmClient.complete(question);
    }
}
```

## Annotations

### @SemanticCacheable

Caches method results by semantic similarity.

```java
@SemanticCacheable(
    namespace = "qa",        // Cache namespace
    similarity = 0.85,       // Minimum similarity (0.0-1.0)
    ttl = "PT24H"           // Time-to-live (ISO 8601)
)
```

### @SemanticCacheEvict

Evicts cache entries.

```java
// Clear entire namespace
@SemanticCacheEvict(namespace = "qa", allEntries = true)

// Evict similar entries
@SemanticCacheEvict(namespace = "qa", key = "#query", similarity = 0.85)
```

## Configuration

```yaml
semantic-cache:
  embedding:
    provider: onnx                    # onnx, openai, azure-openai, ollama
  storage:
    type: in-memory                   # in-memory, elasticsearch, redis
  defaults:
    similarity-threshold: 0.85
    ttl: PT24H
  cost-tracking:
    enabled: true
    cost-per-api-call: 0.002
```

## Actuator Endpoint

Access cache statistics at `/actuator/semanticcache`:

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,semanticcache
```

```bash
curl http://localhost:8080/actuator/semanticcache
```

## Features

- **AOP-based** - Transparent caching via aspects
- **SpEL support** - Dynamic keys with Spring Expression Language
- **Multi-tenant** - Context resolvers for tenant isolation
- **Metrics** - Hit/miss rates, cost savings tracking

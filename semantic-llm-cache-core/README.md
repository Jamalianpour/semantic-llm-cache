# Semantic LLM Cache Core

Core module providing the fundamental interfaces and implementations for semantic caching.

## What It Does

This module defines the core abstractions for semantic caching:

- **SemanticCache** - Main cache interface for storing and retrieving entries by semantic similarity
- **SemanticCacheManager** - Manages multiple cache namespaces
- **EmbeddingProvider** - Interface for text-to-vector embedding providers
- **VectorStorage** - Interface for vector storage backends
- **SimilarityAlgorithm** - Interface for similarity computation

## Key Components

| Component | Description |
|-----------|-------------|
| `SemanticCache` | Core cache operations (get, put, evict) |
| `CacheConfig` | Configuration (TTL, similarity threshold, eviction policy) |
| `CacheStats` | Cache statistics (hits, misses, cost savings) |
| `CacheEntry` / `CacheHit` | Cache data structures |

### Similarity Algorithms

- **CosineSimilarity** - Default, measures angle between vectors
- **DotProductSimilarity** - Fast dot product computation
- **EuclideanSimilarity** - Distance-based similarity
- **ManhattanSimilarity** - L1 norm similarity

## Usage

```java
// Build a semantic cache
SemanticCache cache = new DefaultSemanticCacheBuilder()
    .embeddingProvider(embeddingProvider)
    .vectorStorage(vectorStorage)
    .similarityThreshold(0.85)
    .ttl(Duration.ofHours(24))
    .build();

// Store a response
cache.put("What is the capital of France?", "Paris is the capital of France.");

// Retrieve by semantic similarity
Optional<CacheHit> hit = cache.get("What's France's capital city?");
// Returns the cached response even though the query is different!
```

## Dependencies

This is the base module with minimal dependencies. Storage and embedding implementations are provided by separate modules.

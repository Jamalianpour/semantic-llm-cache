# Semantic LLM Cache - In-Memory Storage

In-memory vector storage implementation for development and testing.

## What It Does

Provides a simple, fast, in-memory storage backend for semantic cache vectors. Ideal for:

- Local development
- Unit testing
- Small-scale applications
- Prototyping

## How It Works

- Stores vectors in a `ConcurrentHashMap` for thread safety
- Performs brute-force similarity search (efficient for small datasets)
- Supports automatic TTL-based cleanup
- No external dependencies required

## Usage

```java
InMemoryStorageConfig config = InMemoryStorageConfig.builder()
    .dimensions(384)
    .maxSize(10000)
    .build();

VectorStorage storage = new InMemoryVectorStorage(config);
```

### With Spring Boot

```yaml
semantic-cache:
  storage:
    type: in-memory
```

## Configuration

| Option | Default | Description |
|--------|---------|-------------|
| `dimensions` | 384 | Vector dimensions (must match embedding model) |
| `maxSize` | 10000 | Maximum entries before eviction |

## Limitations

- Data is lost on application restart
- Not suitable for distributed deployments
- Memory-bound by JVM heap size
- Linear search complexity O(n)

For production use, consider [Elasticsearch](../semantic-llm-cache-storage-elasticsearch) or [Redis](../semantic-llm-cache-storage-redis) storage.

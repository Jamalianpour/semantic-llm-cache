# Semantic LLM Cache - Redis Storage

Redis-based vector storage using Redis Stack's vector search capabilities.

## What It Does

Stores cache vectors in Redis with:

- RediSearch vector similarity search
- Connection pooling for performance
- Native TTL support
- Health monitoring
- Low-latency operations

## How It Works

1. Uses Redis Stack's vector search module (RediSearch)
2. Stores vectors as Redis hashes with vector fields
3. Creates search indices for similarity queries
4. Leverages Redis TTL for automatic expiration

## Requirements

- Redis Stack 7.x (includes RediSearch with vector support)
- Or Redis with RediSearch module installed

## Usage

```java
RedisStorageConfig config = RedisStorageConfig.builder()
    .host("localhost")
    .port(6379)
    .dimensions(384)
    .build();

VectorStorage storage = new RedisVectorStorage(config);
```

### With Spring Boot

```yaml
semantic-cache:
  storage:
    type: redis
    redis:
      host: localhost
      port: 6379
      # password: yourpassword
```

## Configuration

| Option | Default | Description |
|--------|---------|-------------|
| `host` | `localhost` | Redis server host |
| `port` | 6379 | Redis server port |
| `password` | - | Redis password |
| `dimensions` | 384 | Vector dimensions |
| `poolSize` | 10 | Connection pool size |

## Docker Quick Start

```bash
docker run -d --name redis-stack \
  -p 6379:6379 \
  redis/redis-stack:latest
```

## Benefits

- Ultra-low latency (sub-millisecond)
- Built-in TTL support
- Connection pooling
- Horizontal scaling with Redis Cluster
- Memory-efficient vector storage

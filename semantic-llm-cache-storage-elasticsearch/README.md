# Semantic LLM Cache - Elasticsearch Storage

Production-ready vector storage using Elasticsearch's native vector search capabilities.

## What It Does

Stores cache vectors in Elasticsearch indices with:

- Native k-NN vector similarity search
- Automatic index management
- TTL-based document expiration
- Bulk operations for efficiency
- Health monitoring

## How It Works

1. Creates an index per cache namespace with dense vector mapping
2. Uses Elasticsearch's `dense_vector` field type with HNSW algorithm
3. Performs approximate nearest neighbor (ANN) search for fast retrieval
4. Automatically cleans expired documents

## Requirements

- Elasticsearch 8.x with vector search support
- Sufficient memory for vector indices

## Usage

```java
ElasticsearchStorageConfig config = ElasticsearchStorageConfig.builder()
    .uris("http://localhost:9200")
    .dimensions(384)
    .build();

VectorStorage storage = new ElasticsearchVectorStorage(config);
```

### With Spring Boot

```yaml
semantic-cache:
  storage:
    type: elasticsearch
    elasticsearch:
      uris: http://localhost:9200
      # username: elastic
      # password: changeme
```

## Configuration

| Option | Default | Description |
|--------|---------|-------------|
| `uris` | `http://localhost:9200` | Elasticsearch cluster URIs |
| `dimensions` | 384 | Vector dimensions |
| `indexPrefix` | `semantic-cache-` | Index name prefix |
| `username` | - | Basic auth username |
| `password` | - | Basic auth password |

## Docker Quick Start

```bash
docker run -d --name elasticsearch \
  -p 9200:9200 \
  -e "discovery.type=single-node" \
  -e "xpack.security.enabled=false" \
  docker.elastic.co/elasticsearch/elasticsearch:8.11.0
```

## Benefits

- Scalable to millions of vectors
- Persistent storage survives restarts
- Distributed across cluster nodes
- Sub-millisecond similarity search with HNSW

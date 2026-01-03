# Semantic LLM Cache - ONNX Embedding

Local embedding provider using ONNX Runtime. No API keys required.

## What It Does

Generates text embeddings locally using pre-trained transformer models:

- Runs entirely on your machine (CPU/GPU)
- No external API calls or costs
- Automatic model downloading and caching
- Thread-safe with optional embedding cache

## How It Works

1. Downloads the ONNX model on first use (~90MB)
2. Loads the model into ONNX Runtime
3. Tokenizes input text using the model's tokenizer
4. Runs inference to generate embedding vectors
5. Caches embeddings to avoid recomputation

## Available Models

### Sentence Transformers

| Model | Dimensions | Max Tokens | Best For |
|-------|------------|------------|----------|
| `ALL_MINILM_L6_V2` | 384 | 256 | Fast, general purpose (default) |
| `ALL_MPNET_BASE_V2` | 768 | 384 | Higher quality, slower |
| `PARAPHRASE_MINILM_L6_V2` | 384 | 128 | Paraphrase detection |

### BGE (BAAI General Embedding)

| Model | Dimensions | Max Tokens | Best For |
|-------|------------|------------|----------|
| `BGE_SMALL_EN` | 384 | 512 | Fast English embeddings |
| `BGE_BASE_EN` | 768 | 512 | Balanced quality/speed |
| `BGE_LARGE_EN` | 1024 | 512 | Highest quality English |
| `BGE_M3` | 1024 | 8192 | Multilingual, long context |

### E5 (Microsoft)

| Model | Dimensions | Max Tokens | Best For |
|-------|------------|------------|----------|
| `E5_SMALL_V2` | 384 | 512 | Fast, good quality |
| `E5_BASE_V2` | 768 | 512 | Balanced performance |

### Nomic

| Model | Dimensions | Max Tokens | Best For |
|-------|------------|------------|----------|
| `NOMIC_EMBED_TEXT_V1` | 768 | 8192 | Long document embedding |
| `NOMIC_EMBED_TEXT_V1_5` | 768 | 8192 | Improved long context |

### GTE (Alibaba)

| Model | Dimensions | Max Tokens | Best For |
|-------|------------|------------|----------|
| `GTE_SMALL` | 384 | 512 | Fast, multilingual |
| `GTE_BASE` | 768 | 512 | Better quality, multilingual |

## Usage

```java
OnnxEmbeddingProvider provider = OnnxEmbeddingProvider.builder()
    .model(PretrainedModel.ALL_MINILM_L6_V2)
    .modelPath("~/.cache/semantic-cache/models")
    .build();

float[] embedding = provider.embed("Hello world").vector();
```

### With Spring Boot

```yaml
semantic-cache:
  embedding:
    provider: onnx
    onnx:
      model-name: ALL_MINILM_L6_V2
      model-path: ~/.cache/semantic-cache/models
```

## Configuration

| Option | Default | Description |
|--------|---------|-------------|
| `model-name` | `ALL_MINILM_L6_V2` | Pretrained model to use |
| `model-path` | `~/.cache/semantic-cache/models` | Model download directory |

## Benefits

- **Zero cost** - No API fees
- **Privacy** - Data never leaves your machine
- **Offline** - Works without internet (after model download)
- **Fast** - Local inference, no network latency

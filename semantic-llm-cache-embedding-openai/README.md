# Semantic LLM Cache - OpenAI Embedding

Cloud-based embedding providers: OpenAI, Azure OpenAI, and Ollama.

## What It Does

Generates text embeddings using cloud APIs:

- **OpenAI** - Official OpenAI embedding models
- **Azure OpenAI** - Enterprise Azure-hosted OpenAI
- **Ollama** - Local LLM server with embedding support

## OpenAI

```java
OpenAiEmbeddingProvider provider = OpenAiEmbeddingProvider.builder()
    .apiKey("sk-...")
    .model(OpenAiModel.TEXT_EMBEDDING_3_SMALL)
    .build();
```

### Spring Boot Config

```yaml
semantic-cache:
  embedding:
    provider: openai
    openai:
      api-key: ${OPENAI_API_KEY}
      model: text-embedding-3-small
```

### Models

| Model | Dimensions | Cost |
|-------|------------|------|
| `text-embedding-3-small` | 1536 | $0.02/1M tokens |
| `text-embedding-3-large` | 3072 | $0.13/1M tokens |
| `text-embedding-ada-002` | 1536 | $0.10/1M tokens |

## Azure OpenAI

```java
AzureOpenAiEmbeddingProvider provider = AzureOpenAiEmbeddingProvider.builder()
    .endpoint("https://your-resource.openai.azure.com")
    .apiKey("your-api-key")
    .deploymentId("your-deployment")
    .build();
```

### Spring Boot Config

```yaml
semantic-cache:
  embedding:
    provider: azure-openai
    azure-openai:
      endpoint: https://your-resource.openai.azure.com
      api-key: ${AZURE_OPENAI_API_KEY}
      deployment-id: text-embedding-ada-002
```

## Ollama

For local LLM hosting with embedding support.

```java
OllamaEmbeddingProvider provider = OllamaEmbeddingProvider.builder()
    .baseUrl("http://localhost:11434")
    .model("nomic-embed-text")
    .build();
```

### Spring Boot Config

```yaml
semantic-cache:
  embedding:
    provider: ollama
    ollama:
      base-url: http://localhost:11434
      model: nomic-embed-text
```

## When to Use

| Provider | Best For |
|----------|----------|
| **OpenAI** | Production, high-quality embeddings |
| **Azure** | Enterprise, compliance requirements |
| **Ollama** | Self-hosted, privacy-sensitive |
| **ONNX** | Cost-sensitive, offline use |

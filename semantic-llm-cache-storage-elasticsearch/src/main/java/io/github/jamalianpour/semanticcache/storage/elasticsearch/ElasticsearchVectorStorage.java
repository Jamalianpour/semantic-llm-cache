package io.github.jamalianpour.semanticcache.storage.elasticsearch;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.bulk.BulkOperation;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import io.github.jamalianpour.semanticcache.core.exception.StorageException;
import io.github.jamalianpour.semanticcache.core.similarity.SimilarityResult;
import io.github.jamalianpour.semanticcache.core.storage.IndexConfig;
import io.github.jamalianpour.semanticcache.core.storage.StorageEntry;
import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.io.StringReader;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Elasticsearch vector storage implementation using kNN search.
 * Requires Elasticsearch 8.0+.
 */
public class ElasticsearchVectorStorage implements VectorStorage, AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(ElasticsearchVectorStorage.class);

    private final ElasticsearchStorageConfig config;
    private final RestClient restClient;
    private final ElasticsearchClient client;
    private final ObjectMapper objectMapper;
    private boolean indexCreated = false;

    /**
     * Creates a new ElasticsearchVectorStorage with the specified configuration.
     *
     * @param config The Elasticsearch storage configuration
     */
    public ElasticsearchVectorStorage(ElasticsearchStorageConfig config) {
        this.config = config;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());

        // Build REST client
        RestClientBuilder builder = RestClient.builder(HttpHost.create(config.uri()));

        // Configure timeouts
        builder.setRequestConfigCallback(requestConfigBuilder ->
                requestConfigBuilder
                        .setConnectTimeout((int) config.connectTimeout().toMillis())
                        .setSocketTimeout((int) config.socketTimeout().toMillis())
        );

        // Configure authentication
        if (config.username() != null && config.password() != null) {
            BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
            credentialsProvider.setCredentials(
                    AuthScope.ANY,
                    new UsernamePasswordCredentials(config.username(), config.password())
            );
            builder.setHttpClientConfigCallback(httpClientBuilder ->
                    httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider)
            );
        } else if (config.apiKey() != null) {
            builder.setDefaultHeaders(new org.apache.http.Header[]{
                    new org.apache.http.message.BasicHeader("Authorization", "ApiKey " + config.apiKey())
            });
        }

        this.restClient = builder.build();
        this.client = new ElasticsearchClient(
                new RestClientTransport(restClient, new JacksonJsonpMapper(objectMapper))
        );

        log.info("Initialized Elasticsearch vector storage: uri={}, index={}",
                config.uri(), config.indexName());

        // Try to create index on startup
        try {
            ensureIndexExists();
        } catch (Exception e) {
            log.warn("Could not create index on startup: {}. Will retry on first operation.", e.getMessage());
        }
    }

    @Override
    public void store(StorageEntry entry) {
        ensureIndexExists();

        try {
            CacheDocument document = toDocument(entry);

            client.index(i -> i
                    .index(config.indexName())
                    .id(entry.id())
                    .document(document)
            );

            log.debug("Stored entry: {}", entry.id());

        } catch (IOException e) {
            throw new StorageException("Failed to store entry: " + e.getMessage(), e);
        }
    }

    @Override
    public void storeBatch(List<StorageEntry> entries) {
        if (entries.isEmpty()) return;

        ensureIndexExists();

        try {
            List<BulkOperation> operations = entries.stream()
                    .map(entry -> BulkOperation.of(op -> op
                            .index(idx -> idx
                                    .index(config.indexName())
                                    .id(entry.id())
                                    .document(toDocument(entry))
                            )
                    ))
                    .collect(Collectors.toList());

            BulkResponse response = client.bulk(b -> b.operations(operations));

            if (response.errors()) {
                log.warn("Bulk indexing had errors");
                response.items().stream()
                        .filter(item -> item.error() != null)
                        .forEach(item -> log.warn("Error for {}: {}",
                                item.id(), item.error().reason()));
            }

            log.debug("Stored {} entries in batch", entries.size());

        } catch (IOException e) {
            throw new StorageException("Failed to store batch: " + e.getMessage(), e);
        }
    }

    @Override
    public List<SimilarityResult> search(float[] queryVector, int topK, double minSimilarity) {
        return search(queryVector, topK, minSimilarity, null, null);
    }

    @Override
    public List<SimilarityResult> search(float[] queryVector, int topK, double minSimilarity, String namespace) {
        return search(queryVector, topK, minSimilarity, namespace, null);
    }

    @Override
    public List<SimilarityResult> search(float[] queryVector, int topK, double minSimilarity, String namespace, String contextHash) {
        ensureIndexExists();

        try {
            // Build filter query
            List<Query> filters = new ArrayList<>();

            if (namespace != null && !namespace.isEmpty()) {
                filters.add(Query.of(q -> q.term(t -> t
                        .field("namespace")
                        .value(namespace)
                )));
            }

            if (contextHash != null && !contextHash.isEmpty()) {
                // Match either the specific context or empty context
                filters.add(Query.of(q -> q.bool(b -> b
                        .should(Query.of(sq -> sq.term(t -> t
                                .field("context_hash")
                                .value(contextHash)
                        )))
                        .should(Query.of(sq -> sq.term(t -> t
                                .field("context_hash")
                                .value("")
                        )))
                        .minimumShouldMatch("1")
                )));
            }

            // Add expiration filter
            filters.add(Query.of(q -> q.bool(b -> b
                    .should(Query.of(sq -> sq.bool(bb -> bb
                            .mustNot(Query.of(mn -> mn.exists(e -> e.field("expires_at"))))
                    )))
                    .should(Query.of(sq -> sq.range(r -> r
                            .untyped(u -> u
                                    .field("expires_at")
                                    .gte(co.elastic.clients.json.JsonData.of(Instant.now().toEpochMilli()))
                            )
                    )))
                    .minimumShouldMatch("1")
            )));

            // Build kNN query
            List<Float> queryVectorList = toFloatList(queryVector);

            SearchResponse<CacheDocument> response = client.search(s -> {
                        s.index(config.indexName())
                                .knn(k -> k
                                        .field("embedding")
                                        .queryVector(queryVectorList)
                                        .k(topK)
                                        .numCandidates(config.numCandidates())
                                );

                        if (!filters.isEmpty()) {
                            s.query(q -> q.bool(b -> b.filter(filters)));
                        }

                        return s.size(topK);
                    },
                    CacheDocument.class
            );

            // Convert to results, filtering by minimum similarity
            List<SimilarityResult> results = new ArrayList<>();

            for (Hit<CacheDocument> hit : response.hits().hits()) {
                double similarity = hit.score() != null ? hit.score() : 0.0;

                // For cosine similarity in ES, score is already similarity
                if (similarity >= minSimilarity && hit.source() != null) {
                    CacheDocument doc = hit.source();
                    results.add(new SimilarityResult(
                            doc.getId(),
                            doc.getQuery(),
                            doc.getResponse(),
                            similarity,
                            doc.getMetadata() != null ? doc.getMetadata() : Map.of()
                    ));
                }
            }

            return results;

        } catch (IOException e) {
            throw new StorageException("Search failed: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<StorageEntry> get(String id) {
        try {
            GetResponse<CacheDocument> response = client.get(g -> g
                            .index(config.indexName())
                            .id(id),
                    CacheDocument.class
            );

            if (response.found() && response.source() != null) {
                return Optional.of(toStorageEntry(response.source()));
            }

            return Optional.empty();

        } catch (IOException e) {
            throw new StorageException("Failed to get entry: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String id) {
        try {
            client.delete(d -> d
                    .index(config.indexName())
                    .id(id)
            );
            log.debug("Deleted entry: {}", id);

        } catch (IOException e) {
            throw new StorageException("Failed to delete entry: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteAll(Collection<String> ids) {
        if (ids.isEmpty()) return;

        try {
            List<BulkOperation> operations = ids.stream()
                    .map(id -> BulkOperation.of(op -> op
                            .delete(d -> d
                                    .index(config.indexName())
                                    .id(id)
                            )
                    ))
                    .collect(Collectors.toList());

            client.bulk(b -> b.operations(operations));
            log.debug("Deleted {} entries", ids.size());

        } catch (IOException e) {
            throw new StorageException("Failed to delete entries: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteNamespace(String namespace) {
        try {
            client.deleteByQuery(d -> d
                    .index(config.indexName())
                    .query(q -> q.term(t -> t
                            .field("namespace")
                            .value(namespace)
                    ))
            );
            log.info("Deleted entries from namespace: {}", namespace);

        } catch (IOException e) {
            throw new StorageException("Failed to delete namespace: " + e.getMessage(), e);
        }
    }

    @Override
    public void clear() {
        try {
            // Delete and recreate index
            boolean exists = client.indices().exists(e -> e.index(config.indexName())).value();
            if (exists) {
                client.indices().delete(d -> d.index(config.indexName()));
            }
            indexCreated = false;
            ensureIndexExists();
            log.info("Cleared all entries");

        } catch (IOException e) {
            throw new StorageException("Failed to clear storage: " + e.getMessage(), e);
        }
    }

    @Override
    public long count() {
        try {
            CountResponse response = client.count(c -> c.index(config.indexName()));
            return response.count();

        } catch (IOException e) {
            return 0;
        }
    }

    @Override
    public long count(String namespace) {
        try {
            CountResponse response = client.count(c -> c
                    .index(config.indexName())
                    .query(q -> q.term(t -> t
                            .field("namespace")
                            .value(namespace)
                    ))
            );
            return response.count();

        } catch (IOException e) {
            return 0;
        }
    }

    @Override
    public void createIndex(IndexConfig indexConfig) {
        createIndexInternal();
    }

    @Override
    public boolean isAvailable() {
        try {
            return client.ping().value();
        } catch (Exception e) {
            return false;
        }
    }

    private void ensureIndexExists() {
        if (!indexCreated) {
            createIndexInternal();
        }
    }

    private synchronized void createIndexInternal() {
        if (indexCreated) return;

        try {
            // Check if index exists
            boolean exists = client.indices()
                    .exists(e -> e.index(config.indexName()))
                    .value();

            if (exists) {
                indexCreated = true;
                log.debug("Index {} already exists", config.indexName());
                return;
            }

            // Create index with mappings
            String mappings = buildMappings();

            client.indices().create(c -> c
                    .index(config.indexName())
                    .settings(s -> s
                            .numberOfShards(String.valueOf(config.numberOfShards()))
                            .numberOfReplicas(String.valueOf(config.numberOfReplicas()))
                    )
                    .withJson(new StringReader(mappings))
            );

            indexCreated = true;
            log.info("Created Elasticsearch index: {}", config.indexName());

        } catch (IOException e) {
            throw new StorageException("Failed to create index: " + e.getMessage(), e);
        }
    }

    private String buildMappings() {
        return String.format("""
                        {
                            "mappings": {
                                "properties": {
                                    "id": { "type": "keyword" },
                                    "query": { "type": "text" },
                                    "response": { "type": "text", "index": false },
                                    "embedding": {
                                        "type": "dense_vector",
                                        "dims": %d,
                                        "index": true,
                                        "similarity": "%s",
                                        "index_options": {
                                            "type": "hnsw",
                                            "m": %d,
                                            "ef_construction": %d
                                        }
                                    },
                                    "namespace": { "type": "keyword" },
                                    "context_hash": { "type": "keyword" },
                                    "metadata": { "type": "object", "enabled": false },
                                    "created_at": { "type": "date" },
                                    "expires_at": { "type": "date" }
                                }
                            }
                        }
                        """,
                config.dimensions(),
                config.similarityMetric().getValue(),
                config.hnswM(),
                config.hnswEfConstruction()
        );
    }

    private CacheDocument toDocument(StorageEntry entry) {
        return CacheDocument.builder()
                .id(entry.id())
                .query(entry.query())
                .response(entry.response())
                .embedding(toFloatList(entry.vector()))
                .namespace(entry.namespace())
                .contextHash(entry.contextHash() != null ? entry.contextHash() : "")
                .metadata(entry.metadata())
                .createdAt(entry.createdAt())
                .expiresAt(entry.expiresAt())
                .build();
    }

    private StorageEntry toStorageEntry(CacheDocument doc) {
        return StorageEntry.builder()
                .id(doc.getId())
                .query(doc.getQuery())
                .response(doc.getResponse())
                .vector(toFloatArray(doc.getEmbedding()))
                .namespace(doc.getNamespace())
                .contextHash(doc.getContextHash())
                .metadata(doc.getMetadata())
                .createdAt(doc.getCreatedAt())
                .expiresAt(doc.getExpiresAt())
                .build();
    }

    private List<Float> toFloatList(float[] array) {
        List<Float> list = new ArrayList<>(array.length);
        for (float f : array) {
            list.add(f);
        }
        return list;
    }

    private float[] toFloatArray(List<Float> list) {
        float[] array = new float[list.size()];
        for (int i = 0; i < list.size(); i++) {
            array[i] = list.get(i);
        }
        return array;
    }

    @Override
    public void close() {
        try {
            restClient.close();
            log.info("Elasticsearch connection closed");
        } catch (IOException e) {
            log.warn("Error closing Elasticsearch connection: {}", e.getMessage());
        }
    }
}
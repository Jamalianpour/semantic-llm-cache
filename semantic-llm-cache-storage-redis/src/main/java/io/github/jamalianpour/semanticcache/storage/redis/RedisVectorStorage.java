package io.github.jamalianpour.semanticcache.storage.redis;

import io.github.jamalianpour.semanticcache.core.exception.StorageException;
import io.github.jamalianpour.semanticcache.core.similarity.SimilarityResult;
import io.github.jamalianpour.semanticcache.core.storage.IndexConfig;
import io.github.jamalianpour.semanticcache.core.storage.StorageEntry;
import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.api.sync.RedisCommands;
import io.lettuce.core.codec.StringCodec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.time.Instant;
import java.util.*;

/**
 * Redis vector storage implementation using RediSearch.
 */
public class RedisVectorStorage implements VectorStorage, AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(RedisVectorStorage.class);

    private final RedisStorageConfig config;
    private final RedisClient client;
    private final StatefulRedisConnection<String, String> connection;
    private final RedisCommands<String, String> commands;
    private boolean indexCreated = false;

    /**
     * Creates a new RedisVectorStorage with the specified configuration.
     *
     * @param config The Redis storage configuration
     */
    public RedisVectorStorage(RedisStorageConfig config) {
        this.config = config;
        this.client = RedisClient.create(RedisURI.create(config.uri()));
        this.connection = client.connect(StringCodec.UTF8);
        this.commands = connection.sync();

        log.info("Initialized Redis vector storage: uri={}, index={}", config.uri(), config.indexName());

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

        String key = buildKey(entry.id());
        Map<String, String> hash = new HashMap<>();

        hash.put("id", entry.id());
        hash.put("query", entry.query());
        hash.put("response", entry.response());
        hash.put("namespace", entry.namespace());
        hash.put("contextHash", entry.contextHash() != null ? entry.contextHash() : "");
        hash.put("createdAt", String.valueOf(entry.createdAt().toEpochMilli()));

        if (entry.expiresAt() != null) {
            hash.put("expiresAt", String.valueOf(entry.expiresAt().toEpochMilli()));
        }

        // Store metadata as JSON-like string
        if (entry.metadata() != null && !entry.metadata().isEmpty()) {
            hash.put("metadata", encodeMetadata(entry.metadata()));
        }

        // Store vector as blob
        hash.put("vector", encodeVector(entry.vector()));

        commands.hset(key, hash);

        // Set TTL if expiration is specified
        if (entry.expiresAt() != null) {
            long ttlSeconds = entry.expiresAt().getEpochSecond() - Instant.now().getEpochSecond();
            if (ttlSeconds > 0) {
                commands.expire(key, ttlSeconds);
            }
        }

        log.debug("Stored entry: {}", entry.id());
    }

    @Override
    public void storeBatch(List<StorageEntry> entries) {
        for (StorageEntry entry : entries) {
            store(entry);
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
            StringBuilder filterQuery = new StringBuilder("*");
            List<String> filters = new ArrayList<>();

            if (namespace != null && !namespace.isEmpty()) {
                filters.add("@namespace:{" + escapeTag(namespace) + "}");
            }

            if (contextHash != null && !contextHash.isEmpty()) {
                filters.add("(@contextHash:{" + escapeTag(contextHash) + "} | @contextHash:{\"\"})");
            }

            if (!filters.isEmpty()) {
                filterQuery = new StringBuilder("(").append(String.join(" ", filters)).append(")");
            }

            // Build KNN query
            // FT.SEARCH index "filter=>[KNN topK @vector $blob AS score]" PARAMS 2 blob <vector_bytes> SORTBY score DIALECT 2
            String vectorBlob = encodeVector(queryVector);

            String query = String.format("%s=>[KNN %d @vector $BLOB AS vector_score]",
                    filterQuery, topK * 2); // Request more to filter by similarity

            List<Object> result = executeSearch(query, vectorBlob, topK * 2);

            return parseSearchResults(result, minSimilarity, topK);

        } catch (Exception e) {
            log.error("Search failed: {}", e.getMessage(), e);
            throw new StorageException("Search failed: " + e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    private List<Object> executeSearch(String query, String vectorBlob, int limit) {
        // Execute FT.SEARCH command
        // FT.SEARCH index query PARAMS 2 BLOB <blob> SORTBY vector_score LIMIT 0 <limit> DIALECT 2
        Object result = commands.dispatch(
                io.lettuce.core.protocol.CommandType.valueOf("FT.SEARCH"),
                new io.lettuce.core.output.ArrayOutput<>(StringCodec.UTF8),
                new io.lettuce.core.protocol.CommandArgs<>(StringCodec.UTF8)
                        .add(config.indexName())
                        .add(query)
                        .add("PARAMS").add("2").add("BLOB").add(vectorBlob)
                        .add("SORTBY").add("vector_score")
                        .add("LIMIT").add("0").add(String.valueOf(limit))
                        .add("DIALECT").add("2")
        );

        return (List<Object>) result;
    }

    private List<SimilarityResult> parseSearchResults(List<Object> result, double minSimilarity, int topK) {
        List<SimilarityResult> results = new ArrayList<>();

        if (result == null || result.isEmpty()) {
            return results;
        }

        // First element is total count
        int startIndex = 1;

        // Parse document results (key, fields pairs)
        for (int i = startIndex; i < result.size() && results.size() < topK; i += 2) {
            if (i + 1 >= result.size()) break;

            String key = (String) result.get(i);
            @SuppressWarnings("unchecked")
            List<Object> fields = (List<Object>) result.get(i + 1);

            Map<String, String> fieldMap = parseFields(fields);

            // Parse score (for COSINE, RediSearch returns distance, we need to convert)
            double score = parseScore(fieldMap.get("vector_score"));
            double similarity = convertToSimilarity(score);

            if (similarity >= minSimilarity) {
                results.add(new SimilarityResult(
                        fieldMap.get("id"),
                        fieldMap.get("query"),
                        fieldMap.get("response"),
                        similarity,
                        decodeMetadata(fieldMap.get("metadata"))
                ));
            }
        }

        return results;
    }

    private Map<String, String> parseFields(List<Object> fields) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < fields.size() - 1; i += 2) {
            String fieldName = (String) fields.get(i);
            String fieldValue = (String) fields.get(i + 1);
            map.put(fieldName, fieldValue);
        }
        return map;
    }

    private double parseScore(String scoreStr) {
        if (scoreStr == null) return 1.0;
        try {
            return Double.parseDouble(scoreStr);
        } catch (NumberFormatException e) {
            return 1.0;
        }
    }

    private double convertToSimilarity(double distance) {
        // For COSINE distance metric in RediSearch:
        // distance = 1 - cosine_similarity
        // So similarity = 1 - distance
        return Math.max(0, 1 - distance);
    }

    @Override
    public Optional<StorageEntry> get(String id) {
        String key = buildKey(id);
        Map<String, String> hash = commands.hgetall(key);

        if (hash == null || hash.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(buildStorageEntry(hash));
    }

    @Override
    public void delete(String id) {
        String key = buildKey(id);
        commands.del(key);
        log.debug("Deleted entry: {}", id);
    }

    @Override
    public void deleteAll(Collection<String> ids) {
        if (ids.isEmpty()) return;

        String[] keys = ids.stream()
                .map(this::buildKey)
                .toArray(String[]::new);
        commands.del(keys);
        log.debug("Deleted {} entries", ids.size());
    }

    @Override
    public void deleteNamespace(String namespace) {
        // Use SCAN to find all keys in namespace and delete them
        try {
            String pattern = config.keyPrefix() + "*";
            io.lettuce.core.ScanCursor cursor = io.lettuce.core.ScanCursor.INITIAL;
            List<String> keysToDelete = new ArrayList<>();

            do {
                io.lettuce.core.KeyScanCursor<String> scanResult = commands.scan(cursor,
                        io.lettuce.core.ScanArgs.Builder.matches(pattern).limit(1000));
                cursor = scanResult;

                for (String key : scanResult.getKeys()) {
                    String ns = commands.hget(key, "namespace");
                    if (namespace.equals(ns)) {
                        keysToDelete.add(key);
                    }
                }
            } while (!cursor.isFinished());

            if (!keysToDelete.isEmpty()) {
                commands.del(keysToDelete.toArray(new String[0]));
                log.info("Deleted {} entries from namespace: {}", keysToDelete.size(), namespace);
            }
        } catch (Exception e) {
            log.error("Failed to delete namespace: {}", e.getMessage());
            throw new StorageException("Failed to delete namespace", e);
        }
    }

    @Override
    public void clear() {
        try {
            // Drop and recreate index
            try {
                commands.dispatch(
                        io.lettuce.core.protocol.CommandType.valueOf("FT.DROPINDEX"),
                        new io.lettuce.core.output.StatusOutput<>(StringCodec.UTF8),
                        new io.lettuce.core.protocol.CommandArgs<>(StringCodec.UTF8)
                                .add(config.indexName())
                                .add("DD") // Delete documents too
                );
            } catch (Exception e) {
                // Index might not exist
            }

            indexCreated = false;
            log.info("Cleared all entries");
        } catch (Exception e) {
            throw new StorageException("Failed to clear storage", e);
        }
    }

    @Override
    public long count() {
        try {
            @SuppressWarnings("unchecked")
            List<Object> info = (List<Object>) commands.dispatch(
                    io.lettuce.core.protocol.CommandType.valueOf("FT.INFO"),
                    new io.lettuce.core.output.ArrayOutput<>(StringCodec.UTF8),
                    new io.lettuce.core.protocol.CommandArgs<>(StringCodec.UTF8)
                            .add(config.indexName())
            );

            // Find num_docs in info result
            for (int i = 0; i < info.size() - 1; i += 2) {
                if ("num_docs".equals(info.get(i))) {
                    return Long.parseLong((String) info.get(i + 1));
                }
            }
            return 0;
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    public long count(String namespace) {
        try {
            @SuppressWarnings("unchecked")
            List<Object> result = (List<Object>) commands.dispatch(
                    io.lettuce.core.protocol.CommandType.valueOf("FT.SEARCH"),
                    new io.lettuce.core.output.ArrayOutput<>(StringCodec.UTF8),
                    new io.lettuce.core.protocol.CommandArgs<>(StringCodec.UTF8)
                            .add(config.indexName())
                            .add("@namespace:{" + escapeTag(namespace) + "}")
                            .add("LIMIT").add("0").add("0")
            );

            if (result != null && !result.isEmpty()) {
                return ((Number) result.get(0)).longValue();
            }
            return 0;
        } catch (Exception e) {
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
            return "PONG".equals(commands.ping());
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
            // Check if index already exists
            try {
                commands.dispatch(
                        io.lettuce.core.protocol.CommandType.valueOf("FT.INFO"),
                        new io.lettuce.core.output.ArrayOutput<>(StringCodec.UTF8),
                        new io.lettuce.core.protocol.CommandArgs<>(StringCodec.UTF8)
                                .add(config.indexName())
                );
                indexCreated = true;
                log.debug("Index {} already exists", config.indexName());
                return;
            } catch (Exception e) {
                // Index doesn't exist, create it
            }

            // Build FT.CREATE command
            io.lettuce.core.protocol.CommandArgs<String, String> args =
                    new io.lettuce.core.protocol.CommandArgs<>(StringCodec.UTF8)
                            .add(config.indexName())
                            .add("ON").add("HASH")
                            .add("PREFIX").add("1").add(config.keyPrefix())
                            .add("SCHEMA")
                            .add("id").add("TAG")
                            .add("query").add("TEXT")
                            .add("response").add("TEXT").add("NOINDEX")
                            .add("namespace").add("TAG")
                            .add("contextHash").add("TAG")
                            .add("createdAt").add("NUMERIC").add("SORTABLE")
                            .add("vector").add("VECTOR");

            // Add vector algorithm specific params
            if (config.indexAlgorithm() == RedisStorageConfig.IndexAlgorithm.HNSW) {
                args.add("HNSW").add("10")
                        .add("TYPE").add("FLOAT32")
                        .add("DIM").add(String.valueOf(config.dimensions()))
                        .add("DISTANCE_METRIC").add(config.distanceMetric().name())
                        .add("M").add(String.valueOf(config.hnswM()))
                        .add("EF_CONSTRUCTION").add(String.valueOf(config.hnswEfConstruction()));
            } else {
                args.add("FLAT").add("6")
                        .add("TYPE").add("FLOAT32")
                        .add("DIM").add(String.valueOf(config.dimensions()))
                        .add("DISTANCE_METRIC").add(config.distanceMetric().name());
            }

            commands.dispatch(
                    io.lettuce.core.protocol.CommandType.valueOf("FT.CREATE"),
                    new io.lettuce.core.output.StatusOutput<>(StringCodec.UTF8),
                    args
            );

            indexCreated = true;
            log.info("Created RediSearch index: {}", config.indexName());

        } catch (Exception e) {
            throw new StorageException("Failed to create index: " + e.getMessage(), e);
        }
    }

    private String buildKey(String id) {
        return config.keyPrefix() + id;
    }

    private String encodeVector(float[] vector) {
        ByteBuffer buffer = ByteBuffer.allocate(vector.length * 4);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        for (float v : vector) {
            buffer.putFloat(v);
        }
        return Base64.getEncoder().encodeToString(buffer.array());
    }

    private float[] decodeVector(String encoded) {
        byte[] bytes = Base64.getDecoder().decode(encoded);
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        float[] vector = new float[bytes.length / 4];
        for (int i = 0; i < vector.length; i++) {
            vector[i] = buffer.getFloat();
        }
        return vector;
    }

    private String encodeMetadata(Map<String, String> metadata) {
        if (metadata == null || metadata.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : metadata.entrySet()) {
            if (sb.length() > 0) sb.append(";");
            sb.append(entry.getKey()).append("=").append(entry.getValue());
        }
        return sb.toString();
    }

    private Map<String, String> decodeMetadata(String encoded) {
        Map<String, String> metadata = new HashMap<>();
        if (encoded == null || encoded.isEmpty()) return metadata;
        for (String pair : encoded.split(";")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                metadata.put(kv[0], kv[1]);
            }
        }
        return metadata;
    }

    private String escapeTag(String value) {
        // Escape special characters for TAG fields
        return value.replace("-", "\\-")
                .replace(":", "\\:")
                .replace(" ", "\\ ");
    }

    private StorageEntry buildStorageEntry(Map<String, String> hash) {
        return StorageEntry.builder()
                .id(hash.get("id"))
                .query(hash.get("query"))
                .response(hash.get("response"))
                .vector(decodeVector(hash.get("vector")))
                .namespace(hash.get("namespace"))
                .contextHash(hash.get("contextHash"))
                .metadata(decodeMetadata(hash.get("metadata")))
                .createdAt(Instant.ofEpochMilli(Long.parseLong(hash.getOrDefault("createdAt", "0"))))
                .expiresAt(hash.containsKey("expiresAt")
                        ? Instant.ofEpochMilli(Long.parseLong(hash.get("expiresAt")))
                        : null)
                .build();
    }

    @Override
    public void close() {
        try {
            connection.close();
            client.shutdown();
            log.info("Redis connection closed");
        } catch (Exception e) {
            log.warn("Error closing Redis connection: {}", e.getMessage());
        }
    }
}
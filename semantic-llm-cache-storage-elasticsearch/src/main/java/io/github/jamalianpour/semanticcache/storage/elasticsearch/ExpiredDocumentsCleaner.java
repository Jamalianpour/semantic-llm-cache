package io.github.jamalianpour.semanticcache.storage.elasticsearch;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.DeleteByQueryResponse;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import org.apache.http.HttpHost;
import org.elasticsearch.client.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * A background service that periodically removes expired documents from an Elasticsearch index.
 * This cleaner runs on a scheduled basis to maintain storage efficiency by automatically
 * removing documents that have exceeded their expiration time.
 *
 * <p>Example usage:
 * <pre>{@code
 * // Create and start the cleaner
 * ExpiredDocumentsCleaner cleaner = new ExpiredDocumentsCleaner(
 *     "http://localhost:9200",  // Elasticsearch URI
 *     "cache-index"             // Index name
 * );
 * cleaner.start(5);  // Run every 5 minutes
 *
 * // Later, when shutting down
 * cleaner.close();
 * }</pre>
 * </p>
 */
public class ExpiredDocumentsCleaner implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(ExpiredDocumentsCleaner.class);

    private final RestClient restClient;
    private final ElasticsearchClient client;
    private final String indexName;
    private final ScheduledExecutorService scheduler;

    /**
     * Creates a new instance of ExpiredDocumentsCleaner.
     *
     * @param uri the Elasticsearch server URI (e.g., "http://localhost:9200")
     * @param indexName the name of the index to clean
     * @throws NullPointerException if uri or indexName is null
     * @throws IllegalArgumentException if uri is not a valid URL
     */
    public ExpiredDocumentsCleaner(String uri, String indexName) {
        this.indexName = indexName;
        this.restClient = RestClient.builder(HttpHost.create(uri)).build();
        this.client = new ElasticsearchClient(
                new RestClientTransport(restClient, new JacksonJsonpMapper())
        );
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "es-cache-cleaner");
            t.setDaemon(true);
            return t;
        });
    }

    /**
     * Starts the scheduled cleanup process with the specified interval.
     * The first cleanup will run after the specified interval, and then
     * repeatedly after each interval.
     *
     * @param intervalMinutes the interval between cleanup runs in minutes (must be positive)
     * @throws IllegalArgumentException if intervalMinutes is not positive
     */
    public void start(long intervalMinutes) {
        scheduler.scheduleAtFixedRate(
                this::cleanExpired,
                intervalMinutes,
                intervalMinutes,
                TimeUnit.MINUTES
        );
        log.info("Started expired documents cleaner with {}min interval", intervalMinutes);
    }

    /**
     * Performs an immediate cleanup of expired documents.
     * This method deletes all documents where the 'expires_at' field is in the past.
     *
     * @return the number of deleted documents, or 0 if an error occurred
     */
    public long cleanExpired() {
        try {
            DeleteByQueryResponse response = client.deleteByQuery(d -> d
                    .index(indexName)
                    .query(q -> q.range(r -> r
                            .untyped(u -> u
                                    .field("expires_at")
                                    .lt(co.elastic.clients.json.JsonData.of(Instant.now().toEpochMilli()))
                            )
                    ))
            );

            long deleted = response.deleted() != null ? response.deleted() : 0;
            if (deleted > 0) {
                log.info("Cleaned {} expired documents", deleted);
            }
            return deleted;

        } catch (IOException e) {
            log.error("Failed to clean expired documents: {}", e.getMessage());
            return 0;
        }
    }

    /**
     * Stops the scheduled cleanup and releases all resources.
     * This method will wait up to 5 seconds for the current cleanup to complete.
     * Any pending tasks will be discarded.
     */
    @Override
    public void close() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
            restClient.close();
        } catch (Exception e) {
            scheduler.shutdownNow();
        }
        log.info("Expired documents cleaner stopped");
    }
}
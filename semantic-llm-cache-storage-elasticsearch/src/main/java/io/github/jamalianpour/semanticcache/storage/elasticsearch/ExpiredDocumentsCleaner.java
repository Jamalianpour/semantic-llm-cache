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
 * Scheduled cleaner for expired documents.
 */
public class ExpiredDocumentsCleaner implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(ExpiredDocumentsCleaner.class);

    private final RestClient restClient;
    private final ElasticsearchClient client;
    private final String indexName;
    private final ScheduledExecutorService scheduler;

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
     * Start scheduled cleanup.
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
     * Clean expired documents manually.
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
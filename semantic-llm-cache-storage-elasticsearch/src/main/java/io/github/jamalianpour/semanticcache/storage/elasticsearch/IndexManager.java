package io.github.jamalianpour.semanticcache.storage.elasticsearch;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.indices.GetIndexResponse;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import org.apache.http.HttpHost;
import org.elasticsearch.client.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;

/**
 * Utility for managing Elasticsearch indices.
 */
public class IndexManager implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(IndexManager.class);

    private final RestClient restClient;
    private final ElasticsearchClient client;

    public IndexManager(String uri) {
        this.restClient = RestClient.builder(HttpHost.create(uri)).build();
        this.client = new ElasticsearchClient(
                new RestClientTransport(restClient, new JacksonJsonpMapper())
        );
    }

    /**
     * Check if index exists.
     */
    public boolean indexExists(String indexName) throws IOException {
        return client.indices().exists(e -> e.index(indexName)).value();
    }

    /**
     * Delete an index.
     */
    public void deleteIndex(String indexName) throws IOException {
        if (indexExists(indexName)) {
            client.indices().delete(d -> d.index(indexName));
            log.info("Deleted index: {}", indexName);
        }
    }

    /**
     * Get index info.
     */
    public Map<String, ?> getIndexInfo(String indexName) throws IOException {
        GetIndexResponse response = client.indices().get(g -> g.index(indexName));
        return response.result();
    }

    /**
     * Refresh index (make recent changes searchable).
     */
    public void refresh(String indexName) throws IOException {
        client.indices().refresh(r -> r.index(indexName));
    }

    /**
     * Force merge for optimization.
     */
    public void optimize(String indexName, int maxSegments) throws IOException {
        client.indices().forcemerge(f -> f
                .index(indexName)
                .maxNumSegments((long) maxSegments)
        );
        log.info("Optimized index {} to {} segments", indexName, maxSegments);
    }

    @Override
    public void close() throws IOException {
        restClient.close();
    }
}
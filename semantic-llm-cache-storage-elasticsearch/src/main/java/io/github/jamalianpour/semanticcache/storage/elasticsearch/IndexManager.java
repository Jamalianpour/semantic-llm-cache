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

    /**
     * Creates a new IndexManager for the specified Elasticsearch URI.
     *
     * @param uri The Elasticsearch server URI
     */
    public IndexManager(String uri) {
        this.restClient = RestClient.builder(HttpHost.create(uri)).build();
        this.client = new ElasticsearchClient(
                new RestClientTransport(restClient, new JacksonJsonpMapper())
        );
    }

    /**
     * Checks if an index exists.
     *
     * @param indexName The name of the index to check
     * @return true if the index exists
     * @throws IOException if an I/O error occurs
     */
    public boolean indexExists(String indexName) throws IOException {
        return client.indices().exists(e -> e.index(indexName)).value();
    }

    /**
     * Deletes an index if it exists.
     *
     * @param indexName The name of the index to delete
     * @throws IOException if an I/O error occurs
     */
    public void deleteIndex(String indexName) throws IOException {
        if (indexExists(indexName)) {
            client.indices().delete(d -> d.index(indexName));
            log.info("Deleted index: {}", indexName);
        }
    }

    /**
     * Retrieves information about an index.
     *
     * @param indexName The name of the index
     * @return A map containing index information
     * @throws IOException if an I/O error occurs
     */
    public Map<String, ?> getIndexInfo(String indexName) throws IOException {
        GetIndexResponse response = client.indices().get(g -> g.index(indexName));
        return response.result();
    }

    /**
     * Refreshes an index to make recent changes searchable.
     *
     * @param indexName The name of the index to refresh
     * @throws IOException if an I/O error occurs
     */
    public void refresh(String indexName) throws IOException {
        client.indices().refresh(r -> r.index(indexName));
    }

    /**
     * Optimizes an index by force merging to the specified number of segments.
     *
     * @param indexName The name of the index to optimize
     * @param maxSegments The maximum number of segments to merge to
     * @throws IOException if an I/O error occurs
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
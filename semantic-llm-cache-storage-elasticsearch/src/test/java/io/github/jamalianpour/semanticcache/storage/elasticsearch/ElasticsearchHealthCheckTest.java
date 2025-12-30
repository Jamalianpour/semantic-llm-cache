package io.github.jamalianpour.semanticcache.storage.elasticsearch;

import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Elasticsearch Health Check Tests")
class ElasticsearchHealthCheckTest {

    @Test
    @DisplayName("Should throw exception for non-Elasticsearch storage")
    void shouldThrowExceptionForNonElasticsearchStorage() {
        VectorStorage nonEsStorage = mock(VectorStorage.class);

        assertThrows(IllegalArgumentException.class, () ->
            new ElasticsearchHealthCheck(nonEsStorage)
        );
    }

    @Test
    @DisplayName("HealthStatus should have all fields")
    void healthStatusShouldHaveAllFields() {
        ElasticsearchHealthCheck.HealthStatus status = new ElasticsearchHealthCheck.HealthStatus(
            true, "UP", 1000, null
        );

        assertTrue(status.healthy());
        assertEquals("UP", status.status());
        assertEquals(1000, status.documentCount());
        assertNull(status.error());
    }

    @Test
    @DisplayName("HealthStatus should record error")
    void healthStatusShouldRecordError() {
        ElasticsearchHealthCheck.HealthStatus status = new ElasticsearchHealthCheck.HealthStatus(
            false, "DOWN", 0, "Connection refused"
        );

        assertFalse(status.healthy());
        assertEquals("DOWN", status.status());
        assertEquals(0, status.documentCount());
        assertEquals("Connection refused", status.error());
    }
}

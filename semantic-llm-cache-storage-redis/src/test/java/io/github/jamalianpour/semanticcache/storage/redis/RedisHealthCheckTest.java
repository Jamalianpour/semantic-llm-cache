package io.github.jamalianpour.semanticcache.storage.redis;

import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Redis Health Check Tests")
class RedisHealthCheckTest {

    @Test
    @DisplayName("Should throw exception for non-Redis storage")
    void shouldThrowExceptionForNonRedisStorage() {
        VectorStorage nonRedisStorage = mock(VectorStorage.class);

        assertThrows(IllegalArgumentException.class, () ->
            new RedisHealthCheck(nonRedisStorage)
        );
    }

    @Test
    @DisplayName("HealthStatus should have all fields")
    void healthStatusShouldHaveAllFields() {
        RedisHealthCheck.HealthStatus status = new RedisHealthCheck.HealthStatus(
            true, "UP", 100, null
        );

        assertTrue(status.healthy());
        assertEquals("UP", status.status());
        assertEquals(100, status.documentCount());
        assertNull(status.error());
    }

    @Test
    @DisplayName("HealthStatus should record error")
    void healthStatusShouldRecordError() {
        RedisHealthCheck.HealthStatus status = new RedisHealthCheck.HealthStatus(
            false, "DOWN", 0, "Connection refused"
        );

        assertFalse(status.healthy());
        assertEquals("DOWN", status.status());
        assertEquals(0, status.documentCount());
        assertEquals("Connection refused", status.error());
    }
}

package io.github.jamalianpour.semanticcache.storage.memory;

import io.github.jamalianpour.semanticcache.core.storage.StorageEntry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("In-Memory Storage Cleanup Tests")
class InMemoryStorageCleanupTest {

    private InMemoryVectorStorage storage;
    private InMemoryStorageCleanup cleanup;

    @BeforeEach
    void setUp() {
        storage = new InMemoryVectorStorage();
    }

    @AfterEach
    void tearDown() {
        if (cleanup != null) {
            cleanup.close();
        }
    }

    @Test
    @DisplayName("Should clean up expired entries manually")
    void shouldCleanUpExpiredEntriesManually() {
        storage.store(createExpiredEntry("id-1"));
        storage.store(createValidEntry("id-2"));

        cleanup = new InMemoryStorageCleanup(storage, Duration.ofMinutes(5));
        cleanup.cleanup();

        assertEquals(1, storage.count());
        assertTrue(storage.get("id-2").isPresent());
    }

    @Test
    @DisplayName("Should start and stop cleanup scheduler")
    void shouldStartAndStopCleanupScheduler() {
        cleanup = new InMemoryStorageCleanup(storage, Duration.ofSeconds(1));

        assertDoesNotThrow(cleanup::start);
        assertDoesNotThrow(cleanup::close);
    }

    @Test
    @DisplayName("Should create and start via static factory")
    void shouldCreateAndStartViaStaticFactory() {
        cleanup = InMemoryStorageCleanup.startFor(storage, Duration.ofSeconds(1));

        assertNotNull(cleanup);
        assertDoesNotThrow(cleanup::close);
    }

    @Test
    @DisplayName("Should handle cleanup when no expired entries")
    void shouldHandleCleanupWhenNoExpiredEntries() {
        storage.store(createValidEntry("id-1"));
        storage.store(createValidEntry("id-2"));

        cleanup = new InMemoryStorageCleanup(storage, Duration.ofMinutes(5));
        cleanup.cleanup();

        assertEquals(2, storage.count());
    }

    @Test
    @DisplayName("Should handle cleanup on empty storage")
    void shouldHandleCleanupOnEmptyStorage() {
        cleanup = new InMemoryStorageCleanup(storage, Duration.ofMinutes(5));

        assertDoesNotThrow(cleanup::cleanup);
        assertEquals(0, storage.count());
    }

    private StorageEntry createExpiredEntry(String id) {
        return StorageEntry.builder()
            .id(id)
            .vector(new float[]{1.0f, 0.0f, 0.0f})
            .expiresAt(Instant.now().minus(1, ChronoUnit.HOURS))
            .build();
    }

    private StorageEntry createValidEntry(String id) {
        return StorageEntry.builder()
            .id(id)
            .vector(new float[]{1.0f, 0.0f, 0.0f})
            .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
            .build();
    }
}

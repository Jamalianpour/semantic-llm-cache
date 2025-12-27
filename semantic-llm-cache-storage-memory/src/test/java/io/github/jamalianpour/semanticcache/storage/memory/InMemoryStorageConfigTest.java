package io.github.jamalianpour.semanticcache.storage.memory;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("In-Memory Storage Config Tests")
class InMemoryStorageConfigTest {

    @Test
    @DisplayName("Should create default config with correct values")
    void shouldCreateDefaultConfig() {
        InMemoryStorageConfig config = InMemoryStorageConfig.defaults();

        assertEquals(50_000, config.maxEntries());
        assertTrue(config.enableExpirationCheck());
    }

    @Test
    @DisplayName("Should create config with builder")
    void shouldCreateConfigWithBuilder() {
        InMemoryStorageConfig config = InMemoryStorageConfig.builder()
            .maxEntries(10_000)
            .enableExpirationCheck(false)
            .build();

        assertEquals(10_000, config.maxEntries());
        assertFalse(config.enableExpirationCheck());
    }

    @Test
    @DisplayName("Builder should use default values")
    void builderShouldUseDefaultValues() {
        InMemoryStorageConfig config = InMemoryStorageConfig.builder().build();

        assertEquals(50_000, config.maxEntries());
        assertTrue(config.enableExpirationCheck());
    }

    @Test
    @DisplayName("Should create config via record constructor")
    void shouldCreateConfigViaRecordConstructor() {
        InMemoryStorageConfig config = new InMemoryStorageConfig(1000, false);

        assertEquals(1000, config.maxEntries());
        assertFalse(config.enableExpirationCheck());
    }

    @Test
    @DisplayName("Builder should allow chaining")
    void builderShouldAllowChaining() {
        InMemoryStorageConfig.Builder builder = InMemoryStorageConfig.builder();

        assertSame(builder, builder.maxEntries(1000));
        assertSame(builder, builder.enableExpirationCheck(true));
    }
}

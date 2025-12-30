package io.github.jamalianpour.semanticcache.storage.redis;

import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Redis Vector Storage Factory Tests")
class RedisVectorStorageFactoryTest {

    @Test
    @DisplayName("Factory should have private constructor")
    void factoryShouldHavePrivateConstructor() throws Exception {
        var constructor = RedisVectorStorageFactory.class.getDeclaredConstructor();
        assertTrue(java.lang.reflect.Modifier.isPrivate(constructor.getModifiers()));
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "REDIS_URL", matches = ".+")
    @DisplayName("Should create storage with default config when Redis available")
    void shouldCreateStorageWithDefaultConfig() {
        VectorStorage storage = RedisVectorStorageFactory.create();

        assertNotNull(storage);
        assertTrue(storage instanceof RedisVectorStorage);

        ((RedisVectorStorage) storage).close();
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "REDIS_URL", matches = ".+")
    @DisplayName("Should create storage with custom config when Redis available")
    void shouldCreateStorageWithCustomConfig() {
        RedisStorageConfig config = RedisStorageConfig.builder()
            .uri(System.getenv("REDIS_URL"))
            .indexName("test-index")
            .dimensions(384)
            .build();

        VectorStorage storage = RedisVectorStorageFactory.create(config);

        assertNotNull(storage);
        assertTrue(storage instanceof RedisVectorStorage);

        ((RedisVectorStorage) storage).close();
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "REDIS_URL", matches = ".+")
    @DisplayName("Should create storage from URI string when Redis available")
    void shouldCreateStorageFromUri() {
        VectorStorage storage = RedisVectorStorageFactory.create(
            System.getenv("REDIS_URL"),
            1536
        );

        assertNotNull(storage);
        assertTrue(storage instanceof RedisVectorStorage);

        ((RedisVectorStorage) storage).close();
    }
}

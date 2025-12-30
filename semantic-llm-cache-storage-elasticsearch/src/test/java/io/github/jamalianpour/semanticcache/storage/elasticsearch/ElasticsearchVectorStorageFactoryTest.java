package io.github.jamalianpour.semanticcache.storage.elasticsearch;

import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Elasticsearch Vector Storage Factory Tests")
class ElasticsearchVectorStorageFactoryTest {

    @Test
    @DisplayName("Factory should have private constructor")
    void factoryShouldHavePrivateConstructor() throws Exception {
        var constructor = ElasticsearchVectorStorageFactory.class.getDeclaredConstructor();
        assertTrue(java.lang.reflect.Modifier.isPrivate(constructor.getModifiers()));
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "ELASTICSEARCH_URL", matches = ".+")
    @DisplayName("Should create storage with default config when ES available")
    void shouldCreateStorageWithDefaultConfig() {
        VectorStorage storage = ElasticsearchVectorStorageFactory.create();

        assertNotNull(storage);
        assertTrue(storage instanceof ElasticsearchVectorStorage);

        ((ElasticsearchVectorStorage) storage).close();
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "ELASTICSEARCH_URL", matches = ".+")
    @DisplayName("Should create storage with custom config when ES available")
    void shouldCreateStorageWithCustomConfig() {
        ElasticsearchStorageConfig config = ElasticsearchStorageConfig.builder()
            .uri(System.getenv("ELASTICSEARCH_URL"))
            .indexName("test-index")
            .dimensions(384)
            .build();

        VectorStorage storage = ElasticsearchVectorStorageFactory.create(config);

        assertNotNull(storage);
        assertTrue(storage instanceof ElasticsearchVectorStorage);

        ((ElasticsearchVectorStorage) storage).close();
    }
}

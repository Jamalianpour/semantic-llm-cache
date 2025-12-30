package io.github.jamalianpour.semanticcache.spring.config;

import io.github.jamalianpour.semanticcache.core.CacheConfig;
import io.github.jamalianpour.semanticcache.core.EvictionPolicy;
import io.github.jamalianpour.semanticcache.core.SemanticCacheManager;
import io.github.jamalianpour.semanticcache.core.embedding.EmbeddingProvider;
import io.github.jamalianpour.semanticcache.core.storage.VectorStorage;
import io.github.jamalianpour.semanticcache.spring.aspect.SemanticCacheAspect;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("Semantic Cache Auto Configuration Tests")
class SemanticCacheAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(SemanticCacheAutoConfiguration.class))
            .withUserConfiguration(TestConfiguration.class);

    @Test
    @DisplayName("Should create SemanticCacheManager bean")
    void shouldCreateSemanticCacheManagerBean() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(SemanticCacheManager.class);
        });
    }

    @Test
    @DisplayName("Should create SemanticCacheAspect bean")
    void shouldCreateSemanticCacheAspectBean() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(SemanticCacheAspect.class);
        });
    }

    @Test
    @DisplayName("Should not create beans when disabled")
    void shouldNotCreateBeansWhenDisabled() {
        contextRunner
                .withPropertyValues("semantic-cache.enabled=false")
                .run(context -> {
                    assertThat(context).doesNotHaveBean(SemanticCacheManager.class);
                    assertThat(context).doesNotHaveBean(SemanticCacheAspect.class);
                });
    }

    @Test
    @DisplayName("Should use custom similarity threshold from properties")
    void shouldUseCustomSimilarityThreshold() {
        contextRunner
                .withPropertyValues("semantic-cache.defaults.similarity-threshold=0.85")
                .run(context -> {
                    assertThat(context).hasSingleBean(SemanticCacheManager.class);
                    SemanticCacheProperties props = context.getBean(SemanticCacheProperties.class);
                    assertThat(props.getDefaults().getSimilarityThreshold()).isEqualTo(0.85);
                });
    }

    @Test
    @DisplayName("Should use custom TTL from properties")
    void shouldUseCustomTtl() {
        contextRunner
                .withPropertyValues("semantic-cache.defaults.ttl=12h")
                .run(context -> {
                    assertThat(context).hasSingleBean(SemanticCacheManager.class);
                    SemanticCacheProperties props = context.getBean(SemanticCacheProperties.class);
                    assertThat(props.getDefaults().getTtl()).isEqualTo(Duration.ofHours(12));
                });
    }

    @Test
    @DisplayName("Should use custom max entries from properties")
    void shouldUseCustomMaxEntries() {
        contextRunner
                .withPropertyValues("semantic-cache.defaults.max-entries=100000")
                .run(context -> {
                    assertThat(context).hasSingleBean(SemanticCacheManager.class);
                    SemanticCacheProperties props = context.getBean(SemanticCacheProperties.class);
                    assertThat(props.getDefaults().getMaxEntries()).isEqualTo(100000L);
                });
    }

    @Test
    @DisplayName("Should configure L1 cache settings")
    void shouldConfigureL1CacheSettings() {
        contextRunner
                .withPropertyValues(
                        "semantic-cache.defaults.enable-l1-cache=false",
                        "semantic-cache.defaults.l1-max-size=5000"
                )
                .run(context -> {
                    SemanticCacheProperties props = context.getBean(SemanticCacheProperties.class);
                    assertThat(props.getDefaults().isEnableL1Cache()).isFalse();
                    assertThat(props.getDefaults().getL1MaxSize()).isEqualTo(5000);
                });
    }

    @Test
    @DisplayName("Should configure eviction policy")
    void shouldConfigureEvictionPolicy() {
        contextRunner
                .withPropertyValues("semantic-cache.defaults.eviction-policy=lfu")
                .run(context -> {
                    SemanticCacheProperties props = context.getBean(SemanticCacheProperties.class);
                    assertThat(props.getDefaults().getEvictionPolicy()).isEqualTo("lfu");
                });
    }

    @Test
    @DisplayName("Should configure namespace-specific settings")
    void shouldConfigureNamespaceSpecificSettings() {
        contextRunner
                .withPropertyValues(
                        "semantic-cache.namespaces.chat.similarity-threshold=0.90",
                        "semantic-cache.namespaces.chat.ttl=1h",
                        "semantic-cache.namespaces.chat.max-entries=10000"
                )
                .run(context -> {
                    SemanticCacheProperties props = context.getBean(SemanticCacheProperties.class);
                    assertThat(props.getNamespaces()).containsKey("chat");

                    SemanticCacheProperties.NamespaceConfig chatConfig = props.getNamespaces().get("chat");
                    assertThat(chatConfig.getSimilarityThreshold()).isEqualTo(0.90);
                    assertThat(chatConfig.getTtl()).isEqualTo(Duration.ofHours(1));
                    assertThat(chatConfig.getMaxEntries()).isEqualTo(10000L);
                });
    }

    @Test
    @DisplayName("Should configure cost tracking")
    void shouldConfigureCostTracking() {
        contextRunner
                .withPropertyValues(
                        "semantic-cache.cost-tracking.enabled=true",
                        "semantic-cache.cost-tracking.cost-per-api-call=0.05"
                )
                .run(context -> {
                    SemanticCacheProperties props = context.getBean(SemanticCacheProperties.class);
                    assertThat(props.getCostTracking().isEnabled()).isTrue();
                    assertThat(props.getCostTracking().getCostPerApiCall()).isEqualTo(0.05);
                });
    }

    @Test
    @DisplayName("Should not override existing SemanticCacheManager bean")
    void shouldNotOverrideExistingSemanticCacheManagerBean() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(SemanticCacheAutoConfiguration.class))
                .withUserConfiguration(CustomCacheManagerConfiguration.class)
                .run(context -> {
                    assertThat(context).hasSingleBean(SemanticCacheManager.class);
                    assertThat(context.getBean(SemanticCacheManager.class))
                            .isSameAs(context.getBean("customCacheManager"));
                });
    }

    @Test
    @DisplayName("Should configure embedding properties")
    void shouldConfigureEmbeddingProperties() {
        contextRunner
                .withPropertyValues(
                        "semantic-cache.embedding.provider=openai",
                        "semantic-cache.embedding.model=text-embedding-ada-002",
                        "semantic-cache.embedding.dimensions=1536"
                )
                .run(context -> {
                    SemanticCacheProperties props = context.getBean(SemanticCacheProperties.class);
                    assertThat(props.getEmbedding().getProvider()).isEqualTo("openai");
                    assertThat(props.getEmbedding().getModel()).isEqualTo("text-embedding-ada-002");
                    assertThat(props.getEmbedding().getDimensions()).isEqualTo(1536);
                });
    }

    @Test
    @DisplayName("Should configure storage properties")
    void shouldConfigureStorageProperties() {
        contextRunner
                .withPropertyValues(
                        "semantic-cache.storage.type=memory",
                        "semantic-cache.storage.max-entries=75000"
                )
                .run(context -> {
                    SemanticCacheProperties props = context.getBean(SemanticCacheProperties.class);
                    assertThat(props.getStorage().getType()).isEqualTo("memory");
                    assertThat(props.getStorage().getMaxEntries()).isEqualTo(75000L);
                });
    }

    @Configuration
    static class TestConfiguration {

        @Bean
        public EmbeddingProvider embeddingProvider() {
            EmbeddingProvider provider = mock(EmbeddingProvider.class);
            when(provider.getModelName()).thenReturn("test-model");
            when(provider.getDimensions()).thenReturn(384);
            when(provider.embed("test")).thenReturn(new float[384]);
            when(provider.embedBatch(List.of("test"))).thenReturn(List.of(new float[384]));
            return provider;
        }

        @Bean
        public VectorStorage vectorStorage() {
            VectorStorage storage = mock(VectorStorage.class);
            when(storage.isAvailable()).thenReturn(true);
            when(storage.count()).thenReturn(0L);
            return storage;
        }
    }

    @Configuration
    static class CustomCacheManagerConfiguration {

        @Bean
        public SemanticCacheManager customCacheManager() {
            return mock(SemanticCacheManager.class);
        }

        @Bean
        public EmbeddingProvider embeddingProvider() {
            EmbeddingProvider provider = mock(EmbeddingProvider.class);
            when(provider.getModelName()).thenReturn("test-model");
            return provider;
        }

        @Bean
        public VectorStorage vectorStorage() {
            return mock(VectorStorage.class);
        }
    }
}

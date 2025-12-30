package io.github.jamalianpour.semanticcache.spring.actuator;

import io.github.jamalianpour.semanticcache.core.CacheStats;
import io.github.jamalianpour.semanticcache.core.SemanticCache;
import io.github.jamalianpour.semanticcache.core.SemanticCacheManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.autoconfigure.endpoint.EndpointAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("Semantic Cache Endpoint Auto Configuration Tests")
class SemanticCacheEndpointAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    EndpointAutoConfiguration.class,
                    SemanticCacheEndpointAutoConfiguration.class
            ))
            .withUserConfiguration(TestConfiguration.class);

    @Test
    @DisplayName("Should create SemanticCacheEndpoint bean when actuator is available")
    void shouldCreateSemanticCacheEndpointBean() {
        contextRunner
                .withPropertyValues("management.endpoints.web.exposure.include=semanticcache")
                .run(context -> {
                    assertThat(context).hasSingleBean(SemanticCacheEndpoint.class);
                });
    }

    @Test
    @DisplayName("Should not create endpoint when SemanticCacheManager is missing")
    void shouldNotCreateEndpointWhenCacheManagerMissing() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(
                        EndpointAutoConfiguration.class,
                        SemanticCacheEndpointAutoConfiguration.class
                ))
                .run(context -> {
                    assertThat(context).doesNotHaveBean(SemanticCacheEndpoint.class);
                });
    }

    @Test
    @DisplayName("Should use provided SemanticCacheManager")
    void shouldUseProvidedSemanticCacheManager() {
        contextRunner
                .withPropertyValues("management.endpoints.web.exposure.include=semanticcache")
                .run(context -> {
                    SemanticCacheEndpoint endpoint = context.getBean(SemanticCacheEndpoint.class);
                    assertThat(endpoint).isNotNull();

                    // Verify stats can be retrieved
                    var stats = endpoint.stats();
                    assertThat(stats).containsKey("aggregated");
                    assertThat(stats).containsKey("namespaces");
                });
    }

    @Test
    @DisplayName("Should respect endpoint exposure configuration")
    void shouldRespectEndpointExposureConfiguration() {
        contextRunner
                .withPropertyValues("management.endpoints.web.exposure.include=health,info")
                .run(context -> {
                    // When endpoint is not exposed, ConditionalOnAvailableEndpoint prevents bean creation
                    // This is expected behavior - endpoint is disabled when not explicitly exposed
                    assertThat(context).doesNotHaveBean(SemanticCacheEndpoint.class);
                });
    }

    @Test
    @DisplayName("Should not override existing SemanticCacheEndpoint bean")
    void shouldNotOverrideExistingSemanticCacheEndpointBean() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(
                        EndpointAutoConfiguration.class,
                        SemanticCacheEndpointAutoConfiguration.class
                ))
                .withUserConfiguration(CustomEndpointConfiguration.class)
                .withPropertyValues("management.endpoints.web.exposure.include=semanticcache")
                .run(context -> {
                    assertThat(context).hasSingleBean(SemanticCacheEndpoint.class);
                    assertThat(context.getBean(SemanticCacheEndpoint.class))
                            .isSameAs(context.getBean("customEndpoint"));
                });
    }

    @Test
    @DisplayName("Auto configuration class should have correct annotations")
    void autoConfigurationClassShouldHaveCorrectAnnotations() {
        assertThat(SemanticCacheEndpointAutoConfiguration.class
                .isAnnotationPresent(org.springframework.boot.autoconfigure.AutoConfiguration.class))
                .isTrue();

        assertThat(SemanticCacheEndpointAutoConfiguration.class
                .isAnnotationPresent(org.springframework.boot.autoconfigure.condition.ConditionalOnClass.class))
                .isTrue();
    }

    @Configuration
    static class TestConfiguration {

        @Bean
        public SemanticCacheManager semanticCacheManager() {
            SemanticCacheManager manager = mock(SemanticCacheManager.class);

            CacheStats stats = new CacheStats(
                    100L, 50L, 70L, 30L, 150L, 10L, 1000L,
                    Instant.now().minusSeconds(3600), 45.50
            );

            SemanticCache cache = mock(SemanticCache.class);
            when(cache.getStats()).thenReturn(stats);

            when(manager.getAggregatedStats()).thenReturn(stats);
            when(manager.getCacheNames()).thenReturn(Set.of("default"));
            when(manager.getCache("default")).thenReturn(cache);

            return manager;
        }
    }

    @Configuration
    static class CustomEndpointConfiguration {

        @Bean
        public SemanticCacheManager semanticCacheManager() {
            return mock(SemanticCacheManager.class);
        }

        @Bean
        public SemanticCacheEndpoint customEndpoint(SemanticCacheManager manager) {
            return new SemanticCacheEndpoint(manager);
        }
    }
}
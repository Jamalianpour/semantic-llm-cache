package io.github.jamalianpour.semanticcache.spring.actuator;

import io.github.jamalianpour.semanticcache.core.SemanticCacheManager;
import org.springframework.boot.actuate.autoconfigure.endpoint.condition.ConditionalOnAvailableEndpoint;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * Auto-configuration for semantic cache actuator endpoint.
 */
@AutoConfiguration
@ConditionalOnClass(name = "org.springframework.boot.actuate.endpoint.annotation.Endpoint")
public class SemanticCacheEndpointAutoConfiguration {

    /**
     * Creates a SemanticCacheEndpoint bean for exposing cache metrics via actuator.
     *
     * @param cacheManager The cache manager to expose metrics from
     * @return A new SemanticCacheEndpoint instance
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnAvailableEndpoint(endpoint = SemanticCacheEndpoint.class)
    public SemanticCacheEndpoint semanticCacheEndpoint(SemanticCacheManager cacheManager) {
        return new SemanticCacheEndpoint(cacheManager);
    }
}

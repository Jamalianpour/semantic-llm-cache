package io.github.jamalianpour.semanticcache.spring.annotation;

import io.github.jamalianpour.semanticcache.spring.config.SemanticCacheAutoConfiguration;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * Enable semantic caching in a Spring Boot application.
 * This is optional if using auto-configuration.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import(SemanticCacheAutoConfiguration.class)
public @interface EnableSemanticCache {
}

package io.github.jamalianpour.semanticcache.spring.annotation;

import java.lang.annotation.*;

/**
 * Annotation to enable semantic caching on a method.
 * The method's return value will be cached and returned for semantically similar queries.
 */
@Target({ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SemanticCache {

    /**
     * Cache namespace. Default uses class name + method name.
     */
    String namespace() default "";

    /**
     * Similarity threshold (0.0 - 1.0).
     * Use -1 to inherit from properties.
     */
    double similarity() default -1;

    /**
     * Time to live. Supports Duration format (e.g., "24h", "30m", "7d").
     * Empty string inherits from properties.
     */
    String ttl() default "";

    /**
     * SpEL expression for cache key.
     * Default uses first String parameter.
     * Examples: "#query", "#p0", "#request.message"
     */
    String key() default "";

    /**
     * Context keys from method parameters for context-aware caching.
     * Supports SpEL expressions.
     * Example: {"#userId", "#tenantId"}
     */
    String[] contextKeys() default {};

    /**
     * Bean name of CacheContextResolver for dynamic context resolution.
     */
    String contextResolver() default "";

    /**
     * SpEL condition for caching. Cache only if evaluates to true.
     * Example: "#query.length() > 10"
     */
    String condition() default "";

    /**
     * SpEL condition for NOT caching result. Don't cache if evaluates to true.
     * Example: "#result == null || #result.isEmpty()"
     */
    String unless() default "";

    /**
     * Enable/disable caching for this method.
     */
    boolean enabled() default true;

    /**
     * Async cache update (don't block on cache write).
     */
    boolean async() default false;
}

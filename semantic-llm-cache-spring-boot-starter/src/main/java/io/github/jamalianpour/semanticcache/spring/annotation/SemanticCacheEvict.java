package io.github.jamalianpour.semanticcache.spring.annotation;

import java.lang.annotation.*;

/**
 * Annotation to evict entries from semantic cache.
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SemanticCacheEvict {

    /**
     * Cache namespace to evict from.
     */
    String namespace() default "";

    /**
     * SpEL expression for the query to evict.
     */
    String key() default "";

    /**
     * Evict all semantically similar entries above this threshold.
     * Set to 1.0 for exact match only.
     */
    double similarity() default 1.0;

    /**
     * Clear entire namespace.
     */
    boolean allEntries() default false;

    /**
     * Evict before method execution (default is after).
     */
    boolean beforeInvocation() default false;

    /**
     * SpEL condition for eviction.
     */
    String condition() default "";
}


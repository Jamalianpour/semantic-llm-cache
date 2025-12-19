package io.github.jamalianpour.semanticcache.spring.annotation;

import java.lang.annotation.*;

/**
 * Alias for @SemanticCache for those familiar with Spring's @Cacheable.
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@SemanticCache
public @interface SemanticCacheable {

    String namespace() default "";

    double similarity() default -1;

    String ttl() default "";

    String key() default "";

    String[] contextKeys() default {};

    String condition() default "";

    String unless() default "";
}

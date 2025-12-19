package io.github.jamalianpour.semanticcache.spring.context;

import java.util.Map;

/**
 * Interface for resolving cache context dynamically.
 * Implement this to provide custom context (e.g., from security context, request headers).
 */
@FunctionalInterface
public interface CacheContextResolver {

    /**
     * Resolve context map for cache key.
     * @return map of context key-value pairs
     */
    Map<String, String> resolveContext();
}
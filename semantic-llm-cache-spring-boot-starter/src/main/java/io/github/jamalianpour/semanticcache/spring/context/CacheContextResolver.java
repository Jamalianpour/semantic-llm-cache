package io.github.jamalianpour.semanticcache.spring.context;

import java.util.Map;

/**
 * Interface for resolving cache context dynamically.
 * Implement this to provide custom context (e.g., from security context, request headers).
 */
@FunctionalInterface
public interface CacheContextResolver {

    /**
     * Resolves context information for cache key generation.
     *
     * @return A map of context key-value pairs to be included in the cache key
     */
    Map<String, String> resolveContext();
}
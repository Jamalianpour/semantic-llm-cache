package io.github.jamalianpour.semanticcache.spring.context;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Combines multiple context resolvers.
 */
public class CompositeContextResolver implements CacheContextResolver {

    private final List<CacheContextResolver> resolvers;

    /**
     * Creates a CompositeContextResolver that combines multiple resolvers.
     *
     * @param resolvers The list of context resolvers to combine
     */
    public CompositeContextResolver(List<CacheContextResolver> resolvers) {
        this.resolvers = resolvers;
    }

    @Override
    public Map<String, String> resolveContext() {
        Map<String, String> combined = new HashMap<>();
        for (CacheContextResolver resolver : resolvers) {
            combined.putAll(resolver.resolveContext());
        }
        return combined;
    }
}

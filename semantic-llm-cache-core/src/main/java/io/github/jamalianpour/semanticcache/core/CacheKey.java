package io.github.jamalianpour.semanticcache.core;

import java.util.Map;
import java.util.Objects;

/**
 * Cache key with optional context for multi-tenant or user-specific caching.
 */
public record CacheKey(
        String query,
        Map<String, String> context
) {
    public CacheKey {
        Objects.requireNonNull(query, "query must not be null");
        context = context == null ? Map.of() : Map.copyOf(context);
    }

    /**
     * Creates a simple CacheKey with just a query and no context.
     *
     * @param query The query string
     * @return A new CacheKey instance with empty context
     */
    public static CacheKey of(String query) {
        return new CacheKey(query, Map.of());
    }

    /**
     * Creates a new builder for constructing a CacheKey with context.
     *
     * @param query The query string
     * @return A new Builder instance
     */
    public static Builder builder(String query) {
        return new Builder(query);
    }

    /**
     * Computes a hash of the context for use in cache key generation.
     *
     * @return A string representation of the context hash, or empty string if no context
     */
    public String contextHash() {
        if (context.isEmpty()) {
            return "";
        }
        return String.valueOf(context.hashCode());
    }

    /**
     * Builder class for constructing CacheKey instances with context.
     */
    public static class Builder {
        private final String query;
        private Map<String, String> context = Map.of();

        private Builder(String query) {
            this.query = query;
        }

        /**
         * Sets the context map for the cache key.
         *
         * @param context The context key-value pairs
         * @return This builder instance for method chaining
         */
        public Builder context(Map<String, String> context) {
            this.context = context;
            return this;
        }

        /**
         * Sets a single context key-value pair.
         *
         * @param key The context key
         * @param value The context value
         * @return This builder instance for method chaining
         */
        public Builder context(String key, String value) {
            this.context = Map.of(key, value);
            return this;
        }

        /**
         * Builds a new CacheKey with the configured values.
         *
         * @return A new CacheKey instance
         */
        public CacheKey build() {
            return new CacheKey(query, context);
        }
    }
}

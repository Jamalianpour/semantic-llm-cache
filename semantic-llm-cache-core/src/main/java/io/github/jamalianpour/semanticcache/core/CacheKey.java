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

    public static CacheKey of(String query) {
        return new CacheKey(query, Map.of());
    }

    public static Builder builder(String query) {
        return new Builder(query);
    }

    public String contextHash() {
        if (context.isEmpty()) {
            return "";
        }
        return String.valueOf(context.hashCode());
    }

    public static class Builder {
        private final String query;
        private Map<String, String> context = Map.of();

        private Builder(String query) {
            this.query = query;
        }

        public Builder context(Map<String, String> context) {
            this.context = context;
            return this;
        }

        public Builder context(String key, String value) {
            this.context = Map.of(key, value);
            return this;
        }

        public CacheKey build() {
            return new CacheKey(query, context);
        }
    }
}

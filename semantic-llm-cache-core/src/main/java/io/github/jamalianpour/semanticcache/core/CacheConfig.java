package io.github.jamalianpour.semanticcache.core;

import io.github.jamalianpour.semanticcache.core.similarity.SimilarityAlgorithm;

import java.time.Duration;

/**
 * Configuration for semantic cache behavior.
 */
public record CacheConfig(
        double similarityThreshold,
        Duration ttl,
        long maxEntries,
        EvictionPolicy evictionPolicy,
        boolean enableL1Cache,
        int l1MaxSize,
        boolean promoteToL1,
        double costPerApiCall,
        SimilarityAlgorithm similarityAlgorithm
) {
    public CacheConfig {
        if (similarityThreshold < 0.0 || similarityThreshold > 1.0) {
            throw new IllegalArgumentException("similarityThreshold must be between 0.0 and 1.0");
        }
        if (maxEntries < 0) {
            throw new IllegalArgumentException("maxEntries must be non-negative");
        }
        if (l1MaxSize < 0) {
            throw new IllegalArgumentException("l1MaxSize must be non-negative");
        }
    }

    /**
     * Creates a CacheConfig with default settings.
     *
     * @return A new CacheConfig instance with default values
     */
    public static CacheConfig defaults() {
        return builder().build();
    }

    /**
     * Creates a new builder for constructing a CacheConfig.
     *
     * @return A new Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder class for constructing CacheConfig instances with custom settings.
     */
    public static class Builder {
        private double similarityThreshold = 0.92;
        private Duration ttl = Duration.ofHours(24);
        private long maxEntries = 50_000;
        private EvictionPolicy evictionPolicy = EvictionPolicy.LRU;
        private boolean enableL1Cache = true;
        private int l1MaxSize = 10_000;
        private boolean promoteToL1 = true;
        private double costPerApiCall = 0.02;
        private SimilarityAlgorithm similarityAlgorithm = SimilarityAlgorithm.COSINE;

        /**
         * Sets the minimum similarity threshold for cache hits.
         *
         * @param threshold The similarity threshold between 0.0 and 1.0
         * @return This builder instance for method chaining
         */
        public Builder similarityThreshold(double threshold) {
            this.similarityThreshold = threshold;
            return this;
        }

        /**
         * Sets the time-to-live duration for cache entries.
         *
         * @param ttl The duration after which entries expire
         * @return This builder instance for method chaining
         */
        public Builder ttl(Duration ttl) {
            this.ttl = ttl;
            return this;
        }

        /**
         * Sets the maximum number of entries the cache can hold.
         *
         * @param maxEntries The maximum entry count
         * @return This builder instance for method chaining
         */
        public Builder maxEntries(long maxEntries) {
            this.maxEntries = maxEntries;
            return this;
        }

        /**
         * Sets the eviction policy for the cache.
         *
         * @param policy The eviction policy to use
         * @return This builder instance for method chaining
         */
        public Builder evictionPolicy(EvictionPolicy policy) {
            this.evictionPolicy = policy;
            return this;
        }

        /**
         * Enables or disables the L1 (exact match) cache.
         *
         * @param enable true to enable L1 cache, false to disable
         * @return This builder instance for method chaining
         */
        public Builder enableL1Cache(boolean enable) {
            this.enableL1Cache = enable;
            return this;
        }

        /**
         * Sets the maximum size of the L1 cache.
         *
         * @param size The maximum number of entries in L1 cache
         * @return This builder instance for method chaining
         */
        public Builder l1MaxSize(int size) {
            this.l1MaxSize = size;
            return this;
        }

        /**
         * Sets whether to promote L2 hits to L1 cache.
         *
         * @param promote true to promote hits to L1, false otherwise
         * @return This builder instance for method chaining
         */
        public Builder promoteToL1(boolean promote) {
            this.promoteToL1 = promote;
            return this;
        }

        /**
         * Sets the estimated cost per API call for cost savings calculation.
         *
         * @param cost The cost per API call
         * @return This builder instance for method chaining
         */
        public Builder costPerApiCall(double cost) {
            this.costPerApiCall = cost;
            return this;
        }

        /**
         * Sets the similarity algorithm to use for comparing vectors.
         *
         * @param algorithm The similarity algorithm
         * @return This builder instance for method chaining
         */
        public Builder similarityAlgorithm(SimilarityAlgorithm algorithm) {
            this.similarityAlgorithm = algorithm;
            return this;
        }

        /**
         * Builds a new CacheConfig with the configured settings.
         *
         * @return A new CacheConfig instance
         */
        public CacheConfig build() {
            return new CacheConfig(
                    similarityThreshold, ttl, maxEntries, evictionPolicy,
                    enableL1Cache, l1MaxSize, promoteToL1, costPerApiCall,
                    similarityAlgorithm
            );
        }
    }
}

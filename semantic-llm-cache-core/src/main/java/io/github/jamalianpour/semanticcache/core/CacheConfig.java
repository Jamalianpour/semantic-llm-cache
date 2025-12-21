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

    public static CacheConfig defaults() {
        return builder().build();
    }

    public static Builder builder() {
        return new Builder();
    }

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

        public Builder similarityThreshold(double threshold) {
            this.similarityThreshold = threshold;
            return this;
        }

        public Builder ttl(Duration ttl) {
            this.ttl = ttl;
            return this;
        }

        public Builder maxEntries(long maxEntries) {
            this.maxEntries = maxEntries;
            return this;
        }

        public Builder evictionPolicy(EvictionPolicy policy) {
            this.evictionPolicy = policy;
            return this;
        }

        public Builder enableL1Cache(boolean enable) {
            this.enableL1Cache = enable;
            return this;
        }

        public Builder l1MaxSize(int size) {
            this.l1MaxSize = size;
            return this;
        }

        public Builder promoteToL1(boolean promote) {
            this.promoteToL1 = promote;
            return this;
        }

        public Builder costPerApiCall(double cost) {
            this.costPerApiCall = cost;
            return this;
        }

        public Builder similarityAlgorithm(SimilarityAlgorithm algorithm) {
            this.similarityAlgorithm = algorithm;
            return this;
        }

        public CacheConfig build() {
            return new CacheConfig(
                    similarityThreshold, ttl, maxEntries, evictionPolicy,
                    enableL1Cache, l1MaxSize, promoteToL1, costPerApiCall,
                    similarityAlgorithm
            );
        }
    }
}

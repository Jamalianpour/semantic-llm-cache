package io.github.jamalianpour.semanticcache.core;

/**
 * Cache eviction policy.
 */
public enum EvictionPolicy {
    LRU,      // Least Recently Used
    LFU,      // Least Frequently Used
    FIFO,     // First In First Out
    TTL_ONLY  // Only evict expired entries
}
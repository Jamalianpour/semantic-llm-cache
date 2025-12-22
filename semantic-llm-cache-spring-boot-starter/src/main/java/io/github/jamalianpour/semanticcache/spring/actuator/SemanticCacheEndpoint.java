package io.github.jamalianpour.semanticcache.spring.actuator;

import io.github.jamalianpour.semanticcache.core.CacheStats;
import io.github.jamalianpour.semanticcache.core.SemanticCacheManager;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.boot.actuate.endpoint.annotation.Selector;

import java.util.HashMap;
import java.util.Map;

/**
 * Actuator endpoint for semantic cache statistics.
 * Access via: /actuator/semanticcache
 */
@Endpoint(id = "semanticcache")
public class SemanticCacheEndpoint {

    private final SemanticCacheManager cacheManager;

    /**
     * Creates a new SemanticCacheEndpoint with the specified cache manager.
     *
     * @param cacheManager The SemanticCacheManager instance to use for retrieving cache statistics
     */
    public SemanticCacheEndpoint(SemanticCacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    /**
     * Retrieves aggregated cache statistics across all namespaces.
     * 
     * @return A map containing aggregated statistics and per-namespace statistics.
     *         The map includes:
     *         - aggregated: Map of aggregated cache statistics
     *         - namespaces: Map of namespace names to their respective statistics
     */
    @ReadOperation
    public Map<String, Object> stats() {
        Map<String, Object> result = new HashMap<>();

        CacheStats aggregated = cacheManager.getAggregatedStats();
        result.put("aggregated", statsToMap(aggregated));

        Map<String, Object> namespaces = new HashMap<>();
        for (String namespace : cacheManager.getCacheNames()) {
            CacheStats stats = cacheManager.getCache(namespace).getStats();
            namespaces.put(namespace, statsToMap(stats));
        }
        result.put("namespaces", namespaces);

        return result;
    }

    /**
     * Retrieves cache statistics for a specific namespace.
     *
     * @param namespace The name of the namespace to get statistics for
     * @return A map containing the cache statistics for the specified namespace
     * @throws IllegalArgumentException if the specified namespace does not exist
     */
    @ReadOperation
    public Map<String, Object> namespace(@Selector String namespace) {
        CacheStats stats = cacheManager.getCache(namespace).getStats();
        return statsToMap(stats);
    }

    private Map<String, Object> statsToMap(CacheStats stats) {
        Map<String, Object> map = new HashMap<>();
        map.put("hits", stats.hits());
        map.put("misses", stats.misses());
        map.put("l1Hits", stats.l1Hits());
        map.put("l2Hits", stats.l2Hits());
        map.put("hitRate", String.format("%.2f%%", stats.hitRate() * 100));
        map.put("puts", stats.puts());
        map.put("evictions", stats.evictions());
        map.put("size", stats.size());
        map.put("uptime", stats.uptime().toString());
        map.put("estimatedCostSaved", String.format("$%.2f", stats.estimatedCostSaved()));
        return map;
    }
}
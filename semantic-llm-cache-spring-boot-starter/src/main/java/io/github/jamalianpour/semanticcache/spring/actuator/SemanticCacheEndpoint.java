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

    public SemanticCacheEndpoint(SemanticCacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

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
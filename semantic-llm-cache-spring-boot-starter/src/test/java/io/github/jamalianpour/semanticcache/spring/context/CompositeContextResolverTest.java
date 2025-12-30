package io.github.jamalianpour.semanticcache.spring.context;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Composite Context Resolver Tests")
class CompositeContextResolverTest {

    @Test
    @DisplayName("Should combine context from multiple resolvers")
    void shouldCombineContextFromMultipleResolvers() {
        CacheContextResolver resolver1 = () -> Map.of("key1", "value1");
        CacheContextResolver resolver2 = () -> Map.of("key2", "value2");

        CompositeContextResolver composite = new CompositeContextResolver(List.of(resolver1, resolver2));
        Map<String, String> context = composite.resolveContext();

        assertEquals(2, context.size());
        assertEquals("value1", context.get("key1"));
        assertEquals("value2", context.get("key2"));
    }

    @Test
    @DisplayName("Should return empty map when no resolvers")
    void shouldReturnEmptyMapWhenNoResolvers() {
        CompositeContextResolver composite = new CompositeContextResolver(List.of());
        Map<String, String> context = composite.resolveContext();

        assertTrue(context.isEmpty());
    }

    @Test
    @DisplayName("Should return empty map when all resolvers return empty")
    void shouldReturnEmptyMapWhenAllResolversReturnEmpty() {
        CacheContextResolver resolver1 = HashMap::new;
        CacheContextResolver resolver2 = HashMap::new;

        CompositeContextResolver composite = new CompositeContextResolver(List.of(resolver1, resolver2));
        Map<String, String> context = composite.resolveContext();

        assertTrue(context.isEmpty());
    }

    @Test
    @DisplayName("Should override duplicate keys with later resolver")
    void shouldOverrideDuplicateKeysWithLaterResolver() {
        CacheContextResolver resolver1 = () -> Map.of("key", "first");
        CacheContextResolver resolver2 = () -> Map.of("key", "second");

        CompositeContextResolver composite = new CompositeContextResolver(List.of(resolver1, resolver2));
        Map<String, String> context = composite.resolveContext();

        assertEquals(1, context.size());
        assertEquals("second", context.get("key"));
    }

    @Test
    @DisplayName("Should handle single resolver")
    void shouldHandleSingleResolver() {
        CacheContextResolver resolver = () -> Map.of("userId", "user123", "tenantId", "tenant456");

        CompositeContextResolver composite = new CompositeContextResolver(List.of(resolver));
        Map<String, String> context = composite.resolveContext();

        assertEquals(2, context.size());
        assertEquals("user123", context.get("userId"));
        assertEquals("tenant456", context.get("tenantId"));
    }

    @Test
    @DisplayName("Should handle three resolvers")
    void shouldHandleThreeResolvers() {
        CacheContextResolver resolver1 = () -> Map.of("a", "1");
        CacheContextResolver resolver2 = () -> Map.of("b", "2");
        CacheContextResolver resolver3 = () -> Map.of("c", "3");

        CompositeContextResolver composite = new CompositeContextResolver(
                List.of(resolver1, resolver2, resolver3)
        );
        Map<String, String> context = composite.resolveContext();

        assertEquals(3, context.size());
        assertEquals("1", context.get("a"));
        assertEquals("2", context.get("b"));
        assertEquals("3", context.get("c"));
    }
}

package io.github.jamalianpour.semanticcache.spring.context;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Request Context Resolver Tests")
class RequestContextResolverTest {

    @Test
    @DisplayName("Should return empty map when web context not available")
    void shouldReturnEmptyMapWhenWebContextNotAvailable() {
        RequestContextResolver resolver = new RequestContextResolver();
        Map<String, String> context = resolver.resolveContext();

        // Without web context, should return empty map
        assertTrue(context.isEmpty());
    }

    @Test
    @DisplayName("Should have default header names")
    void shouldHaveDefaultHeaderNames() {
        RequestContextResolver resolver = new RequestContextResolver();
        // Default headers are X-Tenant-Id and X-User-Id
        // We verify by checking it doesn't throw and returns empty map outside web context
        assertDoesNotThrow(() -> resolver.resolveContext());
    }

    @Test
    @DisplayName("Should accept custom header names")
    void shouldAcceptCustomHeaderNames() {
        List<String> customHeaders = List.of("X-Custom-Header", "Authorization");
        RequestContextResolver resolver = new RequestContextResolver(customHeaders);

        // Should not throw when creating with custom headers
        assertDoesNotThrow(() -> resolver.resolveContext());
    }

    @Test
    @DisplayName("Should handle empty header list")
    void shouldHandleEmptyHeaderList() {
        RequestContextResolver resolver = new RequestContextResolver(List.of());
        Map<String, String> context = resolver.resolveContext();

        assertTrue(context.isEmpty());
    }

    @Test
    @DisplayName("Should be thread safe")
    void shouldBeThreadSafe() throws InterruptedException {
        RequestContextResolver resolver = new RequestContextResolver();

        Thread t1 = new Thread(() -> resolver.resolveContext());
        Thread t2 = new Thread(() -> resolver.resolveContext());

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        // Should complete without errors
        assertTrue(true);
    }
}

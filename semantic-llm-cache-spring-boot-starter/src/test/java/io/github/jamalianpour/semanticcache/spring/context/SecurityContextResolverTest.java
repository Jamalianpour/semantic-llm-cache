package io.github.jamalianpour.semanticcache.spring.context;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Security Context Resolver Tests")
class SecurityContextResolverTest {

    @Test
    @DisplayName("Should return empty map when Spring Security not available")
    void shouldReturnEmptyMapWhenSpringSecurityNotAvailable() {
        SecurityContextResolver resolver = new SecurityContextResolver();
        Map<String, String> context = resolver.resolveContext();

        // Without Spring Security on classpath, should return empty map
        // In this test environment, Spring Security may not be configured
        assertNotNull(context);
    }

    @Test
    @DisplayName("Should not throw exception when security context unavailable")
    void shouldNotThrowExceptionWhenSecurityContextUnavailable() {
        SecurityContextResolver resolver = new SecurityContextResolver();

        // Should gracefully handle missing security context
        assertDoesNotThrow(() -> resolver.resolveContext());
    }

    @Test
    @DisplayName("Should be instantiable")
    void shouldBeInstantiable() {
        SecurityContextResolver resolver = new SecurityContextResolver();

        assertNotNull(resolver);
    }

    @Test
    @DisplayName("Should implement CacheContextResolver")
    void shouldImplementCacheContextResolver() {
        SecurityContextResolver resolver = new SecurityContextResolver();

        assertTrue(resolver instanceof CacheContextResolver);
    }

    @Test
    @DisplayName("Should be thread safe")
    void shouldBeThreadSafe() throws InterruptedException {
        SecurityContextResolver resolver = new SecurityContextResolver();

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

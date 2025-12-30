package io.github.jamalianpour.semanticcache.spring.aspect;

import io.github.jamalianpour.semanticcache.core.CacheHit;
import io.github.jamalianpour.semanticcache.core.CacheKey;
import io.github.jamalianpour.semanticcache.core.SemanticCache;
import io.github.jamalianpour.semanticcache.core.SemanticCacheManager;
import io.github.jamalianpour.semanticcache.spring.annotation.SemanticCacheEvict;
import io.github.jamalianpour.semanticcache.spring.config.SemanticCacheProperties;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.BeanFactory;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Semantic Cache Aspect Tests")
class SemanticCacheAspectTest {

    @Mock
    private SemanticCacheManager cacheManager;

    @Mock
    private SemanticCacheProperties properties;

    @Mock
    private BeanFactory beanFactory;

    @Mock
    private SemanticCache cache;

    @Mock
    private ProceedingJoinPoint joinPoint;

    @Mock
    private MethodSignature methodSignature;

    private SemanticCacheAspect aspect;

    @BeforeEach
    void setUp() {
        aspect = new SemanticCacheAspect(cacheManager, properties, beanFactory);
    }

    @Test
    @DisplayName("Should return cached value on cache hit")
    void shouldReturnCachedValueOnCacheHit() throws Throwable {
        // Given
        when(properties.isEnabled()).thenReturn(true);
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(getTestMethod());
        when(joinPoint.getArgs()).thenReturn(new Object[]{"test query"});
        when(cacheManager.getCache(anyString())).thenReturn(cache);

        CacheHit cacheHit = new CacheHit("test query", "test query", "cached response", 0.95, Instant.now(), Map.of());
        when(cache.get(any(CacheKey.class))).thenReturn(Optional.of(cacheHit));

        io.github.jamalianpour.semanticcache.spring.annotation.SemanticCache annotation =
                createCacheAnnotation(true, "", "", "", new String[]{}, "", "", "", false);

        // When
        Object result = aspect.aroundCache(joinPoint, annotation);

        // Then
        assertEquals("cached response", result);
        verify(joinPoint, never()).proceed();
    }

    @Test
    @DisplayName("Should proceed and cache result on cache miss")
    void shouldProceedAndCacheResultOnCacheMiss() throws Throwable {
        // Given
        when(properties.isEnabled()).thenReturn(true);
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(getTestMethod());
        when(joinPoint.getArgs()).thenReturn(new Object[]{"test query"});
        when(cacheManager.getCache(anyString())).thenReturn(cache);
        when(cache.get(any(CacheKey.class))).thenReturn(Optional.empty());
        when(joinPoint.proceed()).thenReturn("method result");

        io.github.jamalianpour.semanticcache.spring.annotation.SemanticCache annotation =
                createCacheAnnotation(true, "", "", "", new String[]{}, "", "", "", false);

        // When
        Object result = aspect.aroundCache(joinPoint, annotation);

        // Then
        assertEquals("method result", result);
        verify(joinPoint).proceed();
        verify(cache).put(any(CacheKey.class), eq("method result"));
    }

    @Test
    @DisplayName("Should bypass cache when globally disabled")
    void shouldBypassCacheWhenGloballyDisabled() throws Throwable {
        // Given
        when(properties.isEnabled()).thenReturn(false);
        when(joinPoint.proceed()).thenReturn("direct result");

        io.github.jamalianpour.semanticcache.spring.annotation.SemanticCache annotation =
                createCacheAnnotation(true, "", "", "", new String[]{}, "", "", "", false);

        // When
        Object result = aspect.aroundCache(joinPoint, annotation);

        // Then
        assertEquals("direct result", result);
        verify(joinPoint).proceed();
        verify(cacheManager, never()).getCache(anyString());
    }

    @Test
    @DisplayName("Should bypass cache when annotation disabled")
    void shouldBypassCacheWhenAnnotationDisabled() throws Throwable {
        // Given
        when(properties.isEnabled()).thenReturn(true);
        when(joinPoint.proceed()).thenReturn("direct result");

        io.github.jamalianpour.semanticcache.spring.annotation.SemanticCache annotation =
                createCacheAnnotation(false, "", "", "", new String[]{}, "", "", "", false);

        // When
        Object result = aspect.aroundCache(joinPoint, annotation);

        // Then
        assertEquals("direct result", result);
        verify(joinPoint).proceed();
        verify(cacheManager, never()).getCache(anyString());
    }

    @Test
    @DisplayName("Should use specified namespace")
    void shouldUseSpecifiedNamespace() throws Throwable {
        // Given
        when(properties.isEnabled()).thenReturn(true);
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(getTestMethod());
        when(joinPoint.getArgs()).thenReturn(new Object[]{"test query"});
        when(cacheManager.getCache("custom-namespace")).thenReturn(cache);
        when(cache.get(any(CacheKey.class))).thenReturn(Optional.empty());
        when(joinPoint.proceed()).thenReturn("result");

        io.github.jamalianpour.semanticcache.spring.annotation.SemanticCache annotation =
                createCacheAnnotation(true, "custom-namespace", "", "", new String[]{}, "", "", "", false);

        // When
        aspect.aroundCache(joinPoint, annotation);

        // Then
        verify(cacheManager).getCache("custom-namespace");
    }

    @Test
    @DisplayName("Should not cache null results")
    void shouldNotCacheNullResults() throws Throwable {
        // Given
        when(properties.isEnabled()).thenReturn(true);
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(getTestMethod());
        when(joinPoint.getArgs()).thenReturn(new Object[]{"test query"});
        when(cacheManager.getCache(anyString())).thenReturn(cache);
        when(cache.get(any(CacheKey.class))).thenReturn(Optional.empty());
        when(joinPoint.proceed()).thenReturn(null);

        io.github.jamalianpour.semanticcache.spring.annotation.SemanticCache annotation =
                createCacheAnnotation(true, "", "", "", new String[]{}, "", "", "", false);

        // When
        Object result = aspect.aroundCache(joinPoint, annotation);

        // Then
        assertNull(result);
        verify(cache, never()).put(any(CacheKey.class), anyString());
    }

    @Test
    @DisplayName("Should proceed when no cache key can be resolved")
    void shouldProceedWhenNoCacheKeyCanBeResolved() throws Throwable {
        // Given
        when(properties.isEnabled()).thenReturn(true);
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(getTestMethodWithIntParam());
        when(joinPoint.getArgs()).thenReturn(new Object[]{123}); // No String parameter
        when(joinPoint.proceed()).thenReturn("result");

        io.github.jamalianpour.semanticcache.spring.annotation.SemanticCache annotation =
                createCacheAnnotation(true, "", "", "", new String[]{}, "", "", "", false);

        // When
        Object result = aspect.aroundCache(joinPoint, annotation);

        // Then
        assertEquals("result", result);
        verify(joinPoint).proceed();
        verify(cacheManager, never()).getCache(anyString());
    }

    @Test
    @DisplayName("Should use SpEL key expression")
    void shouldUseSpELKeyExpression() throws Throwable {
        // Given
        when(properties.isEnabled()).thenReturn(true);
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(getTestMethod());
        when(joinPoint.getArgs()).thenReturn(new Object[]{"my query"});
        when(cacheManager.getCache(anyString())).thenReturn(cache);
        when(cache.get(any(CacheKey.class))).thenReturn(Optional.empty());
        when(joinPoint.proceed()).thenReturn("result");

        // Use #a0 (argument index notation) instead of #query for parameter name discovery
        io.github.jamalianpour.semanticcache.spring.annotation.SemanticCache annotation =
                createCacheAnnotation(true, "", "", "#a0", new String[]{}, "", "", "", false);

        // When
        aspect.aroundCache(joinPoint, annotation);

        // Then
        ArgumentCaptor<CacheKey> keyCaptor = ArgumentCaptor.forClass(CacheKey.class);
        verify(cache).get(keyCaptor.capture());
        assertEquals("my query", keyCaptor.getValue().query());
    }

    @Test
    @DisplayName("Should evaluate condition and skip caching when false")
    void shouldEvaluateConditionAndSkipCachingWhenFalse() throws Throwable {
        // Given
        when(properties.isEnabled()).thenReturn(true);
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(getTestMethod());
        when(joinPoint.getArgs()).thenReturn(new Object[]{"ab"}); // Short query
        when(joinPoint.proceed()).thenReturn("result");

        // Condition: use #a0 (argument index) since parameter names may not be discoverable
        io.github.jamalianpour.semanticcache.spring.annotation.SemanticCache annotation =
                createCacheAnnotation(true, "", "", "", new String[]{}, "", "#a0.length() > 5", "", false);

        // When
        Object result = aspect.aroundCache(joinPoint, annotation);

        // Then
        assertEquals("result", result);
        verify(cacheManager, never()).getCache(anyString());
    }

    @Test
    @DisplayName("Should clear all entries on evict with allEntries=true")
    void shouldClearAllEntriesOnEvictWithAllEntries() throws Throwable {
        // Given
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(getTestMethod());
        when(joinPoint.getArgs()).thenReturn(new Object[]{"test"});
        when(cacheManager.getCache(anyString())).thenReturn(cache);
        when(joinPoint.proceed()).thenReturn("result");

        SemanticCacheEvict annotation = createEvictAnnotation("", "", 1.0, true, false, "");

        // When
        aspect.aroundEvict(joinPoint, annotation);

        // Then
        verify(cache).clear();
    }

    @Test
    @DisplayName("Should evict before invocation when specified")
    void shouldEvictBeforeInvocationWhenSpecified() throws Throwable {
        // Given
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(getTestMethod());
        when(joinPoint.getArgs()).thenReturn(new Object[]{"test"});
        when(cacheManager.getCache(anyString())).thenReturn(cache);
        when(joinPoint.proceed()).thenReturn("result");

        SemanticCacheEvict annotation = createEvictAnnotation("", "", 1.0, true, true, "");

        // When
        aspect.aroundEvict(joinPoint, annotation);

        // Then
        verify(cache).clear();
        verify(joinPoint).proceed();
    }

    @Test
    @DisplayName("Should skip eviction when condition is false")
    void shouldSkipEvictionWhenConditionIsFalse() throws Throwable {
        // Given
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(getTestMethod());
        when(joinPoint.getArgs()).thenReturn(new Object[]{"ab"}); // Short string
        when(joinPoint.proceed()).thenReturn("result");

        // Use #a0 (argument index) since parameter names may not be discoverable
        SemanticCacheEvict annotation = createEvictAnnotation("", "", 1.0, true, false, "#a0.length() > 5");

        // When
        aspect.aroundEvict(joinPoint, annotation);

        // Then
        verify(cacheManager, never()).getCache(anyString());
        verify(joinPoint).proceed();
    }

    // Helper methods
    private Method getTestMethod() throws NoSuchMethodException {
        return TestClass.class.getMethod("testMethod", String.class);
    }

    private Method getTestMethodWithIntParam() throws NoSuchMethodException {
        return TestClass.class.getMethod("testMethodWithInt", int.class);
    }

    private io.github.jamalianpour.semanticcache.spring.annotation.SemanticCache createCacheAnnotation(
            boolean enabled, String namespace, String ttl, String key,
            String[] contextKeys, String contextResolver, String condition, String unless, boolean async) {

        return new io.github.jamalianpour.semanticcache.spring.annotation.SemanticCache() {
            @Override
            public Class<? extends java.lang.annotation.Annotation> annotationType() {
                return io.github.jamalianpour.semanticcache.spring.annotation.SemanticCache.class;
            }

            @Override
            public String namespace() { return namespace; }

            @Override
            public double similarity() { return -1; }

            @Override
            public String ttl() { return ttl; }

            @Override
            public String key() { return key; }

            @Override
            public String[] contextKeys() { return contextKeys; }

            @Override
            public String contextResolver() { return contextResolver; }

            @Override
            public String condition() { return condition; }

            @Override
            public String unless() { return unless; }

            @Override
            public boolean enabled() { return enabled; }

            @Override
            public boolean async() { return async; }
        };
    }

    private SemanticCacheEvict createEvictAnnotation(
            String namespace, String key, double similarity,
            boolean allEntries, boolean beforeInvocation, String condition) {

        return new SemanticCacheEvict() {
            @Override
            public Class<? extends java.lang.annotation.Annotation> annotationType() {
                return SemanticCacheEvict.class;
            }

            @Override
            public String namespace() { return namespace; }

            @Override
            public String key() { return key; }

            @Override
            public double similarity() { return similarity; }

            @Override
            public boolean allEntries() { return allEntries; }

            @Override
            public boolean beforeInvocation() { return beforeInvocation; }

            @Override
            public String condition() { return condition; }
        };
    }

    // Test class for reflection
    public static class TestClass {
        public String testMethod(String query) {
            return "result for " + query;
        }

        public String testMethodWithInt(int value) {
            return "result for " + value;
        }
    }
}

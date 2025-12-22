package io.github.jamalianpour.semanticcache.spring.aspect;

import io.github.jamalianpour.semanticcache.core.CacheHit;
import io.github.jamalianpour.semanticcache.core.CacheKey;
import io.github.jamalianpour.semanticcache.core.SemanticCacheManager;
import io.github.jamalianpour.semanticcache.spring.annotation.SemanticCache;
import io.github.jamalianpour.semanticcache.spring.annotation.SemanticCacheable;
import io.github.jamalianpour.semanticcache.spring.annotation.SemanticCacheEvict;
import io.github.jamalianpour.semanticcache.spring.config.SemanticCacheProperties;
import io.github.jamalianpour.semanticcache.spring.context.CacheContextResolver;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.context.expression.BeanFactoryResolver;
import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Aspect that intercepts methods annotated with @SemanticCache.
 */
@Aspect
public class SemanticCacheAspect {

    private static final Logger log = LoggerFactory.getLogger(SemanticCacheAspect.class);

    private final SemanticCacheManager cacheManager;
    private final SemanticCacheProperties properties;
    private final BeanFactory beanFactory;
    private final ExpressionParser parser = new SpelExpressionParser();
    private final ParameterNameDiscoverer parameterNameDiscoverer = new DefaultParameterNameDiscoverer();

    /**
     * Constructs a new SemanticCacheAspect with the required dependencies.
     *
     * @param cacheManager The cache manager to handle cache operations
     * @param properties Configuration properties for the semantic cache
     * @param beanFactory The Spring bean factory for resolving beans
     */
    public SemanticCacheAspect(
            SemanticCacheManager cacheManager,
            SemanticCacheProperties properties,
            BeanFactory beanFactory) {
        this.cacheManager = cacheManager;
        this.properties = properties;
        this.beanFactory = beanFactory;
    }

    /**
     * Aspect that handles caching for methods annotated with @SemanticCache.
     * This method implements the around advice that caches method results based on the query and context.
     *
     * @param joinPoint The join point for the method being intercepted
     * @param cacheAnnotation The @SemanticCache annotation on the method
     * @return The cached result if available, otherwise the result of the method execution
     * @throws Throwable if the intercepted method throws an exception
     */
    @Around("@annotation(cacheAnnotation)")
    public Object aroundCache(ProceedingJoinPoint joinPoint, SemanticCache cacheAnnotation) throws Throwable {
        // Check if caching is enabled globally and on annotation
        if (!properties.isEnabled() || !cacheAnnotation.enabled()) {
            return joinPoint.proceed();
        }

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Object[] args = joinPoint.getArgs();

        // Create evaluation context for SpEL
        StandardEvaluationContext evalContext = createEvaluationContext(method, args);

        // Evaluate condition
        if (!evaluateCondition(cacheAnnotation.condition(), evalContext)) {
            return joinPoint.proceed();
        }

        // Resolve cache key (query)
        String query = resolveKey(cacheAnnotation.key(), method, args, evalContext);
        if (query == null || query.isEmpty()) {
            log.warn("Could not resolve cache key for method: {}", method.getName());
            return joinPoint.proceed();
        }

        // Resolve context
        Map<String, String> context = resolveContext(cacheAnnotation, args, evalContext);
        CacheKey cacheKey = new CacheKey(query, context);

        // Resolve namespace
        String namespace = resolveNamespace(cacheAnnotation.namespace(), method);

        // Get cache instance
        io.github.jamalianpour.semanticcache.core.SemanticCache cache = cacheManager.getCache(namespace);

        // Check cache
        Optional<CacheHit> hit = cache.get(cacheKey);
        if (hit.isPresent()) {
            log.debug("Cache hit for namespace={}, query={}, similarity={}",
                    namespace, truncate(query), hit.get().similarity());
            return hit.get().response();
        }

        // Cache miss - execute method
        Object result = joinPoint.proceed();

        // Evaluate unless condition
        evalContext.setVariable("result", result);
        if (evaluateUnless(cacheAnnotation.unless(), evalContext)) {
            return result;
        }

        // Store in cache
        if (result != null) {
            String response = result.toString();

            if (cacheAnnotation.async()) {
                CompletableFuture.runAsync(() -> cache.put(cacheKey, response));
            } else {
                cache.put(cacheKey, response);
            }

            log.debug("Cached response for namespace={}, query={}", namespace, truncate(query));
        }

        return result;
    }

    /**
     * Aspect that handles caching for methods annotated with @SemanticCacheable.
     * This method implements the around advice that caches method results with simpler configuration.
     *
     * @param joinPoint The join point for the method being intercepted
     * @param cacheableAnnotation The @SemanticCacheable annotation on the method
     * @return The cached result if available, otherwise the result of the method execution
     * @throws Throwable if the intercepted method throws an exception
     */
    @Around("@annotation(cacheableAnnotation)")
    public Object aroundCacheable(ProceedingJoinPoint joinPoint, SemanticCacheable cacheableAnnotation) throws Throwable {
        // Check if caching is enabled globally
        if (!properties.isEnabled()) {
            return joinPoint.proceed();
        }

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Object[] args = joinPoint.getArgs();

        // Create evaluation context for SpEL
        StandardEvaluationContext evalContext = createEvaluationContext(method, args);

        // Evaluate condition
        if (!evaluateCondition(cacheableAnnotation.condition(), evalContext)) {
            return joinPoint.proceed();
        }

        // Resolve cache key (query)
        String query = resolveKey(cacheableAnnotation.key(), method, args, evalContext);
        if (query == null || query.isEmpty()) {
            log.warn("Could not resolve cache key for method: {}", method.getName());
            return joinPoint.proceed();
        }

        // Resolve context
        Map<String, String> context = resolveCacheableContext(cacheableAnnotation, args, evalContext);
        CacheKey cacheKey = new CacheKey(query, context);

        // Resolve namespace
        String namespace = resolveNamespace(cacheableAnnotation.namespace(), method);

        // Get cache instance
        io.github.jamalianpour.semanticcache.core.SemanticCache cache = cacheManager.getCache(namespace);

        // Check cache
        Optional<CacheHit> hit = cache.get(cacheKey);
        if (hit.isPresent()) {
            log.debug("Cache hit for namespace={}, query={}, similarity={}",
                    namespace, truncate(query), hit.get().similarity());
            return hit.get().response();
        }

        // Cache miss - execute method
        Object result = joinPoint.proceed();

        // Evaluate unless condition
        evalContext.setVariable("result", result);
        if (evaluateUnless(cacheableAnnotation.unless(), evalContext)) {
            return result;
        }

        // Store in cache
        if (result != null) {
            String response = result.toString();
            cache.put(cacheKey, response);
            log.debug("Cached response for namespace={}, query={}", namespace, truncate(query));
        }

        return result;
    }

    /**
     * Aspect that handles cache eviction for methods annotated with @SemanticCacheEvict.
     * This method implements the around advice that evicts cache entries based on the configuration.
     *
     * @param joinPoint The join point for the method being intercepted
     * @param evictAnnotation The @SemanticCacheEvict annotation on the method
     * @return The result of the method execution
     * @throws Throwable if the intercepted method throws an exception
     */
    @Around("@annotation(evictAnnotation)")
    public Object aroundEvict(ProceedingJoinPoint joinPoint, SemanticCacheEvict evictAnnotation) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Object[] args = joinPoint.getArgs();

        StandardEvaluationContext evalContext = createEvaluationContext(method, args);

        // Check condition
        if (!evaluateCondition(evictAnnotation.condition(), evalContext)) {
            return joinPoint.proceed();
        }

        String namespace = resolveNamespace(evictAnnotation.namespace(), method);
        io.github.jamalianpour.semanticcache.core.SemanticCache cache = cacheManager.getCache(namespace);

        // Evict before if specified
        if (evictAnnotation.beforeInvocation()) {
            performEviction(cache, evictAnnotation, evalContext);
        }

        Object result = joinPoint.proceed();

        // Evict after (default)
        if (!evictAnnotation.beforeInvocation()) {
            performEviction(cache, evictAnnotation, evalContext);
        }

        return result;
    }

    /**
     * Performs the actual cache eviction based on the annotation configuration.
     *
     * @param cache The cache instance to perform eviction on
     * @param annotation The @SemanticCacheEvict annotation with eviction configuration
     * @param evalContext The evaluation context for SpEL expressions
     */
    private void performEviction(
            io.github.jamalianpour.semanticcache.core.SemanticCache cache,
            SemanticCacheEvict annotation,
            StandardEvaluationContext evalContext) {

        if (annotation.allEntries()) {
            cache.clear();
            log.debug("Cleared all entries from cache");
        } else if (!annotation.key().isEmpty()) {
            String query = parser.parseExpression(annotation.key())
                    .getValue(evalContext, String.class);

            if (query != null) {
                if (annotation.similarity() < 1.0) {
                    cache.evictSimilar(query, annotation.similarity());
                } else {
                    cache.evict(query);
                }
                log.debug("Evicted entries for query: {}", truncate(query));
            }
        }
    }

    /**
     * Creates an evaluation context for SpEL expressions.
     *
     * @param method The method being intercepted
     * @param args The method arguments
     * @return A configured StandardEvaluationContext
     */
    private StandardEvaluationContext createEvaluationContext(Method method, Object[] args) {
        MethodBasedEvaluationContext context = new MethodBasedEvaluationContext(
                null, method, args, parameterNameDiscoverer);
        context.setBeanResolver(new BeanFactoryResolver(beanFactory));
        return context;
    }

    /**
     * Resolves the cache key from the method parameters or annotation.
     *
     * @param keyExpression The SpEL expression for the key
     * @param method The intercepted method
     * @param args The method arguments
     * @param evalContext The evaluation context
     * @return The resolved cache key, or null if it cannot be resolved
     */
    private String resolveKey(String keyExpression, Method method, Object[] args, StandardEvaluationContext evalContext) {
        // If key expression is provided, evaluate it
        if (keyExpression != null && !keyExpression.isEmpty()) {
            return parser.parseExpression(keyExpression).getValue(evalContext, String.class);
        }

        // Default: use first String parameter
        for (Object arg : args) {
            if (arg instanceof String) {
                return (String) arg;
            }
        }

        return null;
    }

    /**
     * Resolves the context map for the cache key from the annotation and method parameters.
     *
     * @param annotation The @SemanticCache annotation
     * @param args The method arguments
     * @param evalContext The evaluation context
     * @return A map of context key-value pairs
     */
    private Map<String, String> resolveContext(SemanticCache annotation, Object[] args, StandardEvaluationContext evalContext) {
        Map<String, String> context = new HashMap<>();

        // From annotation contextKeys
        for (String keyExpr : annotation.contextKeys()) {
            if (keyExpr != null && !keyExpr.isEmpty()) {
                try {
                    Object value = parser.parseExpression(keyExpr).getValue(evalContext);
                    if (value != null) {
                        // Use expression as key name, or extract parameter name
                        String keyName = keyExpr.startsWith("#") ? keyExpr.substring(1) : keyExpr;
                        context.put(keyName, value.toString());
                    }
                } catch (Exception e) {
                    log.warn("Failed to evaluate context key: {}", keyExpr);
                }
            }
        }

        // From context resolver bean
        if (!annotation.contextResolver().isEmpty()) {
            try {
                CacheContextResolver resolver = beanFactory.getBean(
                        annotation.contextResolver(), CacheContextResolver.class);
                context.putAll(resolver.resolveContext());
            } catch (Exception e) {
                log.warn("Failed to get context resolver bean: {}", annotation.contextResolver());
            }
        }

        return context;
    }

    /**
     * Resolves the context map for the @SemanticCacheable annotation.
     *
     * @param annotation The @SemanticCacheable annotation
     * @param args The method arguments
     * @param evalContext The evaluation context
     * @return A map of context key-value pairs
     */
    private Map<String, String> resolveCacheableContext(SemanticCacheable annotation, Object[] args, StandardEvaluationContext evalContext) {
        Map<String, String> context = new HashMap<>();

        // From annotation contextKeys
        for (String keyExpr : annotation.contextKeys()) {
            if (keyExpr != null && !keyExpr.isEmpty()) {
                try {
                    Object value = parser.parseExpression(keyExpr).getValue(evalContext);
                    if (value != null) {
                        // Use expression as key name, or extract parameter name
                        String keyName = keyExpr.startsWith("#") ? keyExpr.substring(1) : keyExpr;
                        context.put(keyName, value.toString());
                    }
                } catch (Exception e) {
                    log.warn("Failed to evaluate context key: {}", keyExpr);
                }
            }
        }

        return context;
    }

    /**
     * Resolves the cache namespace from the annotation or generates a default one.
     *
     * @param namespace The namespace from the annotation (can be empty)
     * @param method The intercepted method
     * @return The resolved namespace
     */
    private String resolveNamespace(String namespace, Method method) {
        if (namespace != null && !namespace.isEmpty()) {
            return namespace;
        }
        return method.getDeclaringClass().getSimpleName() + ":" + method.getName();
    }

    /**
     * Evaluates the condition expression if present.
     *
     * @param condition The condition expression to evaluate
     * @param context The evaluation context
     * @return true if the condition evaluates to true or is empty, false otherwise
     */
    private boolean evaluateCondition(String condition, StandardEvaluationContext context) {
        if (condition == null || condition.isEmpty()) {
            return true;
        }
        Boolean result = parser.parseExpression(condition).getValue(context, Boolean.class);
        return result != null && result;
    }

    /**
     * Evaluates the unless expression if present.
     *
     * @param unless The unless expression to evaluate
     * @param context The evaluation context
     * @return true if the unless condition evaluates to true, false otherwise
     */
    private boolean evaluateUnless(String unless, StandardEvaluationContext context) {
        if (unless == null || unless.isEmpty()) {
            return false;
        }
        Boolean result = parser.parseExpression(unless).getValue(context, Boolean.class);
        return result != null && result;
    }

    /**
     * Truncates a string for logging purposes.
     *
     * @param text The text to truncate
     * @return The truncated text with "..." if it was longer than 50 characters
     */
    private String truncate(String text) {
        return text.length() > 50 ? text.substring(0, 50) + "..." : text;
    }
}
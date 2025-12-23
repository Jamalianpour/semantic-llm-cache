package io.github.jamalianpour.semanticcache.spring.context;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Context resolver that extracts information from HTTP request.
 */
public class RequestContextResolver implements CacheContextResolver {

    private static final Logger log = LoggerFactory.getLogger(RequestContextResolver.class);

    private final List<String> headerNames;

    /**
     * Creates a RequestContextResolver with default headers (X-Tenant-Id, X-User-Id).
     */
    public RequestContextResolver() {
        this(List.of("X-Tenant-Id", "X-User-Id"));
    }

    /**
     * Creates a RequestContextResolver with custom header names.
     *
     * @param headerNames The list of HTTP header names to extract
     */
    public RequestContextResolver(List<String> headerNames) {
        this.headerNames = headerNames;
    }

    @Override
    public Map<String, String> resolveContext() {
        Map<String, String> context = new HashMap<>();

        try {
            Class<?> requestContextHolder = Class.forName(
                    "org.springframework.web.context.request.RequestContextHolder"
            );

            Object requestAttributes = requestContextHolder
                    .getMethod("getRequestAttributes")
                    .invoke(null);

            if (requestAttributes != null) {
                Object request = requestAttributes.getClass()
                        .getMethod("getRequest")
                        .invoke(requestAttributes);

                if (request != null) {
                    for (String headerName : headerNames) {
                        Object headerValue = request.getClass()
                                .getMethod("getHeader", String.class)
                                .invoke(request, headerName);

                        if (headerValue != null) {
                            context.put(headerName, headerValue.toString());
                        }
                    }
                }
            }
        } catch (ClassNotFoundException e) {
            log.debug("Web context not available");
        } catch (Exception e) {
            log.warn("Failed to resolve request context: {}", e.getMessage());
        }

        return context;
    }
}

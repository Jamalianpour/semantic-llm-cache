package io.github.jamalianpour.semanticcache.spring.context;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Context resolver that extracts user information from Spring Security context.
 * This is a basic implementation - customize as needed.
 */
public class SecurityContextResolver implements CacheContextResolver {

    private static final Logger log = LoggerFactory.getLogger(SecurityContextResolver.class);

    @Override
    public Map<String, String> resolveContext() {
        Map<String, String> context = new HashMap<>();

        try {
            // Try to get Spring Security context if available
            Class<?> securityContextHolder = Class.forName(
                    "org.springframework.security.core.context.SecurityContextHolder"
            );

            Object securityContext = securityContextHolder
                    .getMethod("getContext")
                    .invoke(null);

            if (securityContext != null) {
                Object authentication = securityContext.getClass()
                        .getMethod("getAuthentication")
                        .invoke(securityContext);

                if (authentication != null) {
                    Object principal = authentication.getClass()
                            .getMethod("getName")
                            .invoke(authentication);

                    if (principal != null) {
                        context.put("userId", principal.toString());
                    }
                }
            }
        } catch (ClassNotFoundException e) {
            // Spring Security not available
            log.debug("Spring Security not available");
        } catch (Exception e) {
            log.warn("Failed to resolve security context: {}", e.getMessage());
        }

        return context;
    }
}
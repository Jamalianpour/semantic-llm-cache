package io.github.jamalianpour.semanticcache.core.exception;

/**
 * Base exception for all semantic cache operations.
 */
public class SemanticCacheException extends RuntimeException {

    public SemanticCacheException(String message) {
        super(message);
    }

    public SemanticCacheException(String message, Throwable cause) {
        super(message, cause);
    }
}
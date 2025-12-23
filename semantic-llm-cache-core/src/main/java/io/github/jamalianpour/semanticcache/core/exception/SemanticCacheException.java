package io.github.jamalianpour.semanticcache.core.exception;

/**
 * Base exception for all semantic cache operations.
 */
public class SemanticCacheException extends RuntimeException {

    /**
     * Creates a new SemanticCacheException with the specified message.
     *
     * @param message The detail message describing the error
     */
    public SemanticCacheException(String message) {
        super(message);
    }

    /**
     * Creates a new SemanticCacheException with the specified message and cause.
     *
     * @param message The detail message describing the error
     * @param cause The underlying cause of this exception
     */
    public SemanticCacheException(String message, Throwable cause) {
        super(message, cause);
    }
}
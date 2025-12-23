package io.github.jamalianpour.semanticcache.core.exception;

/**
 * Exception thrown when embedding generation fails.
 */
public class EmbeddingException extends SemanticCacheException {

    /**
     * Creates a new EmbeddingException with the specified message.
     *
     * @param message The detail message describing the error
     */
    public EmbeddingException(String message) {
        super(message);
    }

    /**
     * Creates a new EmbeddingException with the specified message and cause.
     *
     * @param message The detail message describing the error
     * @param cause The underlying cause of this exception
     */
    public EmbeddingException(String message, Throwable cause) {
        super(message, cause);
    }
}
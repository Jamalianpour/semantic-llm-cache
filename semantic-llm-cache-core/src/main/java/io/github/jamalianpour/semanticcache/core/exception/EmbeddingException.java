package io.github.jamalianpour.semanticcache.core.exception;

/**
 * Exception thrown when embedding generation fails.
 */
public class EmbeddingException extends SemanticCacheException {

    public EmbeddingException(String message) {
        super(message);
    }

    public EmbeddingException(String message, Throwable cause) {
        super(message, cause);
    }
}
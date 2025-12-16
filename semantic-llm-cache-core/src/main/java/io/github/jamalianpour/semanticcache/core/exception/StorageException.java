package io.github.jamalianpour.semanticcache.core.exception;

/**
 * Exception thrown when storage operations fail.
 */
public class StorageException extends SemanticCacheException {

    public StorageException(String message) {
        super(message);
    }

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
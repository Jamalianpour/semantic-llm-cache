package io.github.jamalianpour.semanticcache.core.exception;

/**
 * Exception thrown when storage operations fail.
 */
public class StorageException extends SemanticCacheException {

    /**
     * Creates a new StorageException with the specified message.
     *
     * @param message The detail message describing the error
     */
    public StorageException(String message) {
        super(message);
    }

    /**
     * Creates a new StorageException with the specified message and cause.
     *
     * @param message The detail message describing the error
     * @param cause The underlying cause of this exception
     */
    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
package io.github.jamalianpour.semanticcache.storage.memory;

/**
 * Configuration for in-memory vector storage.
 */
public record InMemoryStorageConfig(
        long maxEntries,
        boolean enableExpirationCheck
) {
    /**
     * Creates an InMemoryStorageConfig with default settings.
     *
     * @return A new InMemoryStorageConfig with default values
     */
    public static InMemoryStorageConfig defaults() {
        return new InMemoryStorageConfig(50_000, true);
    }

    /**
     * Creates a new builder for constructing InMemoryStorageConfig.
     *
     * @return A new Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder class for constructing InMemoryStorageConfig instances.
     */
    public static class Builder {
        private long maxEntries = 50_000;
        private boolean enableExpirationCheck = true;

        /** Sets the maximum number of entries. @param maxEntries The max entries @return This builder */
        public Builder maxEntries(long maxEntries) {
            this.maxEntries = maxEntries;
            return this;
        }

        /** Enables or disables expiration checking. @param enable true to enable @return This builder */
        public Builder enableExpirationCheck(boolean enable) {
            this.enableExpirationCheck = enable;
            return this;
        }

        /**
         * Builds a new InMemoryStorageConfig with the configured values.
         *
         * @return A new InMemoryStorageConfig instance
         */
        public InMemoryStorageConfig build() {
            return new InMemoryStorageConfig(maxEntries, enableExpirationCheck);
        }
    }
}
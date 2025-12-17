package io.github.jamalianpour.semanticcache.storage.memory;

/**
 * Configuration for in-memory vector storage.
 */
public record InMemoryStorageConfig(
        long maxEntries,
        boolean enableExpirationCheck
) {
    public static InMemoryStorageConfig defaults() {
        return new InMemoryStorageConfig(50_000, true);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private long maxEntries = 50_000;
        private boolean enableExpirationCheck = true;

        public Builder maxEntries(long maxEntries) {
            this.maxEntries = maxEntries;
            return this;
        }

        public Builder enableExpirationCheck(boolean enable) {
            this.enableExpirationCheck = enable;
            return this;
        }

        public InMemoryStorageConfig build() {
            return new InMemoryStorageConfig(maxEntries, enableExpirationCheck);
        }
    }
}
package io.github.jamalianpour.semanticcache.core.storage;


/**
 * Configuration for vector index creation.
 */
public record IndexConfig(
        String indexName,
        int dimensions,
        IndexType indexType,
        DistanceMetric distanceMetric,
        int hnswM,
        int hnswEfConstruction
) {
    public enum IndexType {
        FLAT, HNSW, IVFFLAT
    }

    public enum DistanceMetric {
        COSINE, EUCLIDEAN, DOT_PRODUCT
    }

    /**
     * Creates a default IndexConfig with HNSW index type and cosine distance.
     *
     * @param dimensions The number of dimensions for the vectors
     * @return A new IndexConfig with default settings
     */
    public static IndexConfig defaults(int dimensions) {
        return new IndexConfig(
                "semantic-cache",
                dimensions,
                IndexType.HNSW,
                DistanceMetric.COSINE,
                16,
                100
        );
    }

    /**
     * Creates a new builder for constructing an IndexConfig.
     *
     * @return A new Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder class for constructing IndexConfig instances.
     */
    public static class Builder {
        private String indexName = "semantic-cache";
        private int dimensions = 1536;
        private IndexType indexType = IndexType.HNSW;
        private DistanceMetric distanceMetric = DistanceMetric.COSINE;
        private int hnswM = 16;
        private int hnswEfConstruction = 100;

        /** Sets the index name. @param indexName The index name @return This builder */
        public Builder indexName(String indexName) { this.indexName = indexName; return this; }
        /** Sets the vector dimensions. @param dimensions The number of dimensions @return This builder */
        public Builder dimensions(int dimensions) { this.dimensions = dimensions; return this; }
        /** Sets the index type. @param indexType The index type @return This builder */
        public Builder indexType(IndexType indexType) { this.indexType = indexType; return this; }
        /** Sets the distance metric. @param distanceMetric The distance metric @return This builder */
        public Builder distanceMetric(DistanceMetric distanceMetric) { this.distanceMetric = distanceMetric; return this; }
        /** Sets the HNSW M parameter. @param hnswM The M parameter for HNSW index @return This builder */
        public Builder hnswM(int hnswM) { this.hnswM = hnswM; return this; }
        /** Sets the HNSW efConstruction parameter. @param hnswEfConstruction The efConstruction value @return This builder */
        public Builder hnswEfConstruction(int hnswEfConstruction) { this.hnswEfConstruction = hnswEfConstruction; return this; }

        /**
         * Builds a new IndexConfig with the configured values.
         *
         * @return A new IndexConfig instance
         */
        public IndexConfig build() {
            return new IndexConfig(indexName, dimensions, indexType, distanceMetric, hnswM, hnswEfConstruction);
        }
    }
}

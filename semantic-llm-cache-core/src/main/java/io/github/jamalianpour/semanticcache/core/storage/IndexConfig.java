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

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String indexName = "semantic-cache";
        private int dimensions = 1536;
        private IndexType indexType = IndexType.HNSW;
        private DistanceMetric distanceMetric = DistanceMetric.COSINE;
        private int hnswM = 16;
        private int hnswEfConstruction = 100;

        public Builder indexName(String indexName) { this.indexName = indexName; return this; }
        public Builder dimensions(int dimensions) { this.dimensions = dimensions; return this; }
        public Builder indexType(IndexType indexType) { this.indexType = indexType; return this; }
        public Builder distanceMetric(DistanceMetric distanceMetric) { this.distanceMetric = distanceMetric; return this; }
        public Builder hnswM(int hnswM) { this.hnswM = hnswM; return this; }
        public Builder hnswEfConstruction(int hnswEfConstruction) { this.hnswEfConstruction = hnswEfConstruction; return this; }

        public IndexConfig build() {
            return new IndexConfig(indexName, dimensions, indexType, distanceMetric, hnswM, hnswEfConstruction);
        }
    }
}

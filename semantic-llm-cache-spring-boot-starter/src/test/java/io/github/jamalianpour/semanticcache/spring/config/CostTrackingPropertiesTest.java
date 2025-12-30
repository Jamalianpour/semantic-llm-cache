package io.github.jamalianpour.semanticcache.spring.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Cost Tracking Properties Tests")
class CostTrackingPropertiesTest {

    @Test
    @DisplayName("Should have default values")
    void shouldHaveDefaultValues() {
        SemanticCacheProperties.CostTrackingProperties props = new SemanticCacheProperties.CostTrackingProperties();

        assertTrue(props.isEnabled());
        assertEquals(0.02, props.getCostPerApiCall());
    }

    @Test
    @DisplayName("Should disable cost tracking")
    void shouldDisableCostTracking() {
        SemanticCacheProperties.CostTrackingProperties props = new SemanticCacheProperties.CostTrackingProperties();
        props.setEnabled(false);

        assertFalse(props.isEnabled());
    }

    @Test
    @DisplayName("Should set cost per API call")
    void shouldSetCostPerApiCall() {
        SemanticCacheProperties.CostTrackingProperties props = new SemanticCacheProperties.CostTrackingProperties();
        props.setCostPerApiCall(0.05);

        assertEquals(0.05, props.getCostPerApiCall());
    }

    @Test
    @DisplayName("Should allow zero cost")
    void shouldAllowZeroCost() {
        SemanticCacheProperties.CostTrackingProperties props = new SemanticCacheProperties.CostTrackingProperties();
        props.setCostPerApiCall(0.0);

        assertEquals(0.0, props.getCostPerApiCall());
    }
}

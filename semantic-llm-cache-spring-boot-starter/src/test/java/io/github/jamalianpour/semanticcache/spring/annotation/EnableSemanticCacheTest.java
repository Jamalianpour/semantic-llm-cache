package io.github.jamalianpour.semanticcache.spring.annotation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for the @EnableSemanticCache annotation.
 * Note: Integration tests with full auto-configuration are in a separate test class.
 * These tests verify the annotation's metadata and basic structure.
 */
@DisplayName("Enable Semantic Cache Annotation Tests")
class EnableSemanticCacheTest {

    @Test
    @DisplayName("Annotation should be documented")
    void annotationShouldBeDocumented() {
        assertThat(EnableSemanticCache.class.isAnnotationPresent(java.lang.annotation.Documented.class))
                .isTrue();
    }

    @Test
    @DisplayName("Annotation should have RUNTIME retention")
    void annotationShouldHaveRuntimeRetention() {
        java.lang.annotation.Retention retention =
                EnableSemanticCache.class.getAnnotation(java.lang.annotation.Retention.class);
        assertThat(retention).isNotNull();
        assertThat(retention.value()).isEqualTo(java.lang.annotation.RetentionPolicy.RUNTIME);
    }

    @Test
    @DisplayName("Annotation should target TYPE")
    void annotationShouldTargetType() {
        java.lang.annotation.Target target =
                EnableSemanticCache.class.getAnnotation(java.lang.annotation.Target.class);
        assertThat(target).isNotNull();
        assertThat(target.value()).contains(java.lang.annotation.ElementType.TYPE);
    }

    @Test
    @DisplayName("Annotation should import SemanticCacheAutoConfiguration")
    void annotationShouldImportSemanticCacheAutoConfiguration() {
        org.springframework.context.annotation.Import importAnnotation =
                EnableSemanticCache.class.getAnnotation(org.springframework.context.annotation.Import.class);
        assertThat(importAnnotation).isNotNull();
        assertThat(importAnnotation.value())
                .hasSize(1)
                .containsExactly(io.github.jamalianpour.semanticcache.spring.config.SemanticCacheAutoConfiguration.class);
    }
}

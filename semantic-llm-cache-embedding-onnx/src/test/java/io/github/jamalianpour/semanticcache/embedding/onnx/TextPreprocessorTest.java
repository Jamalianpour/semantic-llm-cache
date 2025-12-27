package io.github.jamalianpour.semanticcache.embedding.onnx;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Text Preprocessor Tests")
class TextPreprocessorTest {

    @Test
    @DisplayName("Should normalize whitespace")
    void shouldNormalizeWhitespace() {
        String result = TextPreprocessor.normalize("hello   world\t\ntest");

        assertEquals("hello world test", result);
    }

    @Test
    @DisplayName("Should trim text")
    void shouldTrimText() {
        String result = TextPreprocessor.normalize("  hello world  ");

        assertEquals("hello world", result);
    }

    @Test
    @DisplayName("Should handle empty string")
    void shouldHandleEmptyString() {
        String result = TextPreprocessor.normalize("");

        assertEquals("", result);
    }

    @Test
    @DisplayName("Should handle null as empty string")
    void shouldHandleNullAsEmptyString() {
        String result = TextPreprocessor.normalize(null);

        assertEquals("", result);
    }

    @Test
    @DisplayName("Should preserve case by default")
    void shouldPreserveCaseByDefault() {
        String result = TextPreprocessor.normalize("Hello WORLD Test");

        assertEquals("Hello WORLD Test", result);
    }

    @Test
    @DisplayName("Should clean text by removing special characters")
    void shouldCleanTextByRemovingSpecialCharacters() {
        String result = TextPreprocessor.clean("hello@world#test");

        assertEquals("hello world test", result);
    }

    @Test
    @DisplayName("Should preserve allowed punctuation in clean")
    void shouldPreserveAllowedPunctuationInClean() {
        String result = TextPreprocessor.clean("Hello, world! Test's case.");

        assertEquals("Hello, world! Test's case.", result);
    }

    @Test
    @DisplayName("Should truncate to tokens")
    void shouldTruncateToTokens() {
        String longText = "word ".repeat(500); // 2500 characters

        String result = TextPreprocessor.truncateToTokens(longText, 100);

        assertTrue(result.length() <= 400); // 100 tokens * 4 chars
    }

    @Test
    @DisplayName("Should not truncate short text")
    void shouldNotTruncateShortText() {
        String shortText = "hello world";

        String result = TextPreprocessor.truncateToTokens(shortText, 100);

        assertEquals(shortText, result);
    }

    @Test
    @DisplayName("Should prepare query with prefix")
    void shouldPrepareQueryWithPrefix() {
        String result = TextPreprocessor.prepareQuery("what is AI?", "query: ");

        assertEquals("query: what is AI?", result);
    }

    @Test
    @DisplayName("Should prepare query without prefix")
    void shouldPrepareQueryWithoutPrefix() {
        String result = TextPreprocessor.prepareQuery("what is AI?", null);

        assertEquals("what is AI?", result);
    }

    @Test
    @DisplayName("Should prepare passage with prefix")
    void shouldPreparePassageWithPrefix() {
        String result = TextPreprocessor.preparePassage("AI is artificial intelligence", "passage: ");

        assertEquals("passage: AI is artificial intelligence", result);
    }
}

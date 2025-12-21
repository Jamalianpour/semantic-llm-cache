package io.github.jamalianpour.semanticcache.embedding.onnx;

import java.util.regex.Pattern;

/**
 * Text preprocessing utilities for embedding generation.
 */
public final class TextPreprocessor {

    private static final Pattern WHITESPACE = Pattern.compile("\\s+");
    private static final Pattern SPECIAL_CHARS = Pattern.compile("[^\\p{L}\\p{N}\\s.,!?'-]");

    private TextPreprocessor() {}

    /**
     * Basic text normalization.
     */
    public static String normalize(String text) {
        if (text == null) return "";

        // Trim and normalize whitespace
        text = WHITESPACE.matcher(text.trim()).replaceAll(" ");

        return text;
    }

    /**
     * Clean text by removing special characters.
     */
    public static String clean(String text) {
        if (text == null) return "";

        text = normalize(text);
        text = SPECIAL_CHARS.matcher(text).replaceAll(" ");
        text = WHITESPACE.matcher(text).replaceAll(" ");

        return text.trim();
    }

    /**
     * Truncate text to approximate token count.
     * Rough estimation: 1 token ≈ 4 characters.
     */
    public static String truncateToTokens(String text, int maxTokens) {
        if (text == null) return "";

        int maxChars = maxTokens * 4;
        if (text.length() <= maxChars) {
            return text;
        }

        // Try to truncate at word boundary
        int truncateAt = text.lastIndexOf(' ', maxChars);
        if (truncateAt < maxChars / 2) {
            truncateAt = maxChars;
        }

        return text.substring(0, truncateAt);
    }

    /**
     * Prepare query text for embedding (e.g., for E5 models).
     */
    public static String prepareQuery(String text, String prefix) {
        text = normalize(text);
        if (prefix != null && !prefix.isEmpty()) {
            return prefix + text;
        }
        return text;
    }

    /**
     * Prepare passage text for embedding (e.g., for E5 models).
     */
    public static String preparePassage(String text, String prefix) {
        text = normalize(text);
        if (prefix != null && !prefix.isEmpty()) {
            return prefix + text;
        }
        return text;
    }
}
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
     * Normalizes text by trimming and collapsing whitespace.
     *
     * @param text The text to normalize
     * @return The normalized text, or empty string if null
     */
    public static String normalize(String text) {
        if (text == null) return "";

        // Trim and normalize whitespace
        text = WHITESPACE.matcher(text.trim()).replaceAll(" ");

        return text;
    }

    /**
     * Cleans text by removing special characters and normalizing whitespace.
     *
     * @param text The text to clean
     * @return The cleaned text, or empty string if null
     */
    public static String clean(String text) {
        if (text == null) return "";

        text = normalize(text);
        text = SPECIAL_CHARS.matcher(text).replaceAll(" ");
        text = WHITESPACE.matcher(text).replaceAll(" ");

        return text.trim();
    }

    /**
     * Truncates text to an approximate token count.
     * Uses rough estimation of 1 token per 4 characters.
     *
     * @param text The text to truncate
     * @param maxTokens The maximum number of tokens
     * @return The truncated text, or empty string if null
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
     * Prepares query text for embedding by normalizing and adding optional prefix.
     * Useful for models like E5 that require query prefixes.
     *
     * @param text The query text
     * @param prefix Optional prefix to add (e.g., "query: ")
     * @return The prepared query text
     */
    public static String prepareQuery(String text, String prefix) {
        text = normalize(text);
        if (prefix != null && !prefix.isEmpty()) {
            return prefix + text;
        }
        return text;
    }

    /**
     * Prepares passage text for embedding by normalizing and adding optional prefix.
     * Useful for models like E5 that require passage prefixes.
     *
     * @param text The passage text
     * @param prefix Optional prefix to add (e.g., "passage: ")
     * @return The prepared passage text
     */
    public static String preparePassage(String text, String prefix) {
        text = normalize(text);
        if (prefix != null && !prefix.isEmpty()) {
            return prefix + text;
        }
        return text;
    }
}
package com.kafkapublisher.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

/**
 * Utility class for JSON validation and formatting.
 */
public class JsonValidator {

    private static final ObjectMapper objectMapper = new ObjectMapper()
        .enable(SerializationFeature.INDENT_OUTPUT);

    /**
     * Check if a string is valid JSON.
     *
     * @param json The string to validate
     * @return true if valid JSON, false otherwise
     */
    public static boolean isValidJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return false;
        }

        try {
            objectMapper.readTree(json);
            return true;
        } catch (JsonProcessingException e) {
            return false;
        }
    }

    /**
     * Get validation error message for invalid JSON.
     *
     * @param json The invalid JSON string
     * @return Error message describing the problem, or null if valid
     */
    public static String getValidationError(String json) {
        if (json == null || json.trim().isEmpty()) {
            return "JSON cannot be empty";
        }

        try {
            objectMapper.readTree(json);
            return null;
        } catch (JsonProcessingException e) {
            return e.getOriginalMessage();
        }
    }

    /**
     * Format/prettify JSON string.
     *
     * @param json The JSON string to format
     * @return Formatted JSON string
     * @throws JsonProcessingException if JSON is invalid
     */
    public static String formatJson(String json) throws JsonProcessingException {
        JsonNode node = objectMapper.readTree(json);
        return objectMapper.writeValueAsString(node);
    }

    /**
     * Minify JSON string (remove whitespace).
     *
     * @param json The JSON string to minify
     * @return Minified JSON string
     * @throws JsonProcessingException if JSON is invalid
     */
    public static String minifyJson(String json) throws JsonProcessingException {
        ObjectMapper minifyMapper = new ObjectMapper();
        JsonNode node = minifyMapper.readTree(json);
        return minifyMapper.writeValueAsString(node);
    }

    /**
     * Check if string looks like JSON (starts with { or [).
     * This is a quick check without full validation.
     *
     * @param text The text to check
     * @return true if it looks like JSON
     */
    public static boolean looksLikeJson(String text) {
        if (text == null) {
            return false;
        }
        String trimmed = text.trim();
        return trimmed.startsWith("{") || trimmed.startsWith("[");
    }
}

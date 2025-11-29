package com.kafkapublisher.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for JsonValidator utility class.
 */
class JsonValidatorTest {

    @Test
    @DisplayName("Should validate correct JSON object")
    void testValidJsonObject() {
        String json = "{\"name\": \"test\", \"value\": 123}";
        assertTrue(JsonValidator.isValidJson(json));
        assertNull(JsonValidator.getValidationError(json));
    }

    @Test
    @DisplayName("Should validate correct JSON array")
    void testValidJsonArray() {
        String json = "[1, 2, 3, \"test\"]";
        assertTrue(JsonValidator.isValidJson(json));
    }

    @Test
    @DisplayName("Should detect invalid JSON - missing closing brace")
    void testInvalidJsonMissingBrace() {
        String json = "{\"name\": \"test\"";
        assertFalse(JsonValidator.isValidJson(json));
        assertNotNull(JsonValidator.getValidationError(json));
    }

    @Test
    @DisplayName("Should detect invalid JSON - trailing comma")
    void testInvalidJsonTrailingComma() {
        String json = "{\"name\": \"test\",}";
        assertFalse(JsonValidator.isValidJson(json));
    }

    @Test
    @DisplayName("Should detect invalid JSON - unquoted key")
    void testInvalidJsonUnquotedKey() {
        String json = "{name: \"test\"}";
        assertFalse(JsonValidator.isValidJson(json));
    }

    @Test
    @DisplayName("Should handle null input")
    void testNullInput() {
        assertFalse(JsonValidator.isValidJson(null));
        assertEquals("JSON cannot be empty", JsonValidator.getValidationError(null));
    }

    @Test
    @DisplayName("Should handle empty input")
    void testEmptyInput() {
        assertFalse(JsonValidator.isValidJson(""));
        assertFalse(JsonValidator.isValidJson("   "));
    }

    @Test
    @DisplayName("Should format JSON correctly")
    void testFormatJson() throws Exception {
        String compact = "{\"name\":\"test\",\"value\":123}";
        String formatted = JsonValidator.formatJson(compact);

        assertTrue(formatted.contains("\n"));
        assertTrue(formatted.contains("  ")); // Indentation
    }

    @Test
    @DisplayName("Should minify JSON correctly")
    void testMinifyJson() throws Exception {
        String formatted = "{\n  \"name\": \"test\",\n  \"value\": 123\n}";
        String minified = JsonValidator.minifyJson(formatted);

        assertFalse(minified.contains("\n"));
        assertTrue(minified.contains("\"name\":\"test\""));
    }

    @Test
    @DisplayName("Should detect JSON-like strings")
    void testLooksLikeJson() {
        assertTrue(JsonValidator.looksLikeJson("{\"test\": 1}"));
        assertTrue(JsonValidator.looksLikeJson("[1,2,3]"));
        assertTrue(JsonValidator.looksLikeJson("  {\"test\": 1}")); // With whitespace

        assertFalse(JsonValidator.looksLikeJson("plain text"));
        assertFalse(JsonValidator.looksLikeJson(null));
        assertFalse(JsonValidator.looksLikeJson(""));
    }

    @Test
    @DisplayName("Should handle nested JSON")
    void testNestedJson() {
        String json = "{\"outer\": {\"inner\": {\"deep\": [1,2,3]}}}";
        assertTrue(JsonValidator.isValidJson(json));
    }

    @Test
    @DisplayName("Should handle JSON with special characters")
    void testJsonWithSpecialCharacters() {
        String json = "{\"message\": \"Hello\\nWorld\\t!\", \"path\": \"C:\\\\Users\"}";
        assertTrue(JsonValidator.isValidJson(json));
    }

    @Test
    @DisplayName("Should handle unicode in JSON")
    void testJsonWithUnicode() {
        String json = "{\"greeting\": \"こんにちは\", \"emoji\": \"😀\"}";
        assertTrue(JsonValidator.isValidJson(json));
    }
}

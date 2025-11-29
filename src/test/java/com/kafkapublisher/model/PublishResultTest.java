package com.kafkapublisher.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PublishResult model.
 */
class PublishResultTest {

    @Test
    @DisplayName("Should create success result with metadata")
    void testSuccessResult() {
        PublishResult result = PublishResult.success("test-topic", 2, 1234L, 50L);

        assertTrue(result.isSuccess());
        assertEquals("test-topic", result.getTopic());
        assertEquals(2, result.getPartition());
        assertEquals(1234L, result.getOffset());
        assertEquals(50L, result.getLatencyMs());
        assertNull(result.getErrorMessage());
        assertNotNull(result.getTimestamp());
    }

    @Test
    @DisplayName("Should create failure result with error message")
    void testFailureResult() {
        PublishResult result = PublishResult.failure("test-topic", "Connection refused");

        assertFalse(result.isSuccess());
        assertEquals("test-topic", result.getTopic());
        assertEquals("Connection refused", result.getErrorMessage());
        assertNull(result.getPartition());
        assertNull(result.getOffset());
        assertNotNull(result.getTimestamp());
    }

    @Test
    @DisplayName("Should produce descriptive success toString")
    void testSuccessToString() {
        PublishResult result = PublishResult.success("orders", 1, 500L, 25L);
        String str = result.toString();

        assertTrue(str.contains("orders"));
        assertTrue(str.contains("partition=1"));
        assertTrue(str.contains("offset=500"));
        assertTrue(str.contains("25ms"));
    }

    @Test
    @DisplayName("Should produce descriptive failure toString")
    void testFailureToString() {
        PublishResult result = PublishResult.failure("orders", "Timeout");
        String str = result.toString();

        assertTrue(str.contains("Failed"));
        assertTrue(str.contains("orders"));
        assertTrue(str.contains("Timeout"));
    }

    @Test
    @DisplayName("Should set timestamp on creation")
    void testTimestamp() {
        PublishResult result = new PublishResult();
        assertNotNull(result.getTimestamp());
    }
}

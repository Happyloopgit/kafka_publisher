package com.kafkapublisher.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for KafkaMessage model.
 */
class KafkaMessageTest {

    @Test
    @DisplayName("Should create message with default values")
    void testDefaultConstructor() {
        KafkaMessage message = new KafkaMessage();

        assertNotNull(message.getId());
        assertNotNull(message.getHeaders());
        assertTrue(message.getHeaders().isEmpty());
        assertEquals(KafkaMessage.MessageStatus.PENDING, message.getStatus());
        assertNotNull(message.getTimestamp());
    }

    @Test
    @DisplayName("Should create message with topic and payload")
    void testParameterizedConstructor() {
        KafkaMessage message = new KafkaMessage("test-topic", "{\"key\": \"value\"}");

        assertEquals("test-topic", message.getTopic());
        assertEquals("{\"key\": \"value\"}", message.getPayload());
        assertEquals(KafkaMessage.MessageStatus.PENDING, message.getStatus());
    }

    @Test
    @DisplayName("Should add headers correctly")
    void testAddHeaders() {
        KafkaMessage message = new KafkaMessage();
        message.addHeader("correlationId", "123");
        message.addHeader("contentType", "application/json");

        assertEquals(2, message.getHeaders().size());
        assertEquals("123", message.getHeaders().get("correlationId"));
        assertEquals("application/json", message.getHeaders().get("contentType"));
    }

    @Test
    @DisplayName("Should update status correctly")
    void testStatusUpdate() {
        KafkaMessage message = new KafkaMessage("topic", "payload");

        assertEquals(KafkaMessage.MessageStatus.PENDING, message.getStatus());

        message.setStatus(KafkaMessage.MessageStatus.SENT);
        assertEquals(KafkaMessage.MessageStatus.SENT, message.getStatus());

        message.setStatus(KafkaMessage.MessageStatus.FAILED);
        message.setErrorMessage("Connection refused");
        assertEquals(KafkaMessage.MessageStatus.FAILED, message.getStatus());
        assertEquals("Connection refused", message.getErrorMessage());
    }

    @Test
    @DisplayName("Should generate unique IDs")
    void testUniqueIds() {
        KafkaMessage message1 = new KafkaMessage();
        KafkaMessage message2 = new KafkaMessage();

        assertNotEquals(message1.getId(), message2.getId());
    }

    @Test
    @DisplayName("Should handle optional fields")
    void testOptionalFields() {
        KafkaMessage message = new KafkaMessage("topic", "payload");

        assertNull(message.getKey());
        assertNull(message.getPartition());

        message.setKey("my-key");
        message.setPartition(5);

        assertEquals("my-key", message.getKey());
        assertEquals(5, message.getPartition());
    }

    @Test
    @DisplayName("Should produce readable toString")
    void testToString() {
        KafkaMessage message = new KafkaMessage("orders-topic", "{}");
        String str = message.toString();

        assertTrue(str.contains("orders-topic"));
        assertTrue(str.contains("PENDING"));
    }
}

package com.kafkapublisher.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for MessageTemplate model.
 */
class MessageTemplateTest {

    @Test
    @DisplayName("Should create template with default values")
    void testDefaultConstructor() {
        MessageTemplate template = new MessageTemplate();

        assertNotNull(template.getId());
        assertNotNull(template.getHeaders());
        assertNotNull(template.getCreatedAt());
        assertNotNull(template.getUpdatedAt());
    }

    @Test
    @DisplayName("Should create template from KafkaMessage")
    void testCreateFromMessage() {
        KafkaMessage message = new KafkaMessage("my-topic", "{\"data\": 123}");
        message.setKey("msg-key");
        message.addHeader("header1", "value1");

        MessageTemplate template = new MessageTemplate("My Template", message);

        assertEquals("My Template", template.getName());
        assertEquals("my-topic", template.getTopic());
        assertEquals("{\"data\": 123}", template.getPayload());
        assertEquals("msg-key", template.getKey());
        assertEquals("value1", template.getHeaders().get("header1"));
    }

    @Test
    @DisplayName("Should convert template back to message")
    void testToMessage() {
        MessageTemplate template = new MessageTemplate();
        template.setTopic("orders");
        template.setPayload("{\"orderId\": \"123\"}");
        template.setKey("order-key");

        Map<String, String> headers = new HashMap<>();
        headers.put("correlationId", "abc");
        template.setHeaders(headers);

        KafkaMessage message = template.toMessage();

        assertEquals("orders", message.getTopic());
        assertEquals("{\"orderId\": \"123\"}", message.getPayload());
        assertEquals("order-key", message.getKey());
        assertEquals("abc", message.getHeaders().get("correlationId"));

        // Verify it's a new message (pending status, new timestamp)
        assertEquals(KafkaMessage.MessageStatus.PENDING, message.getStatus());
    }

    @Test
    @DisplayName("Should create independent copies of headers")
    void testHeadersImmutability() {
        KafkaMessage message = new KafkaMessage("topic", "payload");
        message.addHeader("key", "original");

        MessageTemplate template = new MessageTemplate("Test", message);

        // Modify original message headers
        message.addHeader("key", "modified");
        message.addHeader("newKey", "newValue");

        // Template should be unchanged
        assertEquals("original", template.getHeaders().get("key"));
        assertNull(template.getHeaders().get("newKey"));
    }

    @Test
    @DisplayName("Should produce readable toString")
    void testToString() {
        MessageTemplate template = new MessageTemplate();
        template.setName("Order Template");

        assertEquals("Order Template", template.toString());
    }

    @Test
    @DisplayName("Should generate unique IDs")
    void testUniqueIds() {
        MessageTemplate t1 = new MessageTemplate();
        MessageTemplate t2 = new MessageTemplate();

        assertNotEquals(t1.getId(), t2.getId());
    }
}

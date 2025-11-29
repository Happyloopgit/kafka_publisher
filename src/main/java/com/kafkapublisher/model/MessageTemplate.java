package com.kafkapublisher.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Represents a saved message template.
 * Templates allow users to save and reuse common message configurations.
 */
public class MessageTemplate {

    private String id;
    private String name;
    private String description;
    private String topic;
    private String payload;
    private String key;
    private Map<String, String> headers;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public MessageTemplate() {
        this.id = UUID.randomUUID().toString();
        this.headers = new HashMap<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public MessageTemplate(String name, KafkaMessage message) {
        this();
        this.name = name;
        this.topic = message.getTopic();
        this.payload = message.getPayload();
        this.key = message.getKey();
        this.headers = new HashMap<>(message.getHeaders());
    }

    // Convert template to a KafkaMessage
    public KafkaMessage toMessage() {
        KafkaMessage message = new KafkaMessage();
        message.setTopic(this.topic);
        message.setPayload(this.payload);
        message.setKey(this.key);
        message.setHeaders(new HashMap<>(this.headers));
        return message;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return name;
    }
}

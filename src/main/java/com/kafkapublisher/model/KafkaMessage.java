package com.kafkapublisher.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Represents a Kafka message to be published.
 * Contains topic, payload, headers, and metadata.
 */
public class KafkaMessage {

    private String id;
    private String topic;
    private String payload;
    private String key;
    private Integer partition;
    private Map<String, String> headers;
    private String environmentName;
    private LocalDateTime timestamp;
    private MessageStatus status;
    private String errorMessage;

    public enum MessageStatus {
        PENDING,
        SENT,
        FAILED
    }

    public KafkaMessage() {
        this.id = UUID.randomUUID().toString();
        this.headers = new HashMap<>();
        this.status = MessageStatus.PENDING;
        this.timestamp = LocalDateTime.now();
    }

    public KafkaMessage(String topic, String payload) {
        this();
        this.topic = topic;
        this.payload = payload;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public Integer getPartition() {
        return partition;
    }

    public void setPartition(Integer partition) {
        this.partition = partition;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    public void addHeader(String key, String value) {
        this.headers.put(key, value);
    }

    public String getEnvironmentName() {
        return environmentName;
    }

    public void setEnvironmentName(String environmentName) {
        this.environmentName = environmentName;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public MessageStatus getStatus() {
        return status;
    }

    public void setStatus(MessageStatus status) {
        this.status = status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    @Override
    public String toString() {
        return String.format("KafkaMessage{topic='%s', status=%s, timestamp=%s}",
            topic, status, timestamp);
    }
}

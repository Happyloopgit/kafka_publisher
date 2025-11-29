package com.kafkapublisher.model;

import java.time.LocalDateTime;

/**
 * Represents the result of a publish operation.
 * Contains information about success/failure and metadata from Kafka.
 */
public class PublishResult {

    private boolean success;
    private String topic;
    private Integer partition;
    private Long offset;
    private LocalDateTime timestamp;
    private String errorMessage;
    private long latencyMs;

    public PublishResult() {
        this.timestamp = LocalDateTime.now();
    }

    public static PublishResult success(String topic, int partition, long offset, long latencyMs) {
        PublishResult result = new PublishResult();
        result.setSuccess(true);
        result.setTopic(topic);
        result.setPartition(partition);
        result.setOffset(offset);
        result.setLatencyMs(latencyMs);
        return result;
    }

    public static PublishResult failure(String topic, String errorMessage) {
        PublishResult result = new PublishResult();
        result.setSuccess(false);
        result.setTopic(topic);
        result.setErrorMessage(errorMessage);
        return result;
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public Integer getPartition() {
        return partition;
    }

    public void setPartition(Integer partition) {
        this.partition = partition;
    }

    public Long getOffset() {
        return offset;
    }

    public void setOffset(Long offset) {
        this.offset = offset;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public long getLatencyMs() {
        return latencyMs;
    }

    public void setLatencyMs(long latencyMs) {
        this.latencyMs = latencyMs;
    }

    @Override
    public String toString() {
        if (success) {
            return String.format("Published to %s [partition=%d, offset=%d] in %dms",
                topic, partition, offset, latencyMs);
        } else {
            return String.format("Failed to publish to %s: %s", topic, errorMessage);
        }
    }
}

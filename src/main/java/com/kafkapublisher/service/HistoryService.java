package com.kafkapublisher.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.kafkapublisher.model.KafkaMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing message history.
 * Keeps track of recently sent messages for quick reference and resending.
 */
@Service
public class HistoryService {

    private static final Logger logger = LoggerFactory.getLogger(HistoryService.class);
    private static final String CONFIG_DIR = ".kafka-publisher";
    private static final String HISTORY_FILE = "history.json";
    private static final int MAX_HISTORY_SIZE = 100;

    private final ObjectMapper objectMapper;
    private final Path configPath;
    private LinkedList<KafkaMessage> history;

    public HistoryService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        String userHome = System.getProperty("user.home");
        Path configDir = Paths.get(userHome, CONFIG_DIR);
        this.configPath = configDir.resolve(HISTORY_FILE);

        this.history = new LinkedList<>();
    }

    @PostConstruct
    public void init() {
        loadHistory();
    }

    /**
     * Get all history entries (most recent first).
     */
    public List<KafkaMessage> getHistory() {
        return new ArrayList<>(history);
    }

    /**
     * Get history entries for a specific topic.
     */
    public List<KafkaMessage> getHistoryByTopic(String topic) {
        return history.stream()
            .filter(msg -> msg.getTopic().equals(topic))
            .collect(Collectors.toList());
    }

    /**
     * Get recent topics (unique, most recent first).
     */
    public List<String> getRecentTopics() {
        return history.stream()
            .map(KafkaMessage::getTopic)
            .distinct()
            .limit(20)
            .collect(Collectors.toList());
    }

    /**
     * Add a message to history.
     */
    public void addToHistory(KafkaMessage message) {
        // Add to front of list (most recent first)
        history.addFirst(message);

        // Trim history if it exceeds max size
        while (history.size() > MAX_HISTORY_SIZE) {
            history.removeLast();
        }

        saveHistory();
        logger.info("Added message to history: topic={}, status={}",
            message.getTopic(), message.getStatus());
    }

    /**
     * Clear all history.
     */
    public void clearHistory() {
        history.clear();
        saveHistory();
        logger.info("Cleared message history");
    }

    /**
     * Remove a specific entry from history.
     */
    public void removeFromHistory(String messageId) {
        boolean removed = history.removeIf(msg -> msg.getId().equals(messageId));
        if (removed) {
            saveHistory();
            logger.info("Removed message from history: {}", messageId);
        }
    }

    private void loadHistory() {
        try {
            File configFile = configPath.toFile();
            if (configFile.exists()) {
                List<KafkaMessage> loaded = objectMapper.readValue(configFile,
                    new TypeReference<List<KafkaMessage>>() {});
                history = new LinkedList<>(loaded);
                logger.info("Loaded {} history entries from {}", history.size(), configPath);
            } else {
                logger.info("No history file found at {}", configPath);
                history = new LinkedList<>();
            }
        } catch (IOException e) {
            logger.error("Error loading history: {}", e.getMessage());
            history = new LinkedList<>();
        }
    }

    private void saveHistory() {
        try {
            Files.createDirectories(configPath.getParent());
            objectMapper.writeValue(configPath.toFile(), history);
        } catch (IOException e) {
            logger.error("Error saving history: {}", e.getMessage());
        }
    }
}

package com.kafkapublisher.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.kafkapublisher.model.KafkaEnvironment;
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
import java.util.List;
import java.util.Optional;

/**
 * Service for managing Kafka environment configurations.
 * Environments are persisted to a JSON file in the user's home directory.
 */
@Service
public class EnvironmentService {

    private static final Logger logger = LoggerFactory.getLogger(EnvironmentService.class);
    private static final String CONFIG_DIR = ".kafka-publisher";
    private static final String ENVIRONMENTS_FILE = "environments.json";

    private final ObjectMapper objectMapper;
    private final Path configPath;
    private List<KafkaEnvironment> environments;

    public EnvironmentService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

        // Store config in user home directory
        String userHome = System.getProperty("user.home");
        Path configDir = Paths.get(userHome, CONFIG_DIR);
        this.configPath = configDir.resolve(ENVIRONMENTS_FILE);

        this.environments = new ArrayList<>();
    }

    @PostConstruct
    public void init() {
        loadEnvironments();

        // Add default local environment if no environments exist
        if (environments.isEmpty()) {
            addDefaultEnvironment();
        }
    }

    /**
     * Get all configured environments.
     */
    public List<KafkaEnvironment> getAllEnvironments() {
        return new ArrayList<>(environments);
    }

    /**
     * Get environment by name.
     */
    public Optional<KafkaEnvironment> getEnvironment(String name) {
        return environments.stream()
            .filter(env -> env.getName().equals(name))
            .findFirst();
    }

    /**
     * Add a new environment.
     */
    public void addEnvironment(KafkaEnvironment environment) {
        // Check for duplicate names
        if (getEnvironment(environment.getName()).isPresent()) {
            throw new IllegalArgumentException("Environment with name '" + environment.getName() + "' already exists");
        }

        environments.add(environment);
        saveEnvironments();
        logger.info("Added new environment: {}", environment.getName());
    }

    /**
     * Update an existing environment.
     */
    public void updateEnvironment(String originalName, KafkaEnvironment updated) {
        for (int i = 0; i < environments.size(); i++) {
            if (environments.get(i).getName().equals(originalName)) {
                environments.set(i, updated);
                saveEnvironments();
                logger.info("Updated environment: {} -> {}", originalName, updated.getName());
                return;
            }
        }
        throw new IllegalArgumentException("Environment not found: " + originalName);
    }

    /**
     * Delete an environment by name.
     */
    public void deleteEnvironment(String name) {
        boolean removed = environments.removeIf(env -> env.getName().equals(name));
        if (removed) {
            saveEnvironments();
            logger.info("Deleted environment: {}", name);
        } else {
            throw new IllegalArgumentException("Environment not found: " + name);
        }
    }

    /**
     * Load environments from configuration file.
     */
    private void loadEnvironments() {
        try {
            File configFile = configPath.toFile();
            if (configFile.exists()) {
                environments = objectMapper.readValue(configFile, new TypeReference<List<KafkaEnvironment>>() {});
                logger.info("Loaded {} environments from {}", environments.size(), configPath);
            } else {
                logger.info("No environments file found at {}, will create on first save", configPath);
                environments = new ArrayList<>();
            }
        } catch (IOException e) {
            logger.error("Error loading environments: {}", e.getMessage());
            environments = new ArrayList<>();
        }
    }

    /**
     * Save environments to configuration file.
     */
    private void saveEnvironments() {
        try {
            // Ensure config directory exists
            Files.createDirectories(configPath.getParent());

            // Write environments to file
            objectMapper.writeValue(configPath.toFile(), environments);
            logger.info("Saved {} environments to {}", environments.size(), configPath);
        } catch (IOException e) {
            logger.error("Error saving environments: {}", e.getMessage());
            throw new RuntimeException("Failed to save environments", e);
        }
    }

    /**
     * Add default local development environment.
     */
    private void addDefaultEnvironment() {
        KafkaEnvironment local = new KafkaEnvironment();
        local.setName("Local (Docker)");
        local.setBootstrapServers("localhost:9092");
        local.setSslEnabled(false);
        local.setSecurityProtocol("PLAINTEXT");

        environments.add(local);
        saveEnvironments();
        logger.info("Created default local environment");
    }
}

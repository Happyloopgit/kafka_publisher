package com.kafkapublisher.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.kafkapublisher.model.MessageTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing message templates.
 * Templates are persisted to a JSON file in the user's home directory.
 */
@Service
public class TemplateService {

    private static final Logger logger = LoggerFactory.getLogger(TemplateService.class);
    private static final String CONFIG_DIR = ".kafka-publisher";
    private static final String TEMPLATES_FILE = "templates.json";

    private final ObjectMapper objectMapper;
    private final Path configPath;
    private List<MessageTemplate> templates;

    public TemplateService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        String userHome = System.getProperty("user.home");
        Path configDir = Paths.get(userHome, CONFIG_DIR);
        this.configPath = configDir.resolve(TEMPLATES_FILE);

        this.templates = new ArrayList<>();
    }

    @PostConstruct
    public void init() {
        loadTemplates();
    }

    /**
     * Get all saved templates.
     */
    public List<MessageTemplate> getAllTemplates() {
        return new ArrayList<>(templates);
    }

    /**
     * Get template by ID.
     */
    public Optional<MessageTemplate> getTemplate(String id) {
        return templates.stream()
            .filter(t -> t.getId().equals(id))
            .findFirst();
    }

    /**
     * Get template by name.
     */
    public Optional<MessageTemplate> getTemplateByName(String name) {
        return templates.stream()
            .filter(t -> t.getName().equals(name))
            .findFirst();
    }

    /**
     * Save a new template.
     */
    public MessageTemplate saveTemplate(MessageTemplate template) {
        // Check for duplicate names
        if (getTemplateByName(template.getName()).isPresent()) {
            throw new IllegalArgumentException("Template with name '" + template.getName() + "' already exists");
        }

        templates.add(template);
        saveTemplates();
        logger.info("Saved template: {}", template.getName());
        return template;
    }

    /**
     * Update an existing template.
     */
    public void updateTemplate(MessageTemplate template) {
        for (int i = 0; i < templates.size(); i++) {
            if (templates.get(i).getId().equals(template.getId())) {
                template.setUpdatedAt(LocalDateTime.now());
                templates.set(i, template);
                saveTemplates();
                logger.info("Updated template: {}", template.getName());
                return;
            }
        }
        throw new IllegalArgumentException("Template not found: " + template.getId());
    }

    /**
     * Delete a template by ID.
     */
    public void deleteTemplate(String id) {
        boolean removed = templates.removeIf(t -> t.getId().equals(id));
        if (removed) {
            saveTemplates();
            logger.info("Deleted template: {}", id);
        } else {
            throw new IllegalArgumentException("Template not found: " + id);
        }
    }

    private void loadTemplates() {
        try {
            File configFile = configPath.toFile();
            if (configFile.exists()) {
                templates = objectMapper.readValue(configFile, new TypeReference<List<MessageTemplate>>() {});
                logger.info("Loaded {} templates from {}", templates.size(), configPath);
            } else {
                logger.info("No templates file found at {}", configPath);
                templates = new ArrayList<>();
            }
        } catch (IOException e) {
            logger.error("Error loading templates: {}", e.getMessage());
            templates = new ArrayList<>();
        }
    }

    private void saveTemplates() {
        try {
            Files.createDirectories(configPath.getParent());
            objectMapper.writeValue(configPath.toFile(), templates);
            logger.info("Saved {} templates to {}", templates.size(), configPath);
        } catch (IOException e) {
            logger.error("Error saving templates: {}", e.getMessage());
            throw new RuntimeException("Failed to save templates", e);
        }
    }
}

package com.kafkapublisher.controller;

import com.kafkapublisher.model.*;
import com.kafkapublisher.service.*;
import com.kafkapublisher.util.JsonValidator;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.File;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.concurrent.CompletableFuture;

/**
 * Main controller for the Kafka Publisher UI.
 * Handles all user interactions and coordinates with services.
 */
@Component
public class MainController implements Initializable {

    private static final Logger logger = LoggerFactory.getLogger(MainController.class);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Services
    private final KafkaPublisherService publisherService;
    private final EnvironmentService environmentService;
    private final TemplateService templateService;
    private final HistoryService historyService;

    // FXML Components - Message Builder
    @FXML private ComboBox<KafkaEnvironment> environmentComboBox;
    @FXML private TextField topicTextField;
    @FXML private TextField keyTextField;
    @FXML private TextArea payloadTextArea;
    @FXML private TableView<Map.Entry<String, String>> headersTableView;
    @FXML private TableColumn<Map.Entry<String, String>, String> headerKeyColumn;
    @FXML private TableColumn<Map.Entry<String, String>, String> headerValueColumn;
    @FXML private Button addHeaderButton;
    @FXML private Button removeHeaderButton;

    // FXML Components - Actions
    @FXML private Button publishButton;
    @FXML private Button validateJsonButton;
    @FXML private Button formatJsonButton;
    @FXML private Button clearButton;
    @FXML private Button saveTemplateButton;
    @FXML private ComboBox<MessageTemplate> templateComboBox;

    // FXML Components - Status
    @FXML private Label statusLabel;
    @FXML private ProgressIndicator progressIndicator;

    // FXML Components - History
    @FXML private TableView<KafkaMessage> historyTableView;
    @FXML private TableColumn<KafkaMessage, String> historyTimeColumn;
    @FXML private TableColumn<KafkaMessage, String> historyTopicColumn;
    @FXML private TableColumn<KafkaMessage, String> historyStatusColumn;
    @FXML private TableColumn<KafkaMessage, String> historyEnvColumn;

    // Data
    private final ObservableList<Map.Entry<String, String>> headersList = FXCollections.observableArrayList();

    public MainController(KafkaPublisherService publisherService,
                         EnvironmentService environmentService,
                         TemplateService templateService,
                         HistoryService historyService) {
        this.publisherService = publisherService;
        this.environmentService = environmentService;
        this.templateService = templateService;
        this.historyService = historyService;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupEnvironmentComboBox();
        setupHeadersTable();
        setupTemplateComboBox();
        setupHistoryTable();
        setupValidation();
        setStatus("Ready", false);
    }

    private void setupEnvironmentComboBox() {
        environmentComboBox.setItems(FXCollections.observableArrayList(
            environmentService.getAllEnvironments()
        ));

        if (!environmentComboBox.getItems().isEmpty()) {
            environmentComboBox.getSelectionModel().selectFirst();
        }
    }

    private void setupHeadersTable() {
        headerKeyColumn.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getKey()));
        headerValueColumn.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getValue()));

        // Make cells editable
        headerKeyColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        headerValueColumn.setCellFactory(TextFieldTableCell.forTableColumn());

        // Handle edits
        headerKeyColumn.setOnEditCommit(event -> {
            int index = event.getTablePosition().getRow();
            String newKey = event.getNewValue();
            String oldValue = headersList.get(index).getValue();
            headersList.set(index, Map.entry(newKey, oldValue));
        });

        headerValueColumn.setOnEditCommit(event -> {
            int index = event.getTablePosition().getRow();
            String key = headersList.get(index).getKey();
            headersList.set(index, Map.entry(key, event.getNewValue()));
        });

        headersTableView.setItems(headersList);
        headersTableView.setEditable(true);
    }

    private void setupTemplateComboBox() {
        refreshTemplates();

        templateComboBox.setOnAction(event -> {
            MessageTemplate selected = templateComboBox.getValue();
            if (selected != null) {
                loadTemplate(selected);
            }
        });
    }

    private void setupHistoryTable() {
        historyTimeColumn.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getTimestamp().format(DATE_FORMAT)));
        historyTopicColumn.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getTopic()));
        historyStatusColumn.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getStatus().toString()));
        historyEnvColumn.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getEnvironmentName()));

        // Style status column based on status
        historyStatusColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if ("SENT".equals(item)) {
                        setStyle("-fx-text-fill: green;");
                    } else if ("FAILED".equals(item)) {
                        setStyle("-fx-text-fill: red;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });

        // Double-click to load from history
        historyTableView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                KafkaMessage selected = historyTableView.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    loadFromHistory(selected);
                }
            }
        });

        refreshHistory();
    }

    private void setupValidation() {
        // Real-time JSON validation indicator
        payloadTextArea.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.trim().isEmpty() && JsonValidator.looksLikeJson(newVal)) {
                if (JsonValidator.isValidJson(newVal)) {
                    payloadTextArea.setStyle("-fx-border-color: green;");
                } else {
                    payloadTextArea.setStyle("-fx-border-color: red;");
                }
            } else {
                payloadTextArea.setStyle("");
            }
        });
    }

    // ==================== Action Handlers ====================

    @FXML
    private void handlePublish() {
        // Validate inputs
        if (!validateInputs()) {
            return;
        }

        KafkaEnvironment environment = environmentComboBox.getValue();
        KafkaMessage message = buildMessage();
        message.setEnvironmentName(environment.getName());

        setStatus("Publishing...", true);
        publishButton.setDisable(true);

        // Publish asynchronously
        CompletableFuture.supplyAsync(() -> publisherService.publish(message, environment))
            .thenAccept(result -> Platform.runLater(() -> {
                handlePublishResult(result, message);
                publishButton.setDisable(false);
            }))
            .exceptionally(ex -> {
                Platform.runLater(() -> {
                    setStatus("Error: " + ex.getMessage(), false);
                    publishButton.setDisable(false);
                });
                return null;
            });
    }

    private void handlePublishResult(PublishResult result, KafkaMessage message) {
        historyService.addToHistory(message);
        refreshHistory();

        if (result.isSuccess()) {
            setStatus(String.format("Success! Partition: %d, Offset: %d, Latency: %dms",
                result.getPartition(), result.getOffset(), result.getLatencyMs()), false);

            showAlert(Alert.AlertType.INFORMATION, "Message Published",
                "Message published successfully!\n\n" + result.toString());
        } else {
            setStatus("Failed: " + result.getErrorMessage(), false);

            showAlert(Alert.AlertType.ERROR, "Publish Failed",
                "Failed to publish message:\n\n" + result.getErrorMessage());
        }
    }

    @FXML
    private void handleValidateJson() {
        String payload = payloadTextArea.getText();

        if (payload == null || payload.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Payload is empty");
            return;
        }

        if (!JsonValidator.looksLikeJson(payload)) {
            showAlert(Alert.AlertType.INFORMATION, "Validation",
                "Payload does not appear to be JSON (plain text is valid)");
            return;
        }

        String error = JsonValidator.getValidationError(payload);
        if (error == null) {
            showAlert(Alert.AlertType.INFORMATION, "Validation", "JSON is valid!");
        } else {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Invalid JSON:\n\n" + error);
        }
    }

    @FXML
    private void handleFormatJson() {
        String payload = payloadTextArea.getText();

        if (payload == null || payload.trim().isEmpty()) {
            return;
        }

        try {
            String formatted = JsonValidator.formatJson(payload);
            payloadTextArea.setText(formatted);
            setStatus("JSON formatted", false);
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Format Error",
                "Cannot format invalid JSON:\n\n" + e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        topicTextField.clear();
        keyTextField.clear();
        payloadTextArea.clear();
        headersList.clear();
        templateComboBox.getSelectionModel().clearSelection();
        setStatus("Cleared", false);
    }

    @FXML
    private void handleAddHeader() {
        headersList.add(Map.entry("", ""));
    }

    @FXML
    private void handleRemoveHeader() {
        int selectedIndex = headersTableView.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            headersList.remove(selectedIndex);
        }
    }

    @FXML
    private void handleSaveTemplate() {
        if (!validateInputs()) {
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Save Template");
        dialog.setHeaderText("Save current message as template");
        dialog.setContentText("Template name:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            try {
                MessageTemplate template = new MessageTemplate(name, buildMessage());
                templateService.saveTemplate(template);
                refreshTemplates();
                setStatus("Template saved: " + name, false);
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Save Error", e.getMessage());
            }
        });
    }

    @FXML
    private void handleManageEnvironments() {
        showEnvironmentDialog();
    }

    @FXML
    private void handleTestConnection() {
        KafkaEnvironment environment = environmentComboBox.getValue();
        if (environment == null) {
            showAlert(Alert.AlertType.WARNING, "No Environment", "Please select an environment");
            return;
        }

        setStatus("Testing connection...", true);

        CompletableFuture.supplyAsync(() -> publisherService.testConnection(environment))
            .thenAccept(success -> Platform.runLater(() -> {
                if (success) {
                    setStatus("Connection successful!", false);
                    showAlert(Alert.AlertType.INFORMATION, "Connection Test",
                        "Successfully connected to " + environment.getName());
                } else {
                    setStatus("Connection failed", false);
                    showAlert(Alert.AlertType.ERROR, "Connection Test",
                        "Failed to connect to " + environment.getName());
                }
            }));
    }

    @FXML
    private void handleClearHistory() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Are you sure you want to clear all history?",
            ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Clear History");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                historyService.clearHistory();
                refreshHistory();
                setStatus("History cleared", false);
            }
        });
    }

    @FXML
    private void handleExit() {
        Platform.exit();
    }

    @FXML
    private void handleAbout() {
        Alert about = new Alert(Alert.AlertType.INFORMATION);
        about.setTitle("About Kafka Publisher");
        about.setHeaderText("Kafka Message Publisher v1.0.0");
        about.setContentText(
            "A desktop application for publishing messages to Apache Kafka.\n\n" +
            "Features:\n" +
            "• Publish messages to any Kafka topic\n" +
            "• Support for multiple environments\n" +
            "• Message templates and history\n" +
            "• JSON validation and formatting\n\n" +
            "Built with Java 17, JavaFX, and Spring Boot."
        );
        about.showAndWait();
    }

    // ==================== Helper Methods ====================

    private boolean validateInputs() {
        if (environmentComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please select an environment");
            return false;
        }

        String topic = topicTextField.getText();
        if (topic == null || topic.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Topic name is required");
            topicTextField.requestFocus();
            return false;
        }

        String payload = payloadTextArea.getText();
        if (payload == null || payload.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Payload is required");
            payloadTextArea.requestFocus();
            return false;
        }

        return true;
    }

    private KafkaMessage buildMessage() {
        KafkaMessage message = new KafkaMessage();
        message.setTopic(topicTextField.getText().trim());
        message.setPayload(payloadTextArea.getText());

        String key = keyTextField.getText();
        if (key != null && !key.trim().isEmpty()) {
            message.setKey(key.trim());
        }

        // Convert headers list to map
        Map<String, String> headers = new HashMap<>();
        for (Map.Entry<String, String> entry : headersList) {
            if (entry.getKey() != null && !entry.getKey().trim().isEmpty()) {
                headers.put(entry.getKey().trim(), entry.getValue());
            }
        }
        message.setHeaders(headers);

        return message;
    }

    private void loadTemplate(MessageTemplate template) {
        topicTextField.setText(template.getTopic());
        keyTextField.setText(template.getKey());
        payloadTextArea.setText(template.getPayload());

        headersList.clear();
        if (template.getHeaders() != null) {
            template.getHeaders().forEach((k, v) -> headersList.add(Map.entry(k, v)));
        }

        setStatus("Loaded template: " + template.getName(), false);
    }

    private void loadFromHistory(KafkaMessage message) {
        topicTextField.setText(message.getTopic());
        keyTextField.setText(message.getKey());
        payloadTextArea.setText(message.getPayload());

        headersList.clear();
        if (message.getHeaders() != null) {
            message.getHeaders().forEach((k, v) -> headersList.add(Map.entry(k, v)));
        }

        setStatus("Loaded from history", false);
    }

    private void refreshTemplates() {
        templateComboBox.setItems(FXCollections.observableArrayList(
            templateService.getAllTemplates()
        ));
    }

    private void refreshHistory() {
        historyTableView.setItems(FXCollections.observableArrayList(
            historyService.getHistory()
        ));
    }

    private void setStatus(String message, boolean showProgress) {
        statusLabel.setText(message);
        progressIndicator.setVisible(showProgress);
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showEnvironmentDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Manage Environments");
        dialog.setHeaderText("Configure Kafka Environments");

        // Create environment list
        ListView<KafkaEnvironment> envList = new ListView<>();
        envList.setItems(FXCollections.observableArrayList(environmentService.getAllEnvironments()));
        envList.setPrefWidth(200);

        // Buttons
        Button addBtn = new Button("Add");
        Button editBtn = new Button("Edit");
        Button deleteBtn = new Button("Delete");

        VBox buttonBox = new VBox(10, addBtn, editBtn, deleteBtn);

        HBox content = new HBox(10, envList, buttonBox);
        content.setPadding(new Insets(10));

        addBtn.setOnAction(e -> {
            showEnvironmentEditDialog(null).ifPresent(env -> {
                environmentService.addEnvironment(env);
                envList.setItems(FXCollections.observableArrayList(environmentService.getAllEnvironments()));
                setupEnvironmentComboBox();
            });
        });

        editBtn.setOnAction(e -> {
            KafkaEnvironment selected = envList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showEnvironmentEditDialog(selected).ifPresent(env -> {
                    environmentService.updateEnvironment(selected.getName(), env);
                    publisherService.closeProducer(selected.getName());
                    envList.setItems(FXCollections.observableArrayList(environmentService.getAllEnvironments()));
                    setupEnvironmentComboBox();
                });
            }
        });

        deleteBtn.setOnAction(e -> {
            KafkaEnvironment selected = envList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Delete environment '" + selected.getName() + "'?");
                confirm.showAndWait().ifPresent(response -> {
                    if (response == ButtonType.OK) {
                        environmentService.deleteEnvironment(selected.getName());
                        publisherService.closeProducer(selected.getName());
                        envList.setItems(FXCollections.observableArrayList(environmentService.getAllEnvironments()));
                        setupEnvironmentComboBox();
                    }
                });
            }
        });

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private Optional<KafkaEnvironment> showEnvironmentEditDialog(KafkaEnvironment existing) {
        Dialog<KafkaEnvironment> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add Environment" : "Edit Environment");

        // Form fields
        TextField nameField = new TextField(existing != null ? existing.getName() : "");
        TextField serversField = new TextField(existing != null ? existing.getBootstrapServers() : "");
        CheckBox sslCheck = new CheckBox("Enable SSL");
        sslCheck.setSelected(existing != null && existing.isSslEnabled());
        TextField truststoreField = new TextField(existing != null ? existing.getTruststorePath() : "");
        PasswordField truststorePassField = new PasswordField();
        truststorePassField.setText(existing != null ? existing.getTruststorePassword() : "");
        ComboBox<String> protocolCombo = new ComboBox<>(FXCollections.observableArrayList(
            "PLAINTEXT", "SSL", "SASL_PLAINTEXT", "SASL_SSL"
        ));
        protocolCombo.setValue(existing != null ? existing.getSecurityProtocol() : "PLAINTEXT");

        // Browse button for truststore
        Button browseBtn = new Button("Browse...");
        browseBtn.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Select Truststore File");
            File file = fc.showOpenDialog(dialog.getOwner());
            if (file != null) {
                truststoreField.setText(file.getAbsolutePath());
            }
        });

        HBox truststoreBox = new HBox(5, truststoreField, browseBtn);
        HBox.setHgrow(truststoreField, Priority.ALWAYS);

        // Layout
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Bootstrap Servers:"), 0, 1);
        grid.add(serversField, 1, 1);
        grid.add(new Label("Security Protocol:"), 0, 2);
        grid.add(protocolCombo, 1, 2);
        grid.add(sslCheck, 1, 3);
        grid.add(new Label("Truststore Path:"), 0, 4);
        grid.add(truststoreBox, 1, 4);
        grid.add(new Label("Truststore Password:"), 0, 5);
        grid.add(truststorePassField, 1, 5);

        // Enable/disable SSL fields based on checkbox
        truststoreField.setDisable(!sslCheck.isSelected());
        truststorePassField.setDisable(!sslCheck.isSelected());
        browseBtn.setDisable(!sslCheck.isSelected());

        sslCheck.setOnAction(e -> {
            truststoreField.setDisable(!sslCheck.isSelected());
            truststorePassField.setDisable(!sslCheck.isSelected());
            browseBtn.setDisable(!sslCheck.isSelected());
        });

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                KafkaEnvironment env = new KafkaEnvironment();
                env.setName(nameField.getText().trim());
                env.setBootstrapServers(serversField.getText().trim());
                env.setSslEnabled(sslCheck.isSelected());
                env.setSecurityProtocol(protocolCombo.getValue());
                env.setTruststorePath(truststoreField.getText().trim());
                env.setTruststorePassword(truststorePassField.getText());
                return env;
            }
            return null;
        });

        return dialog.showAndWait();
    }
}

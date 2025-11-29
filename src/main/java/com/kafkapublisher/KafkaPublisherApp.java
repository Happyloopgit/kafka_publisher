package com.kafkapublisher;

import com.kafkapublisher.controller.MainController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Main entry point for the Kafka Publisher Desktop Application.
 * This application combines Spring Boot for backend services with JavaFX for the UI.
 */
@SpringBootApplication
public class KafkaPublisherApp extends Application {

    private ConfigurableApplicationContext springContext;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void init() throws Exception {
        // Initialize Spring Boot context
        springContext = SpringApplication.run(KafkaPublisherApp.class);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Load the main FXML view
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MainView.fxml"));

        // Set the controller factory to use Spring beans
        loader.setControllerFactory(springContext::getBean);

        Parent root = loader.load();

        // Configure the scene
        Scene scene = new Scene(root, 900, 700);
        scene.getStylesheets().add(getClass().getResource("/styles/application.css").toExternalForm());

        // Configure the stage
        primaryStage.setTitle("Kafka Message Publisher");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);

        // Handle window close
        primaryStage.setOnCloseRequest(event -> {
            Platform.exit();
        });

        primaryStage.show();
    }

    @Override
    public void stop() throws Exception {
        // Close Spring context when application closes
        if (springContext != null) {
            springContext.close();
        }
        Platform.exit();
    }
}

package com.swimmanager;

import com.swimmanager.dao.DatabaseManager;
import com.swimmanager.util.NavigationManager;
import com.swimmanager.view.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class SwimManagementApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Initialize database
        DatabaseManager.getInstance();

        // Set up navigation
        NavigationManager.getInstance().setPrimaryStage(primaryStage);

        // Create login view
        LoginView loginView = new LoginView();
        Scene scene = new Scene(loginView.getView(), 1360, 720);

        // Load styles
        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

        // Configure stage
        primaryStage.setTitle("SwimManager - Professional Swim Club Management");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(720);
        primaryStage.setResizable(true);
        primaryStage.show();
    }

    @Override
    public void stop() {
        // Close database connection on exit
        DatabaseManager.getInstance().close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

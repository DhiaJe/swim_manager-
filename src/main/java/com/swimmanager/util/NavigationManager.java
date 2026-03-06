package com.swimmanager.util;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;


public class NavigationManager {
    private static NavigationManager instance;
    private Stage primaryStage;
    private StackPane mainContainer;
    private Stack<Parent> viewStack;
    private Map<String, Parent> viewCache;
    private String currentView;

    private NavigationManager() {
        this.viewStack = new Stack<>();
        this.viewCache = new HashMap<>();
    }

    public static synchronized NavigationManager getInstance() {
        if (instance == null) {
            instance = new NavigationManager();
        }
        return instance;
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public void setMainContainer(StackPane container) {
        this.mainContainer = container;
    }

    public void navigateTo(Parent view, String viewName) {
        if (mainContainer != null) {
            mainContainer.getChildren().clear();
            mainContainer.getChildren().add(view);
            viewStack.push(view);
            viewCache.put(viewName, view);
            currentView = viewName;
        }
    }

    public void navigateTo(Parent view) {
        navigateTo(view, view.getClass().getSimpleName());
    }

    public void switchScene(Parent root) {
        if (primaryStage != null) {
            Scene scene = new Scene(root, 1360, 720);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

            // Fade-in animation for scene switch
            root.setOpacity(0);
            primaryStage.setScene(scene);

            javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(javafx.util.Duration.millis(300),
                    root);
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.play();
        }
    }

    public void goBack() {
        if (viewStack.size() > 1) {
            viewStack.pop();
            Parent previousView = viewStack.peek();
            if (mainContainer != null) {
                mainContainer.getChildren().clear();
                mainContainer.getChildren().add(previousView);
            }
        }
    }

    public Parent getCachedView(String viewName) {
        return viewCache.get(viewName);
    }

    public void clearCache() {
        viewCache.clear();
        viewStack.clear();
    }

    public String getCurrentView() {
        return currentView;
    }

    public void setTitle(String title) {
        if (primaryStage != null) {
            primaryStage.setTitle(title);
        }
    }
}

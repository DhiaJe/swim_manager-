package com.swimmanager.view;

import com.swimmanager.dao.SwimmerDAO;
import com.swimmanager.dao.TrainerDAO;
import com.swimmanager.model.Role;
import com.swimmanager.model.User;
import com.swimmanager.service.AuthService;
import com.swimmanager.util.AnimationUtils;
import com.swimmanager.util.NavigationManager;
import com.swimmanager.util.SessionManager;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.Optional;


public class LoginView {
    private final AuthService authService;
    private final SwimmerDAO swimmerDAO;
    private final TrainerDAO trainerDAO;
    private Label errorLabel;
    private MFXTextField emailField;
    private MFXPasswordField passwordField;

    public LoginView() {
        this.authService = new AuthService();
        this.swimmerDAO = new SwimmerDAO();
        this.trainerDAO = new TrainerDAO();
    }

    public Parent getView() {
        HBox mainContainer = new HBox();
        mainContainer.setStyle("-fx-background-color: #09090b;");

        VBox leftPanel = createBrandingPanel();
        HBox.setHgrow(leftPanel, Priority.ALWAYS);

        VBox rightPanel = createLoginForm();
        HBox.setHgrow(rightPanel, Priority.ALWAYS);

        mainContainer.getChildren().addAll(leftPanel, rightPanel);
        return mainContainer;
    }

    private VBox createBrandingPanel() {
        VBox panel = new VBox(40);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(60));
        panel.setStyle("-fx-background-color: linear-gradient(to bottom right, #09090b, #18181b, #1e3a5f);");
        panel.setMinWidth(680); // Symmetric 1360/2

        // Logo with glow
        StackPane logoContainer = new StackPane();
        Circle logoBg = new Circle(60);
        logoBg.setFill(Color.web("#3b82f615"));
        logoBg.setStroke(Color.web("#3b82f630"));
        logoBg.setStrokeWidth(2);

        FontIcon swimIcon = new FontIcon(FontAwesomeSolid.WATER);
        swimIcon.setIconSize(55);
        swimIcon.setIconColor(Color.web("#60a5fa"));
        logoContainer.getChildren().addAll(logoBg, swimIcon);

        VBox titleBox = new VBox(10);
        titleBox.setAlignment(Pos.CENTER);
        Label appName = new Label("SwimManager");
        appName.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 52));
        appName.setTextFill(Color.WHITE);
        appName.setStyle("-fx-effect: dropshadow(gaussian, #3b82f640, 20, 0, 0, 0);");

        Label tagline = new Label("The ultimate platform for professional swim excellence");
        tagline.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 20));
        tagline.setTextFill(Color.web("#a1a1aa"));
        titleBox.getChildren().addAll(appName, tagline);

        // Features Grid
        GridPane features = new GridPane();
        features.setHgap(40);
        features.setVgap(30);
        features.setAlignment(Pos.CENTER);
        features.setPadding(new Insets(20, 0, 20, 0));

        features.add(createFeatureItem(FontAwesomeSolid.USERS, "Team Mgmt"), 0, 0);
        features.add(createFeatureItem(FontAwesomeSolid.CHART_BAR, "Performance"), 1, 0);
        features.add(createFeatureItem(FontAwesomeSolid.CALENDAR_ALT, "Schedules"), 0, 1);
        features.add(createFeatureItem(FontAwesomeSolid.TROPHY, "Events"), 1, 1);

        // Motivational Quote
        Label quote = new Label("\"Where champions are forged in every stroke.\"");
        quote.setFont(Font.font("Segoe UI", FontWeight.LIGHT, 16));
        quote.setTextFill(Color.web("#71717a"));
        quote.setStyle("-fx-font-style: italic;");

        panel.getChildren().addAll(logoContainer, titleBox, features, quote);
        return panel;
    }

    private VBox createFeatureItem(FontAwesomeSolid icon, String text) {
        VBox item = new VBox(12);
        item.setAlignment(Pos.CENTER);
        item.setMinWidth(140);

        StackPane iconBg = new StackPane();
        iconBg.setMinSize(50, 50);
        iconBg.setMaxSize(50, 50);
        iconBg.setStyle(
                "-fx-background-color: #27272a; -fx-background-radius: 12; -fx-border-color: #3f3f46; -fx-border-radius: 12;");
        FontIcon fontIcon = new FontIcon(icon);
        fontIcon.setIconSize(22);
        fontIcon.setIconColor(Color.web("#3b82f6"));
        iconBg.getChildren().add(fontIcon);

        Label label = new Label(text);
        label.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        label.setTextFill(Color.web("#e4e4e7"));

        item.getChildren().addAll(iconBg, label);
        return item;
    }

    private VBox createLoginForm() {
        VBox outerContainer = new VBox();
        outerContainer.setAlignment(Pos.CENTER);
        outerContainer.setStyle("-fx-background-color: #09090b;");
        outerContainer.setMinWidth(680); // Symmetric 1360/2

        VBox formCard = new VBox(35);
        formCard.setAlignment(Pos.CENTER);
        formCard.setMaxWidth(420);
        formCard.setPadding(new Insets(40));

        // Header
        VBox header = new VBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        Label welcomeLabel = new Label("Welcome back");
        welcomeLabel.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 38));
        welcomeLabel.setTextFill(Color.WHITE);

        Label subtitleLabel = new Label("Enter your credentials to access your dashboard");
        subtitleLabel.setFont(Font.font("Segoe UI", 16));
        subtitleLabel.setTextFill(Color.web("#71717a"));

        header.getChildren().addAll(welcomeLabel, subtitleLabel);

        // Error message
        errorLabel = new Label();
        errorLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 14));
        errorLabel.setTextFill(Color.web("#fca5a5"));
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        errorLabel.setWrapText(true);
        errorLabel.setStyle("-fx-background-color: #450a0a; -fx-padding: 15; " +
                "-fx-background-radius: 10; -fx-border-color: #991b1b; -fx-border-radius: 10;");
        errorLabel.setMaxWidth(Double.MAX_VALUE);

        // Fields
        VBox fields = new VBox(25);

        emailField = createField("Email Address", "your@email.com", FontAwesomeSolid.ENVELOPE);
        passwordField = createPasswordField("Password", "Your secret password");

        fields.getChildren().addAll(emailField.getParent(), passwordField.getParent());

        // Login button
        MFXButton loginButton = new MFXButton("Continue to Dashboard");
        loginButton.setPrefHeight(54);
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        loginButton.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; " +
                "-fx-background-radius: 10; -fx-cursor: hand;");
        loginButton.setOnAction(e -> handleLogin());

        // Quick Access / Demo
        VBox demoSection = createDemoSection();

        // Footer Signup link
        HBox footer = new HBox(8);
        footer.setAlignment(Pos.CENTER);
        Label noAccount = new Label("New to SwimManager?");
        noAccount.setTextFill(Color.web("#71717a"));
        MFXButton signupBtn = new MFXButton("Create an account");
        signupBtn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #3b82f6; -fx-padding: 0; -fx-font-weight: bold;");
        signupBtn.setOnAction(e -> navigateToSignup());
        footer.getChildren().addAll(noAccount, signupBtn);

        formCard.getChildren().addAll(header, errorLabel, fields, loginButton, demoSection, footer);
        outerContainer.getChildren().add(formCard);

        return outerContainer;
    }

    private MFXTextField createField(String labelText, String prompt, FontAwesomeSolid icon) {
        VBox group = new VBox(8);
        Label label = new Label(labelText);
        label.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        label.setTextFill(Color.web("#a1a1aa"));

        MFXTextField field = new MFXTextField();
        field.setPromptText(prompt);
        field.setPrefHeight(50);
        field.setMaxWidth(Double.MAX_VALUE);
        field.setStyle("-fx-background-color: #18181b; -fx-text-fill: white; " +
                "-fx-border-color: #27272a; -fx-border-radius: 8; -fx-background-radius: 8;");

        FontIcon fieldIcon = new FontIcon(icon);
        fieldIcon.setIconSize(16);
        fieldIcon.setIconColor(Color.web("#71717a"));
        field.setLeadingIcon(fieldIcon);

        group.getChildren().addAll(label, field);
        return field;
    }

    private MFXPasswordField createPasswordField(String labelText, String prompt) {
        VBox group = new VBox(8);
        Label label = new Label(labelText);
        label.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        label.setTextFill(Color.web("#a1a1aa"));

        MFXPasswordField field = new MFXPasswordField();
        field.setPromptText(prompt);
        field.setPrefHeight(50);
        field.setMaxWidth(Double.MAX_VALUE);
        field.setStyle("-fx-background-color: #18181b; -fx-text-fill: white; " +
                "-fx-border-color: #27272a; -fx-border-radius: 8; -fx-background-radius: 8;");

        FontIcon lockIcon = new FontIcon(FontAwesomeSolid.LOCK);
        lockIcon.setIconSize(16);
        lockIcon.setIconColor(Color.web("#71717a"));
        field.setLeadingIcon(lockIcon);

        group.getChildren().addAll(label, field);
        return field;
    }

    private VBox createDemoSection() {
        VBox section = new VBox(15);
        section.setAlignment(Pos.CENTER);

        HBox divider = new HBox(12);
        divider.setAlignment(Pos.CENTER);
        Separator s1 = new Separator();
        s1.setStyle("-fx-background-color: #27272a;");
        Label or = new Label("Demo Accounts");
        or.setFont(Font.font("Segoe UI", 12));
        or.setTextFill(Color.web("#52525b"));
        Separator s2 = new Separator();
        s2.setStyle("-fx-background-color: #27272a;");
        HBox.setHgrow(s1, Priority.ALWAYS);
        HBox.setHgrow(s2, Priority.ALWAYS);
        divider.getChildren().addAll(s1, or, s2);

        HBox demoGrid = new HBox(10);
        demoGrid.setAlignment(Pos.CENTER);
        demoGrid.getChildren().addAll(
                createMiniDemoCard("Admin", "admin@swimclub.com", "admin123", "#3b82f6"),
                createMiniDemoCard("Coach", "john@swimclub.com", "trainer123", "#22c55e"),
                createMiniDemoCard("Member", "mike@example.com", "swimmer123", "#a855f7"));

        section.getChildren().addAll(divider, demoGrid);
        return section;
    }

    private VBox createMiniDemoCard(String role, String u, String p, String color) {
        VBox card = new VBox(4);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(10));
        card.setPrefWidth(120);
        card.setStyle(
                "-fx-background-color: #18181b; -fx-background-radius: 8; -fx-border-color: #27272a; -fx-cursor: hand;");

        Label r = new Label(role);
        r.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        r.setTextFill(Color.web(color));
        Label click = new Label("Click to fill");
        click.setFont(Font.font("Segoe UI", 10));
        click.setTextFill(Color.web("#71717a"));

        card.getChildren().addAll(r, click);
        card.setOnMouseClicked(e -> {
            emailField.setText(u);
            passwordField.setText(p);
        });

        card.setOnMouseEntered(
                e -> card.setStyle("-fx-background-color: #27272a; -fx-background-radius: 8; -fx-border-color: " + color
                        + "; -fx-cursor: hand;"));
        card.setOnMouseExited(e -> card.setStyle(
                "-fx-background-color: #18181b; -fx-background-radius: 8; -fx-border-color: #27272a; -fx-cursor: hand;"));

        return card;
    }

    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Please enter your credentials");
            return;
        }

        if (!email.contains("@")) {
            showError("Please enter a valid email address");
            return;
        }

        if (password.length() < 8) {
            showError("Password must be at least 8 characters");
            return;
        }

        Optional<User> userOpt = authService.authenticate(email, password);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            System.out.println("Login successful for: " + user.getEmail() + " (Role: " + user.getRole() + ")");
            SessionManager.getInstance().login(user);

            if (user.getRole() == Role.TRAINER) {
                trainerDAO.findByUserId(user.getId()).ifPresentOrElse(
                        trainer -> {
                            System.out.println("Trainer session loaded for ID: " + trainer.getId());
                            SessionManager.getInstance().setCurrentTrainer(trainer);
                        },
                        () -> System.err.println("WARNING: No trainer profile found for user " + user.getId()));
            } else if (user.getRole() == Role.SWIMMER) {
                swimmerDAO.findByUserId(user.getId()).ifPresentOrElse(
                        swimmer -> {
                            System.out.println("Swimmer session loaded for ID: " + swimmer.getId());
                            SessionManager.getInstance().setCurrentSwimmer(swimmer);
                        },
                        () -> System.err.println("WARNING: No swimmer profile found for user " + user.getId()));
            }
            navigateToDashboard(user.getRole());
        } else {
            showError("Oops! Those credentials don't match our records.");
        }
    }

    private void navigateToDashboard(Role role) {
        Parent dashboardView = switch (role) {
            case ADMIN -> new AdminDashboardView().getView();
            case TRAINER -> new TrainerDashboardView().getView();
            case SWIMMER -> new SwimmerDashboardView().getView();
        };

        NavigationManager.getInstance().switchScene(dashboardView);
    }

    private void navigateToSignup() {
        NavigationManager.getInstance().switchScene(new SignupView().getView());
    }

    private void showError(String message) {
        errorLabel.setText("⚠ " + message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
        AnimationUtils.shake(errorLabel);
    }
}

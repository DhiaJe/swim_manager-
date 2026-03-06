package com.swimmanager.view;

import com.swimmanager.dao.SwimmerDAO;
import com.swimmanager.dao.TrainerDAO;
import com.swimmanager.dao.UserDAO;
import com.swimmanager.model.Role;
import com.swimmanager.model.Swimmer;
import com.swimmanager.model.Trainer;
import com.swimmanager.model.User;
import com.swimmanager.util.NavigationManager;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import com.swimmanager.util.AnimationUtils;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;


public class SignupView {
    private final UserDAO userDAO = new UserDAO();
    private StackPane signupContainer;
    private Role selectedRole = Role.SWIMMER;
    private Label errorLabel;

    public Parent getView() {
        HBox root = new HBox();
        root.setStyle("-fx-background-color: #ffffff;");

        // Left Side: Branding Section
        VBox branding = createBrandingSection();
        HBox.setHgrow(branding, Priority.SOMETIMES);

        // Right Side: Signup Form Container
        signupContainer = new StackPane();
        signupContainer.setPadding(new Insets(60));
        HBox.setHgrow(signupContainer, Priority.ALWAYS);

        VBox formContent = createSignupForm();
        signupContainer.getChildren().add(formContent);

        root.getChildren().addAll(branding, signupContainer);
        return root;
    }

    private VBox createBrandingSection() {
        VBox branding = new VBox(150);
        branding.setPadding(new Insets(60));
        branding.setAlignment(Pos.TOP_LEFT);
        branding.setMinWidth(600);
        branding.setStyle("-fx-background-color: linear-gradient(to bottom right, #4f46e5, #1e3a8a, #000000);");

        HBox logoRow = new HBox(12);
        logoRow.setAlignment(Pos.CENTER_LEFT);
        FontIcon logoIcon = new FontIcon(FontAwesomeSolid.WATER);
        logoIcon.setIconSize(32);
        logoIcon.setIconColor(Color.WHITE);
        Label logoLabel = new Label("SwimManager");
        logoLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        logoLabel.setTextFill(Color.WHITE);
        logoRow.getChildren().addAll(logoIcon, logoLabel);

        VBox centerText = new VBox(20);
        centerText.setAlignment(Pos.CENTER_LEFT);
        Label mainTitle = new Label("SwimManager");
        mainTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 52));
        mainTitle.setTextFill(Color.WHITE);
        Label mainSubtitle = new Label("Join the most advanced swimming management platform.");
        mainSubtitle.setFont(Font.font("Segoe UI", 20));
        mainSubtitle.setTextFill(Color.web("#e0e7ff"));
        centerText.getChildren().addAll(mainTitle, mainSubtitle);

        branding.getChildren().addAll(logoRow, centerText);
        return branding;
    }

    private VBox createSignupForm() {
        VBox form = new VBox(22);
        form.setAlignment(Pos.CENTER_LEFT);
        form.setMaxWidth(420);

        VBox header = new VBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Get started");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 42));
        title.setTextFill(Color.web("#18181b"));
        Label sub = new Label("Create a new account");
        sub.setFont(Font.font("Segoe UI", 16));
        sub.setTextFill(Color.web("#71717a"));
        vboxMargin(header, 0, 0, 15, 0);
        header.getChildren().addAll(title, sub);

        TextField firstNameField = createPremiumField("Enter first name");
        TextField lastNameField = createPremiumField("Enter last name");
        VBox fNameBox = createLabeledField("First Name", firstNameField);
        VBox lNameBox = createLabeledField("Last Name", lastNameField);
        HBox nameFieldsRow = new HBox(15, fNameBox, lNameBox);
        HBox.setHgrow(fNameBox, Priority.ALWAYS);
        HBox.setHgrow(lNameBox, Priority.ALWAYS);

        TextField emailField = createPremiumField("Enter email address");
        VBox emailBox = createLabeledField("Email Address", emailField);

        PasswordField passField = createPremiumPasswordField("Enter password");
        VBox passBox = createLabeledField("Password", passField);

        // Role Selection (Visual Toggle Cards)
        VBox roleSection = new VBox(15);
        Label roleLabel = new Label("Choose Account Type");
        roleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        roleLabel.setTextFill(Color.web("#374151"));
        VBox.setMargin(roleLabel, new Insets(8, 0, 0, 4));

        HBox roleRow = new HBox(20);
        roleRow.setAlignment(Pos.CENTER_LEFT);
        VBox swimmerCard = createRoleCard("Swimmer", FontAwesomeSolid.SWIMMER, Role.SWIMMER, true);
        VBox trainerCard = createRoleCard("Trainer", FontAwesomeSolid.USER_TIE, Role.TRAINER, false);
        swimmerCard.setOnMouseClicked(e -> {
            selectedRole = Role.SWIMMER;
            updateRoleUI(swimmerCard, trainerCard);
        });
        trainerCard.setOnMouseClicked(e -> {
            selectedRole = Role.TRAINER;
            updateRoleUI(trainerCard, swimmerCard);
        });
        roleRow.getChildren().addAll(swimmerCard, trainerCard);
        roleSection.getChildren().addAll(roleLabel, roleRow);

        errorLabel = new Label();
        errorLabel.setTextFill(Color.web("#ef4444"));
        errorLabel.setVisible(false);

        VBox footerActions = new VBox(20);
        footerActions.setAlignment(Pos.CENTER);
        vboxMargin(footerActions, 15, 0, 0, 0);

        MFXButton signupBtn = new MFXButton("Create Account");
        signupBtn.setPrefWidth(Double.MAX_VALUE);
        signupBtn.setPrefHeight(55);
        signupBtn.setStyle("-fx-background-color: #4f46e5; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-font-size: 16px; -fx-background-radius: 12; -fx-cursor: hand;");

        signupBtn.setOnAction(e -> {
            String fName = firstNameField.getText();
            String lName = lastNameField.getText();
            String email = emailField.getText();
            String pass = passField.getText();

            if (fName.isEmpty() || lName.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                showSignupError("Please fill all required fields");
                return;
            }

            if (!fName.matches("^[a-zA-Z\\s]+$") || !lName.matches("^[a-zA-Z\\s]+$")) {
                showSignupError("Names should not contain numbers");
                return;
            }

            if (!email.contains("@")) {
                showSignupError("Please enter a valid email address");
                return;
            }

            if (pass.length() < 8) {
                showSignupError("Password must be at least 8 characters");
                return;
            }

            String passwordHash = at.favre.lib.crypto.bcrypt.BCrypt.withDefaults().hashToString(12, pass.toCharArray());
            User user = new User(email, passwordHash, email, selectedRole);
            int userId = userDAO.save(user);

            if (userId > 0) {
                int profileId = -1;
                if (selectedRole == Role.SWIMMER) {
                    Swimmer swimmer = new Swimmer(fName, lName, null, "Other");
                    swimmer.setUserId(userId);
                    swimmer.setEmail(email);
                    profileId = new SwimmerDAO().save(swimmer);
                } else if (selectedRole == Role.TRAINER) {
                    Trainer trainer = new Trainer(fName, lName, "General");
                    trainer.setUserId(userId);
                    trainer.setEmail(email);
                    profileId = new TrainerDAO().save(trainer);
                }

                if (profileId > 0) {
                    showSuccessState();
                } else {
                    // Cleanup user if profile creation failed to avoid orphans
                    new UserDAO().delete(userId);
                    showSignupError("Profile creation failed. Please try again.");
                }
            } else {
                showSignupError("Registration failed. Email might already be in use.");
            }
        });

        // Icon Button for Back to Login as requested
        Button backToLoginBtn = new Button("Back to login");
        FontIcon backIcon = new FontIcon(FontAwesomeSolid.ARROW_LEFT);
        backIcon.setIconColor(Color.web("#4f46e5"));
        backIcon.setIconSize(16);
        backToLoginBtn.setGraphic(backIcon);
        backToLoginBtn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #4f46e5; -fx-font-weight: bold; -fx-cursor: hand; -fx-font-size: 14px;");
        backToLoginBtn.setOnAction(e -> navigateToLogin());

        footerActions.getChildren().addAll(signupBtn, backToLoginBtn);

        form.getChildren().addAll(header, nameFieldsRow, emailBox, passBox, roleSection, errorLabel, footerActions);
        return form;
    }

    private void vboxMargin(javafx.scene.Node node, double t, double r, double b, double l) {
        VBox.setMargin(node, new Insets(t, r, b, l));
    }

    private VBox createLabeledField(String labelText, Control field) {
        VBox box = new VBox(10);
        Label label = new Label(labelText);
        label.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        label.setTextFill(Color.web("#374151"));
        VBox.setMargin(label, new Insets(0, 0, 0, 4));
        field.setMaxWidth(Double.MAX_VALUE);
        box.getChildren().addAll(label, field);
        return box;
    }

    private TextField createPremiumField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setPrefHeight(50);
        field.setStyle("-fx-background-color: #ffffff; " +
                "-fx-border-color: #e2e8f0; " +
                "-fx-border-width: 1.5; " +
                "-fx-border-radius: 10; " +
                "-fx-background-radius: 10; " +
                "-fx-padding: 0 15 0 15; " +
                "-fx-text-fill: #1e293b; " +
                "-fx-prompt-text-fill: #94a3b8; " +
                "-fx-font-size: 14px;");

        field.focusedProperty().addListener((obs, old, newVal) -> {
            if (newVal)
                field.setStyle(field.getStyle().replace("-fx-border-color: #e2e8f0;",
                        "-fx-border-color: #4f46e5; -fx-border-width: 2;"));
            else
                field.setStyle(field.getStyle().replace("-fx-border-color: #4f46e5; -fx-border-width: 2;",
                        "-fx-border-color: #e2e8f0; -fx-border-width: 1.5;"));
        });
        return field;
    }

    private PasswordField createPremiumPasswordField(String prompt) {
        PasswordField field = new PasswordField();
        field.setPromptText(prompt);
        field.setPrefHeight(50);
        field.setStyle("-fx-background-color: #ffffff; " +
                "-fx-border-color: #e2e8f0; " +
                "-fx-border-width: 1.5; " +
                "-fx-border-radius: 10; " +
                "-fx-background-radius: 10; " +
                "-fx-padding: 0 15 0 15; " +
                "-fx-text-fill: #1e293b; " +
                "-fx-prompt-text-fill: #94a3b8; " +
                "-fx-font-size: 14px;");

        field.focusedProperty().addListener((obs, old, newVal) -> {
            if (newVal)
                field.setStyle(field.getStyle().replace("-fx-border-color: #e2e8f0;",
                        "-fx-border-color: #4f46e5; -fx-border-width: 2;"));
            else
                field.setStyle(field.getStyle().replace("-fx-border-color: #4f46e5; -fx-border-width: 2;",
                        "-fx-border-color: #e2e8f0; -fx-border-width: 1.5;"));
        });
        return field;
    }

    private void showSuccessState() {
        signupContainer.getChildren().clear();
        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);
        FontIcon icon = new FontIcon(FontAwesomeSolid.CHECK_CIRCLE);
        icon.setIconSize(64);
        icon.setIconColor(Color.web("#10b981"));
        Label l = new Label("Account created successfully!");
        l.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        box.getChildren().addAll(icon, l);
        signupContainer.getChildren().add(box);
        PauseTransition p = new PauseTransition(Duration.millis(2000));
        p.setOnFinished(e -> navigateToLogin());
        p.play();
    }

    private VBox createRoleCard(String title, FontAwesomeSolid icon, Role role, boolean active) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(15));
        card.setPrefSize(120, 100);
        card.setCursor(javafx.scene.Cursor.HAND);
        FontIcon fi = new FontIcon(icon);
        fi.setIconSize(24);
        Label label = new Label(title);
        label.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        card.getChildren().addAll(fi, label);
        applyRoleCardStyle(card, fi, label, active);
        return card;
    }

    private void updateRoleUI(VBox activeCard, VBox inactiveCard) {
        applyRoleCardStyle(activeCard, (FontIcon) activeCard.getChildren().get(0),
                (Label) activeCard.getChildren().get(1), true);
        applyRoleCardStyle(inactiveCard, (FontIcon) inactiveCard.getChildren().get(0),
                (Label) inactiveCard.getChildren().get(1), false);
    }

    private void applyRoleCardStyle(VBox card, FontIcon icon, Label label, boolean active) {
        if (active) {
            card.setStyle(
                    "-fx-background-color: white; -fx-border-color: #4f46e5; -fx-border-width: 2; -fx-border-radius: 12; -fx-background-radius: 12; -fx-effect: dropshadow(three-pass-box, rgba(79, 70, 229, 0.1), 10, 0, 0, 0);");
            icon.setIconColor(Color.web("#4f46e5"));
            label.setTextFill(Color.web("#4f46e5"));
        } else {
            card.setStyle(
                    "-fx-background-color: white; -fx-border-color: #e2e8f0; -fx-border-width: 1.5; -fx-border-radius: 12; -fx-background-radius: 12;");
            icon.setIconColor(Color.web("#71717a"));
            label.setTextFill(Color.web("#71717a"));
        }
    }

    private void navigateToLogin() {
        NavigationManager.getInstance().switchScene(new LoginView().getView());
    }

    private void showSignupError(String message) {
        errorLabel.setText("⚠ " + message);
        errorLabel.setVisible(true);
        AnimationUtils.shake(errorLabel);
    }
}

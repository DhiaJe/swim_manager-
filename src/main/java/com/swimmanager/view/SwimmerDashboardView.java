package com.swimmanager.view;

import com.swimmanager.dao.*;
import com.swimmanager.model.*;
import com.swimmanager.util.AnimationUtils;
import com.swimmanager.util.NavigationManager;
import com.swimmanager.util.SessionManager;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import com.swimmanager.util.ChartUtils;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class SwimmerDashboardView {
    private final SwimmerDAO swimmerDAO;
    private final TrainerDAO trainerDAO;
    private final CompetitionDAO competitionDAO;
    private final TrainingSessionDAO sessionDAO;

    private BorderPane mainLayout;
    private StackPane contentArea;
    private Swimmer currentSwimmer;
    private String currentSection = "dashboard";
    private Map<String, Button> navButtons = new HashMap<>();

    public SwimmerDashboardView() {
        this.swimmerDAO = new SwimmerDAO();
        this.trainerDAO = new TrainerDAO();
        this.competitionDAO = new CompetitionDAO();
        this.sessionDAO = new TrainingSessionDAO();
        this.currentSwimmer = SessionManager.getInstance().getCurrentSwimmer();
    }

    public Parent getView() {
        mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #09090b;");

        VBox sideNav = createSideNav();
        mainLayout.setLeft(sideNav);

        contentArea = new StackPane();
        contentArea.setStyle("-fx-background-color: #09090b;");
        mainLayout.setCenter(contentArea);

        showDashboard();
        return mainLayout;
    }

    private VBox createSideNav() {
        VBox nav = new VBox();
        nav.setPrefWidth(280);
        nav.setStyle("-fx-background-color: #09090b; -fx-border-color: #27272a; -fx-border-width: 0 1 0 0;");

        VBox header = new VBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(28, 24, 28, 24));

        HBox logoBox = new HBox(12);
        logoBox.setAlignment(Pos.CENTER_LEFT);
        FontIcon swimIcon = new FontIcon(FontAwesomeSolid.SWIMMER);
        swimIcon.setIconSize(26);
        swimIcon.setIconColor(Color.web("#a855f7"));
        Label title = new Label("SwimManager");
        title.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 22));
        title.setTextFill(Color.WHITE);
        logoBox.getChildren().addAll(swimIcon, title);

        String swimmerName = currentSwimmer != null ? currentSwimmer.getFullName() : "Swimmer";
        Label role = new Label(swimmerName);
        role.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 13));
        role.setTextFill(Color.web("#71717a"));

        header.getChildren().addAll(logoBox, role);

        VBox navItems = new VBox(6);
        navItems.setPadding(new Insets(16, 12, 16, 12));

        navItems.getChildren().addAll(
                createNavButton(FontAwesomeSolid.TACHOMETER_ALT, "Dashboard", "dashboard", true),
                createNavButton(FontAwesomeSolid.CALENDAR_ALT, "My Schedule", "schedule", false),
                createNavButton(FontAwesomeSolid.TROPHY, "Competitions", "competitions", false),
                createNavButton(FontAwesomeSolid.USER, "My Profile", "profile", false));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox logoutBox = new VBox();
        logoutBox.setPadding(new Insets(16, 12, 24, 12));
        Button logoutBtn = createNavButton(FontAwesomeSolid.SIGN_OUT_ALT, "Logout", "logout", false);
        logoutBox.getChildren().add(logoutBtn);

        nav.getChildren().addAll(header, navItems, spacer, logoutBox);
        return nav;
    }

    private Button createNavButton(FontAwesomeSolid icon, String text, String section, boolean active) {
        Button btn = new Button(text);
        FontIcon fontIcon = new FontIcon(icon);
        fontIcon.setIconSize(18);
        btn.setGraphic(fontIcon);
        btn.setGraphicTextGap(14);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 14));

        navButtons.put(section, btn);
        applyButtonStyle(btn, section.equals(currentSection));

        btn.setOnAction(e -> {
            if ("logout".equals(section))
                handleLogout();
            else {
                currentSection = section;
                updateNavStyles();
                showSection(section);
            }
        });
        return btn;
    }

    private void updateNavStyles() {
        navButtons.forEach((section, btn) -> {
            applyButtonStyle(btn, section.equals(currentSection));
        });
    }

    private void applyButtonStyle(Button btn, boolean active) {
        String color = active ? "#ffffff" : "#a1a1aa";
        btn.setTextFill(Color.web(color));
        if (btn.getGraphic() instanceof FontIcon icon) {
            icon.setIconColor(Color.web(color));
        }
        String style = "-fx-background-radius: 10; -fx-padding: 14 18; -fx-cursor: hand; ";
        btn.setStyle(style + (active ? "-fx-background-color: #a855f7;" : "-fx-background-color: transparent;"));
    }

    private void showSection(String section) {
        switch (section) {
            case "dashboard" -> showDashboard();
            case "schedule" -> showMySchedule();
            case "competitions" -> showMyCompetitions();
            case "profile" -> showMyProfile();
        }
    }

    private void showDashboard() {
        VBox dashboard = new VBox(28);
        dashboard.setPadding(new Insets(32));
        dashboard.setStyle("-fx-background-color: #09090b;");

        VBox header = new VBox(6);
        String swimmerName = currentSwimmer != null ? currentSwimmer.getFirstName() : "Swimmer";
        Label titleLabel = new Label("Welcome back, " + swimmerName + "!");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 32));
        titleLabel.setTextFill(Color.WHITE);
        Label subtitleLabel = new Label("Here's your swimming progress and upcoming schedule");
        subtitleLabel.setFont(Font.font("Segoe UI", 15));
        subtitleLabel.setTextFill(Color.web("#71717a"));
        header.getChildren().addAll(titleLabel, subtitleLabel);

        int sessionCount = currentSwimmer != null ? sessionDAO.findBySwimmer(currentSwimmer.getId()).size() : 0;
        int competitionCount = currentSwimmer != null ? competitionDAO.findBySwimmer(currentSwimmer.getId()).size() : 0;

        HBox statsRow = new HBox(20);
        statsRow.getChildren().addAll(
                createStatCard("Training Sessions", sessionCount, FontAwesomeSolid.CALENDAR_CHECK, "#3b82f6",
                        "#1e3a8a"),
                createStatCard("Competitions", competitionCount, FontAwesomeSolid.TROPHY, "#a855f7", "#581c87"),
                createStatCard("My Age", currentSwimmer != null ? currentSwimmer.getAge() : 0,
                        FontAwesomeSolid.BIRTHDAY_CAKE, "#22c55e", "#14532d"));

        HBox analyticsRow = createSwimmerAnalytics();
        VBox.setVgrow(analyticsRow, Priority.ALWAYS);

        VBox todayTraining = createTodayTrainingSection();
        VBox intensityHeatmap = createTrainingHeatmap();
        VBox.setVgrow(intensityHeatmap, Priority.ALWAYS);

        dashboard.getChildren().addAll(header, statsRow, analyticsRow, intensityHeatmap, todayTraining);

        // Apply Premium Staggered Entrance (GSAP style)
        AnimationUtils.createStaggeredEntrance(List.of(header, statsRow, analyticsRow, intensityHeatmap, todayTraining),
                120);

        ScrollPane scrollPane = new ScrollPane(dashboard);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: #09090b; -fx-background: #09090b;");

        contentArea.getChildren().setAll(scrollPane);
    }

    private VBox createStatCard(String label, int value, FontAwesomeSolid icon, String accentColor, String bgColor) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(24));
        card.setPrefWidth(220);
        card.setStyle("-fx-background-color: linear-gradient(135deg, " + bgColor + ", " + accentColor + "40); " +
                "-fx-background-radius: 16; -fx-border-color: " + accentColor + "60; -fx-border-radius: 16;");
        HBox.setHgrow(card, Priority.ALWAYS);

        HBox content = new HBox();
        content.setAlignment(Pos.CENTER_LEFT);

        VBox textBox = new VBox(4);
        Label valueLabel = new Label(String.valueOf(value));
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 38));
        valueLabel.setTextFill(Color.WHITE);
        Label labelLabel = new Label(label);
        labelLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 14));
        labelLabel.setTextFill(Color.web("#ffffffcc"));
        textBox.getChildren().addAll(valueLabel, labelLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        FontIcon iconNode = new FontIcon(icon);
        iconNode.setIconSize(44);
        iconNode.setIconColor(Color.web("#ffffff30"));

        content.getChildren().addAll(textBox, spacer, iconNode);
        card.getChildren().add(content);
        return card;
    }

    private HBox createSwimmerAnalytics() {
        HBox container = new HBox(20);
        HBox.setHgrow(container, Priority.ALWAYS);

        VBox volumeBox = new VBox(20);
        volumeBox.setPadding(new Insets(24));
        volumeBox.setStyle(
                "-fx-background-color: #18181b; -fx-background-radius: 16; -fx-border-color: #27272a; -fx-border-radius: 16;");
        HBox.setHgrow(volumeBox, Priority.ALWAYS);

        Label title = new Label("Training Volume & Progress");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.WHITE);

        Map<String, List<Integer>> data = new LinkedHashMap<>();
        data.put("Pool Time (min)", List.of(60, 90, 45, 120, 80, 100, 70, 110, 90, 130, 110, 150));
        data.put("Drills Volume", List.of(30, 40, 20, 50, 35, 45, 30, 60, 50, 70, 60, 80));

        StackedAreaChart<String, Number> volumeChart = ChartUtils.createInteractiveStackedAreaChart("", "Month",
                "Minutes", data);
        volumeChart.setPrefHeight(300);
        HBox.setHgrow(volumeChart, Priority.ALWAYS);
        volumeBox.getChildren().addAll(title, volumeChart);

        VBox extraChartsBox = new VBox(20);
        extraChartsBox.setPrefWidth(450);

        VBox scatterBox = new VBox(15);
        scatterBox.setPadding(new Insets(24));
        scatterBox.setStyle(
                "-fx-background-color: #18181b; -fx-background-radius: 16; -fx-border-color: #27272a; -fx-border-radius: 16;");
        Label sTitle = new Label("My Speed Consistency");
        sTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        sTitle.setTextFill(Color.WHITE);
        XYChart.Series<Number, Number> mSeries = new XYChart.Series<>();
        mSeries.setName("Personal Records");
        mSeries.getData().add(new XYChart.Data<>(1, 32.5));
        mSeries.getData().add(new XYChart.Data<>(2, 31.8));
        mSeries.getData().add(new XYChart.Data<>(3, 31.2));
        ScatterChart<Number, Number> scatter = ChartUtils.createInteractiveScatterChart("", "Session", "Time (s)",
                List.of(mSeries));
        scatter.setPrefHeight(200);
        scatterBox.getChildren().addAll(sTitle, scatter);

        VBox radarBox = new VBox(15);
        radarBox.setPadding(new Insets(24));
        radarBox.setStyle(
                "-fx-background-color: #18181b; -fx-background-radius: 16; -fx-border-color: #27272a; -fx-border-radius: 16;");
        Map<String, Double> mySkills = new LinkedHashMap<>();
        mySkills.put("Start", 85.0);
        mySkills.put("Turn", 70.0);
        mySkills.put("Finish", 92.0);
        Parent radar = ChartUtils.createRadarChart("My Skill Profile", mySkills);
        radarBox.getChildren().add(radar);

        extraChartsBox.getChildren().addAll(scatterBox, radarBox);
        container.getChildren().addAll(volumeBox, extraChartsBox);
        return container;
    }

    private VBox createTodayTrainingSection() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(24));
        container.setStyle(
                "-fx-background-color: #18181b; -fx-background-radius: 16; -fx-border-color: #27272a; -fx-border-radius: 16;");
        HBox.setHgrow(container, Priority.ALWAYS);

        Label title = new Label("Today's Training");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.WHITE);

        DayOfWeek today = LocalDate.now().getDayOfWeek();
        List<TrainingSession> todaySessions = currentSwimmer != null
                ? sessionDAO.findBySwimmer(currentSwimmer.getId()).stream()
                        .filter(s -> s.getDayOfWeek() == today)
                        .toList()
                : List.of();

        if (todaySessions.isEmpty()) {
            Label noSessions = new Label("No training scheduled for today");
            noSessions.setTextFill(Color.web("#71717a"));
            container.getChildren().addAll(title, noSessions);
        } else {
            VBox list = new VBox(12);
            for (TrainingSession session : todaySessions) {
                list.getChildren().add(createSessionRow(session));
            }
            container.getChildren().addAll(title, list);
        }
        return container;
    }

    private HBox createSessionRow(TrainingSession session) {
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(16));
        row.setStyle("-fx-background-color: #27272a; -fx-background-radius: 12;");

        VBox timeBox = new VBox();
        timeBox.setAlignment(Pos.CENTER);
        timeBox.setPadding(new Insets(10, 15, 10, 15));
        timeBox.setStyle(
                "-fx-background-color: #1e3a8a; -fx-background-radius: 8; -fx-border-color: #3b82f6; -fx-border-radius: 8;");

        Label timeLabel = new Label(session.getStartTime() != null ? session.getStartTime().toString() : "TBD");
        timeLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        timeLabel.setTextFill(Color.WHITE);
        timeBox.getChildren().add(timeLabel);

        VBox info = new VBox(4);
        Label titleLabel = new Label(session.getTitle());
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        titleLabel.setTextFill(Color.WHITE);
        Label subLabel = new Label("📍 " + (session.getLocation() != null ? session.getLocation() : "Pool") + " • "
                + session.getSessionType());
        subLabel.setTextFill(Color.web("#71717a"));
        subLabel.setFont(Font.font("Segoe UI", 12));
        info.getChildren().addAll(titleLabel, subLabel);

        row.getChildren().addAll(timeBox, info);
        return row;
    }

    private VBox createUpcomingCompetitionsSection() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(24));
        container.setStyle(
                "-fx-background-color: #18181b; -fx-background-radius: 16; -fx-border-color: #27272a; -fx-border-radius: 16;");
        HBox.setHgrow(container, Priority.ALWAYS);

        Label title = new Label("Upcoming Competitions");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.WHITE);

        List<Competition> comps = currentSwimmer != null ? competitionDAO.findBySwimmer(currentSwimmer.getId())
                : List.of();

        if (comps.isEmpty()) {
            Label noComps = new Label("No upcoming competitions");
            noComps.setTextFill(Color.web("#71717a"));
            container.getChildren().addAll(title, noComps);
        } else {
            VBox list = new VBox(12);
            for (Competition c : comps) {
                list.getChildren().add(createCompRow(c));
            }
            container.getChildren().addAll(title, list);
        }
        return container;
    }

    private HBox createCompRow(Competition c) {
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(16));
        row.setStyle("-fx-background-color: #27272a; -fx-background-radius: 12;");

        VBox dateBox = new VBox();
        dateBox.setAlignment(Pos.CENTER);
        dateBox.setPadding(new Insets(10, 15, 10, 15));
        dateBox.setStyle(
                "-fx-background-color: #581c87; -fx-background-radius: 8; -fx-border-color: #a855f7; -fx-border-radius: 8;");

        Label dateLabel = new Label(c.getDate().toString());
        dateLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        dateLabel.setTextFill(Color.WHITE);
        dateBox.getChildren().add(dateLabel);

        VBox info = new VBox(4);
        Label nameLabel = new Label(c.getName());
        nameLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        nameLabel.setTextFill(Color.WHITE);
        Label locLabel = new Label("📍 " + c.getLocation());
        locLabel.setTextFill(Color.web("#71717a"));
        locLabel.setFont(Font.font("Segoe UI", 12));
        info.getChildren().addAll(nameLabel, locLabel);

        row.getChildren().addAll(dateBox, info);
        return row;
    }

    private void showMySchedule() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #09090b;");

        Label titleLabel = new Label("Weekly Training");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);

        // Table Controls Row
        HBox controls = new HBox(16);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.getStyleClass().add("table-controls");

        StackPane searchBox = new StackPane();
        TextField searchField = new TextField();
        searchField.setPromptText("Search sessions...");
        searchField.setPrefWidth(300);
        searchField.getStyleClass().add("search-field");
        searchField.setStyle("-fx-padding: 0 0 0 35;");
        FontIcon searchIcon = new FontIcon(FontAwesomeSolid.SEARCH);
        searchIcon.setIconSize(14);
        searchIcon.setIconColor(Color.web("#71717a"));
        StackPane.setAlignment(searchIcon, Pos.CENTER_LEFT);
        StackPane.setMargin(searchIcon, new Insets(0, 0, 0, 12));
        searchBox.getChildren().addAll(searchField, searchIcon);
        controls.getChildren().add(searchBox);

        TableView<TrainingSession> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getStyleClass().add("interactive-table");

        TableColumn<TrainingSession, String> titleCol = createColumn("Session", FontAwesomeSolid.CLOCK);
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        TableColumn<TrainingSession, String> dayCol = createColumn("Day", FontAwesomeSolid.CALENDAR_DAY);
        dayCol.setCellValueFactory(d -> {
            DayOfWeek day = d.getValue().getDayOfWeek();
            return new javafx.beans.property.SimpleStringProperty(day != null ? day.name() : "TBD");
        });
        TableColumn<TrainingSession, String> timeCol = createColumn("Time Window", FontAwesomeSolid.HOURGLASS_HALF);
        timeCol.setCellValueFactory(d -> {
            String time = d.getValue().getTimeRange();
            return new javafx.beans.property.SimpleStringProperty(time != null ? time : "TBD");
        });
        titleCol.setPrefWidth(300);
        dayCol.setPrefWidth(150);
        timeCol.setPrefWidth(200);

        table.getColumns().addAll(titleCol, dayCol, timeCol);

        List<TrainingSession> sessions = currentSwimmer != null ? sessionDAO.findBySwimmer(currentSwimmer.getId())
                : List.of();
        FilteredList<TrainingSession> filteredData = new FilteredList<>(FXCollections.observableArrayList(sessions),
                p -> true);

        searchField.textProperty().addListener((obs, oldV, newV) -> {
            filteredData.setPredicate(s -> newV == null || newV.isEmpty() ||
                    s.getTitle().toLowerCase().contains(newV.toLowerCase()));
        });

        table.setItems(filteredData);
        VBox.setVgrow(table, Priority.ALWAYS);

        content.getChildren().addAll(titleLabel, controls, table);
        contentArea.getChildren().setAll(content);
    }

    private <T, V> TableColumn<T, V> createColumn(String title, FontAwesomeSolid icon) {
        TableColumn<T, V> col = new TableColumn<>();
        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        FontIcon fontIcon = new FontIcon(icon);
        fontIcon.setIconSize(14);
        fontIcon.setIconColor(Color.web("#a1a1aa"));
        Label label = new Label(title);
        header.getChildren().addAll(fontIcon, label);
        col.setGraphic(header);
        return col;
    }

    private void showMyCompetitions() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #09090b;");

        Label titleLabel = new Label("My Competitions");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);

        // Table Controls Row
        HBox controls = new HBox(16);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.getStyleClass().add("table-controls");

        StackPane searchBox = new StackPane();
        TextField searchField = new TextField();
        searchField.setPromptText("Search events...");
        searchField.setPrefWidth(300);
        searchField.getStyleClass().add("search-field");
        searchField.setStyle("-fx-padding: 0 0 0 35;");
        FontIcon searchIcon = new FontIcon(FontAwesomeSolid.SEARCH);
        searchIcon.setIconSize(14);
        searchIcon.setIconColor(Color.web("#71717a"));
        StackPane.setAlignment(searchIcon, Pos.CENTER_LEFT);
        StackPane.setMargin(searchIcon, new Insets(0, 0, 0, 12));
        searchBox.getChildren().addAll(searchField, searchIcon);
        controls.getChildren().add(searchBox);

        TableView<Competition> table = new TableView<>();
        table.getStyleClass().add("interactive-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Competition, String> nameCol = createColumn("Event Name", FontAwesomeSolid.TROPHY);
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<Competition, String> locCol = createColumn("Location", FontAwesomeSolid.MAP_MARKER_ALT);
        locCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        TableColumn<Competition, LocalDate> dateCol = createColumn("Date", FontAwesomeSolid.CALENDAR_DAY);
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        nameCol.setPrefWidth(300);
        locCol.setPrefWidth(250);
        dateCol.setPrefWidth(150);

        table.getColumns().addAll(nameCol, locCol, dateCol);

        List<Competition> comps = currentSwimmer != null ? competitionDAO.findBySwimmer(currentSwimmer.getId())
                : List.of();
        FilteredList<Competition> filteredData = new FilteredList<>(FXCollections.observableArrayList(comps),
                p -> true);

        searchField.textProperty().addListener((obs, oldV, newV) -> {
            filteredData.setPredicate(c -> newV == null || newV.isEmpty() ||
                    c.getName().toLowerCase().contains(newV.toLowerCase()));
        });

        table.setItems(filteredData);
        VBox.setVgrow(table, Priority.ALWAYS);

        content.getChildren().addAll(titleLabel, controls, table);
        contentArea.getChildren().setAll(content);
    }

    private void showMyProfile() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #09090b;");

        Label titleLabel = new Label("My Profile");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);

        VBox card = new VBox(24);
        card.setPadding(new Insets(32));
        card.setStyle(
                "-fx-background-color: #18181b; -fx-background-radius: 16; -fx-border-color: #27272a; -fx-border-radius: 16;");

        if (currentSwimmer != null) {
            HBox header = new HBox(24);
            header.setAlignment(Pos.CENTER_LEFT);

            StackPane avatar = new StackPane();
            avatar.setMinSize(80, 80);
            avatar.setStyle(
                    "-fx-background-color: linear-gradient(135deg, #a855f7, #7c3aed); -fx-background-radius: 40;");
            String initial1 = (currentSwimmer.getFirstName() != null && !currentSwimmer.getFirstName().isEmpty())
                    ? currentSwimmer.getFirstName().substring(0, 1)
                    : "?";
            String initial2 = (currentSwimmer.getLastName() != null && !currentSwimmer.getLastName().isEmpty())
                    ? currentSwimmer.getLastName().substring(0, 1)
                    : "?";
            Label initials = new Label(initial1 + initial2);
            initials.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
            initials.setTextFill(Color.WHITE);
            avatar.getChildren().add(initials);

            VBox info = new VBox(6);
            Label name = new Label(currentSwimmer.getFullName());
            name.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
            name.setTextFill(Color.WHITE);
            Label sub = new Label("Member since "
                    + (currentSwimmer.getRegistrationDate() != null ? currentSwimmer.getRegistrationDate().toString()
                            : "2024"));
            sub.setTextFill(Color.web("#71717a"));
            info.getChildren().addAll(name, sub);
            header.getChildren().addAll(avatar, info);

            GridPane details = new GridPane();
            details.setHgap(40);
            details.setVgap(16);
            details.setPadding(new Insets(24, 0, 0, 0));

            addDetailRow(details, 0, "Category", currentSwimmer.getCategory());
            addDetailRow(details, 1, "Specialization", currentSwimmer.getSpecialization());
            addDetailRow(details, 2, "Date of Birth",
                    currentSwimmer.getDateOfBirth() != null ? currentSwimmer.getDateOfBirth().toString() : null);
            addDetailRow(details, 3, "Gender", currentSwimmer.getGender());

            MFXButton editBtn = new MFXButton("Edit Profile");
            editBtn.setStyle(
                    "-fx-background-color: #a855f7; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8 24;");
            editBtn.setOnAction(e -> showEditProfileDialog());

            card.getChildren().addAll(header, new Separator(), details, editBtn);
        }

        content.getChildren().addAll(titleLabel, card);
        contentArea.getChildren().setAll(content);
    }

    private void showEditProfileDialog() {
        Dialog<Swimmer> dialog = new Dialog<>();
        dialog.setTitle("Edit My Profile");
        dialog.getDialogPane().setStyle("-fx-background-color: #18181b;");

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setPadding(new Insets(32));

        TextField firstNameField = createDarkField(currentSwimmer.getFirstName());
        TextField lastNameField = createDarkField(currentSwimmer.getLastName());
        TextField specField = createDarkField(currentSwimmer.getSpecialization());
        TextField phoneField = createDarkField(currentSwimmer.getPhoneNumber());
        TextField emergencyField = createDarkField(currentSwimmer.getEmergencyContact());
        DatePicker dobPicker = new DatePicker(
                currentSwimmer.getDateOfBirth() != null ? currentSwimmer.getDateOfBirth() : LocalDate.now());
        dobPicker.setStyle("-fx-background-color: #27272a;");

        grid.addRow(0, createLabel("First Name:"), firstNameField);
        grid.addRow(1, createLabel("Last Name:"), lastNameField);
        grid.addRow(2, createLabel("Birth Date:"), dobPicker);
        grid.addRow(3, createLabel("Specialization:"), specField);
        grid.addRow(4, createLabel("Phone:"), phoneField);
        grid.addRow(5, createLabel("Emergency:"), emergencyField);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                currentSwimmer.setFirstName(firstNameField.getText());
                currentSwimmer.setLastName(lastNameField.getText());
                currentSwimmer.setDateOfBirth(dobPicker.getValue());
                currentSwimmer.setSpecialization(specField.getText());
                currentSwimmer.setPhoneNumber(phoneField.getText());
                currentSwimmer.setEmergencyContact(emergencyField.getText());
                return currentSwimmer;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(s -> {
            if (swimmerDAO.update(s)) {
                showMyProfile();
            }
        });
    }

    private TextField createDarkField(String text) {
        TextField f = new TextField(text != null ? text : "");
        f.setStyle(
                "-fx-background-color: #27272a; -fx-text-fill: white; -fx-border-color: #3f3f46; -fx-background-radius: 6;");
        return f;
    }

    private Label createLabel(String text) {
        Label l = new Label(text);
        l.setTextFill(Color.web("#a1a1aa"));
        return l;
    }

    private void addDetailRow(GridPane grid, int row, String label, String value) {
        Label l = new Label(label);
        l.setTextFill(Color.web("#71717a"));
        l.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 14));
        Label v = new Label(value != null ? value : "Not specified");
        v.setTextFill(Color.WHITE);
        v.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        grid.add(l, 0, row);
        grid.add(v, 1, row);
    }

    private void handleLogout() {
        SessionManager.getInstance().logout();
        NavigationManager.getInstance().clearCache();
        NavigationManager.getInstance().switchScene(new LoginView().getView());
    }

    private VBox createTrainingHeatmap() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(24));
        container.setStyle(
                "-fx-background-color: #18181b; -fx-background-radius: 16; -fx-border-color: #27272a; -fx-border-radius: 16;");

        Map<String, Map<String, Integer>> data = new LinkedHashMap<>();
        String[] weeks = { "Week 1", "Week 2", "Week 3", "Week 4" };
        String[] days = { "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun" };

        java.util.Random rnd = new java.util.Random();
        for (String week : weeks) {
            Map<String, Integer> row = new LinkedHashMap<>();
            for (String day : days) {
                row.put(day, rnd.nextInt(100)); // Training intensity score
            }
            data.put(week, row);
        }

        Parent heatmap = ChartUtils.createHeatmap("Monthly Training Intensity Index", data);
        container.getChildren().add(heatmap);
        return container;
    }
}

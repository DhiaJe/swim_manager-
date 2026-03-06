package com.swimmanager.view;

import com.swimmanager.dao.*;
import com.swimmanager.model.*;
import com.swimmanager.util.AnimationUtils;
import com.swimmanager.util.MapUtils;
import com.swimmanager.util.NavigationManager;
import com.swimmanager.util.SessionManager;
import io.github.palexdev.materialfx.controls.*;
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
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import com.swimmanager.util.ChartUtils;

public class TrainerDashboardView {
    private final SwimmerDAO swimmerDAO;
    private final TrainerDAO trainerDAO;
    private final CompetitionDAO competitionDAO;
    private final TrainingSessionDAO sessionDAO;
    private final UserDAO userDAO;

    private BorderPane mainLayout;
    private StackPane contentArea;
    private Trainer currentTrainer;
    private String currentSection = "dashboard";
    private Map<String, Button> navButtons = new HashMap<>();

    public TrainerDashboardView() {
        this.swimmerDAO = new SwimmerDAO();
        this.trainerDAO = new TrainerDAO();
        this.competitionDAO = new CompetitionDAO();
        this.sessionDAO = new TrainingSessionDAO();
        this.userDAO = new UserDAO();
        this.currentTrainer = SessionManager.getInstance().getCurrentTrainer();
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
        FontIcon swimIcon = new FontIcon(FontAwesomeSolid.WATER);
        swimIcon.setIconSize(26);
        swimIcon.setIconColor(Color.web("#22c55e"));
        Label title = new Label("SwimManager");
        title.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 22));
        title.setTextFill(Color.WHITE);
        logoBox.getChildren().addAll(swimIcon, title);

        String trainerName = currentTrainer != null ? currentTrainer.getFullName() : "Trainer";
        Label role = new Label("Trainer: " + trainerName);
        role.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 13));
        role.setTextFill(Color.web("#71717a"));

        header.getChildren().addAll(logoBox, role);

        VBox navItems = new VBox(6);
        navItems.setPadding(new Insets(16, 12, 16, 12));

        navItems.getChildren().addAll(
                createNavButton(FontAwesomeSolid.TACHOMETER_ALT, "Dashboard", "dashboard", true),
                createNavButton(FontAwesomeSolid.SWIMMER, "My Swimmers", "swimmers", false),
                createNavButton(FontAwesomeSolid.CALENDAR_ALT, "My Sessions", "sessions", false),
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
        btn.setStyle(style + (active ? "-fx-background-color: #22c55e;" : "-fx-background-color: transparent;"));
    }

    private void showSection(String section) {
        switch (section) {
            case "dashboard" -> showDashboard();
            case "swimmers" -> showMySwimmers();
            case "sessions" -> showMySessions();
            case "competitions" -> showCompetitions();
            case "profile" -> showMyProfile();
        }
    }

    private void showDashboard() {
        VBox dashboard = new VBox(28);
        dashboard.setPadding(new Insets(32));
        dashboard.setStyle("-fx-background-color: #09090b;");

        VBox header = new VBox(6);
        String trainerName = currentTrainer != null ? currentTrainer.getFirstName() : "Trainer";
        Label titleLabel = new Label("Welcome, " + trainerName + "!");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 32));
        titleLabel.setTextFill(Color.WHITE);
        Label subtitleLabel = new Label("Manage your swimmers and training sessions");
        subtitleLabel.setFont(Font.font("Segoe UI", 15));
        subtitleLabel.setTextFill(Color.web("#71717a"));
        header.getChildren().addAll(titleLabel, subtitleLabel);

        int swimmerCount = currentTrainer != null ? trainerDAO.countSwimmers(currentTrainer.getId()) : 0;
        int sessionCount = currentTrainer != null ? sessionDAO.findByTrainer(currentTrainer.getId()).size() : 0;

        HBox statsRow = new HBox(20);
        statsRow.getChildren().addAll(
                createStatCard("My Swimmers", swimmerCount, FontAwesomeSolid.SWIMMER, "#22c55e", "#14532d"),
                createStatCard("My Sessions", sessionCount, FontAwesomeSolid.CALENDAR_CHECK, "#3b82f6", "#1e3a8a"),
                createStatCard("Club Events", competitionDAO.countUpcoming(), FontAwesomeSolid.TROPHY, "#f59e0b",
                        "#78350f"));

        HBox analyticsRow = createAnalyticsSection();
        VBox.setVgrow(analyticsRow, Priority.ALWAYS);

        VBox todaySessions = createTodaySessionsSection();
        dashboard.getChildren().addAll(header, statsRow, analyticsRow, todaySessions);

        // Apply Premium Staggered Entrance
        AnimationUtils.createStaggeredEntrance(List.of(header, statsRow, analyticsRow, todaySessions), 100);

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

    private HBox createAnalyticsSection() {
        HBox container = new HBox(20);
        HBox.setHgrow(container, Priority.ALWAYS);

        VBox performanceBox = new VBox(20);
        performanceBox.setPadding(new Insets(24));
        performanceBox.setStyle(
                "-fx-background-color: #18181b; -fx-background-radius: 16; -fx-border-color: #27272a; -fx-border-radius: 16;");
        HBox.setHgrow(performanceBox, Priority.ALWAYS);

        Label title = new Label("Squad Performance Analysis");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.WHITE);

        Map<String, List<Integer>> distData = new HashMap<>();
        distData.put("Avg. Progress", List.of(45, 52, 48, 61, 55, 68));
        StackedAreaChart<String, Number> streamGraph = ChartUtils.createInteractiveStackedAreaChart("", "Session",
                "Score", distData);
        streamGraph.setPrefHeight(300);
        performanceBox.getChildren().addAll(title, streamGraph);

        VBox extraChartsBox = new VBox(20);
        extraChartsBox.setPrefWidth(450);

        VBox scatterBox = new VBox(15);
        scatterBox.setPadding(new Insets(24));
        scatterBox.setStyle(
                "-fx-background-color: #18181b; -fx-background-radius: 16; -fx-border-color: #27272a; -fx-border-radius: 16;");
        Label sTitle = new Label("Performance Density");
        sTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        sTitle.setTextFill(Color.WHITE);
        XYChart.Series<Number, Number> trSeries = new XYChart.Series<>();
        trSeries.setName("Squad");
        trSeries.getData().add(new XYChart.Data<>(10, 60));
        trSeries.getData().add(new XYChart.Data<>(45, 82));
        trSeries.getData().add(new XYChart.Data<>(80, 95));
        ScatterChart<Number, Number> trScatter = ChartUtils.createInteractiveScatterChart("", "Attendance", "Result",
                List.of(trSeries));
        trScatter.setPrefHeight(200);
        scatterBox.getChildren().addAll(sTitle, trScatter);

        VBox radarBox = new VBox(15);
        radarBox.setPadding(new Insets(24));
        radarBox.setStyle(
                "-fx-background-color: #18181b; -fx-background-radius: 16; -fx-border-color: #27272a; -fx-border-radius: 16;");
        Map<String, Double> skillData = new LinkedHashMap<>();
        skillData.put("Technical", 88.0);
        skillData.put("Mental", 75.0);
        skillData.put("Physical", 82.0);
        Parent trRadar = ChartUtils.createRadarChart("Squad Skills", skillData);
        radarBox.getChildren().add(trRadar);

        extraChartsBox.getChildren().addAll(scatterBox, radarBox);
        container.getChildren().addAll(performanceBox, extraChartsBox);
        return container;
    }

    private VBox createTodaySessionsSection() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(24));
        container.setStyle(
                "-fx-background-color: #18181b; -fx-background-radius: 16; -fx-border-color: #27272a; -fx-border-radius: 16;");
        HBox.setHgrow(container, Priority.ALWAYS);

        Label title = new Label("Today's Sessions");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.WHITE);

        DayOfWeek today = java.time.LocalDate.now().getDayOfWeek();
        List<TrainingSession> todayList = sessionDAO.findByDay(today).stream()
                .filter(s -> currentTrainer != null && s.getTrainerId() == currentTrainer.getId())
                .toList();

        if (todayList.isEmpty()) {
            Label noSessions = new Label("No sessions scheduled for today");
            noSessions.setTextFill(Color.web("#71717a"));
            container.getChildren().addAll(title, noSessions);
        } else {
            VBox list = new VBox(12);
            for (TrainingSession session : todayList) {
                list.getChildren().add(createSessionItem(session));
            }
            container.getChildren().addAll(title, list);
        }
        return container;
    }

    private HBox createSessionItem(TrainingSession session) {
        HBox item = new HBox(16);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(16));
        item.setStyle("-fx-background-color: #27272a; -fx-background-radius: 12;");

        VBox timeBox = new VBox();
        timeBox.setAlignment(Pos.CENTER);
        timeBox.setPadding(new Insets(10, 15, 10, 15));
        timeBox.setStyle(
                "-fx-background-color: #1e3a8a; -fx-background-radius: 8; -fx-border-color: #3b82f6; -fx-border-radius: 8;");

        Label timeLabel = new Label(session.getStartTime() != null ? session.getStartTime().toString() : "");
        timeLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        timeLabel.setTextFill(Color.WHITE);
        timeBox.getChildren().add(timeLabel);

        VBox info = new VBox(4);
        Label titleLabel = new Label(session.getTitle());
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        titleLabel.setTextFill(Color.WHITE);

        Label subLabel = new Label("📍 " + (session.getLocation() != null ? session.getLocation() : "TBD") +
                " • 👥 " + session.getCurrentEnrollment() + " swimmers");
        subLabel.setFont(Font.font("Segoe UI", 12));
        subLabel.setTextFill(Color.web("#71717a"));

        info.getChildren().addAll(titleLabel, subLabel);
        item.getChildren().addAll(timeBox, info);
        return item;
    }

    private HBox createSwimmerRow(Swimmer swimmer) {
        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(12));
        row.setStyle("-fx-background-color: #27272a; -fx-background-radius: 10;");

        StackPane avatar = new StackPane();
        avatar.setMinSize(40, 40);
        avatar.setStyle("-fx-background-color: linear-gradient(135deg, #22c55e, #15803d); -fx-background-radius: 20;");
        Label initials = new Label(swimmer.getFirstName().substring(0, 1) + swimmer.getLastName().substring(0, 1));
        initials.setTextFill(Color.WHITE);
        initials.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        avatar.getChildren().add(initials);

        VBox info = new VBox(2);
        Label name = new Label(swimmer.getFullName());
        name.setTextFill(Color.WHITE);
        name.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        Label category = new Label(swimmer.getCategory() != null ? swimmer.getCategory() : "Swimmer");
        category.setTextFill(Color.web("#71717a"));
        category.setFont(Font.font("Segoe UI", 12));
        info.getChildren().addAll(name, category);

        row.getChildren().addAll(avatar, info);
        return row;
    }

    private void showMySwimmers() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #09090b;");

        Label titleLabel = new Label("My Swimmers");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);

        // Table Controls Row
        HBox controls = new HBox(16);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.getStyleClass().add("table-controls");

        StackPane searchBox = new StackPane();
        TextField searchField = new TextField();
        searchField.setPromptText("Search by name...");
        searchField.setPrefWidth(300);
        searchField.getStyleClass().add("search-field");
        searchField.setStyle("-fx-padding: 0 0 0 35;");
        FontIcon searchIcon = new FontIcon(FontAwesomeSolid.SEARCH);
        searchIcon.setIconSize(14);
        searchIcon.setIconColor(Color.web("#71717a"));
        StackPane.setAlignment(searchIcon, Pos.CENTER_LEFT);
        StackPane.setMargin(searchIcon, new Insets(0, 0, 0, 12));
        searchBox.getChildren().addAll(searchField, searchIcon);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        MFXButton addBtn = new MFXButton("Register Swimmer");
        addBtn.setStyle(
                "-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8 16;");
        addBtn.setOnAction(e -> showSwimmerDialog(null));

        controls.getChildren().addAll(searchBox, spacer, addBtn);

        TableView<Swimmer> table = createInteractiveSwimmerTable();
        List<Swimmer> mySwimmers = currentTrainer != null ? swimmerDAO.findByTrainer(currentTrainer.getId())
                : List.of();
        FilteredList<Swimmer> filteredData = new FilteredList<>(FXCollections.observableArrayList(mySwimmers),
                p -> true);

        searchField.textProperty().addListener((obs, oldV, newV) -> {
            filteredData.setPredicate(s -> newV == null || newV.isEmpty() ||
                    s.getFullName().toLowerCase().contains(newV.toLowerCase()));
        });

        table.setItems(filteredData);
        VBox.setVgrow(table, Priority.ALWAYS);

        content.getChildren().addAll(titleLabel, controls, table);
        contentArea.getChildren().setAll(content);
    }

    private TableView<Swimmer> createInteractiveSwimmerTable() {
        TableView<Swimmer> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getStyleClass().add("interactive-table");

        TableColumn<Swimmer, String> avatarCol = new TableColumn<>("");
        avatarCol.setPrefWidth(60);
        avatarCol.setCellFactory(col -> new TableCell<Swimmer, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty)
                    setGraphic(null);
                else {
                    Swimmer s = getTableView().getItems().get(getIndex());
                    StackPane avatar = new StackPane();
                    avatar.setMinSize(36, 36);
                    avatar.setStyle("-fx-background-color: #15803d; -fx-background-radius: 18;");
                    Label initials = new Label(s.getFirstName().substring(0, 1) + s.getLastName().substring(0, 1));
                    initials.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
                    initials.setTextFill(Color.WHITE);
                    avatar.getChildren().add(initials);
                    setGraphic(avatar);
                }
            }
        });

        TableColumn<Swimmer, String> nameCol = createColumn("Name", FontAwesomeSolid.USER);
        nameCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getFullName()));

        TableColumn<Swimmer, String> catCol = createColumn("Category", FontAwesomeSolid.TAGS);
        catCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<Swimmer, String> specCol = createColumn("Specialization", FontAwesomeSolid.SWIMMER);
        specCol.setCellValueFactory(new PropertyValueFactory<>("specialization"));

        TableColumn<Swimmer, Integer> ageCol = createColumn("Age", FontAwesomeSolid.BIRTHDAY_CAKE);
        ageCol.setCellValueFactory(
                d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getAge()).asObject());
        nameCol.setPrefWidth(250);
        catCol.setPrefWidth(150);
        specCol.setPrefWidth(220);
        ageCol.setPrefWidth(100);

        table.getColumns().addAll(avatarCol, nameCol, catCol, specCol, ageCol);
        return table;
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

    private void showMySessions() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #09090b;");

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        Label titleLabel = new Label("Training Sessions");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        MFXButton addBtn = new MFXButton("Add Session");
        addBtn.setStyle(
                "-fx-background-color: #22c55e; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8 16;");
        addBtn.setOnAction(e -> showSessionDialog(null));

        header.getChildren().addAll(titleLabel, spacer, addBtn);

        VBox mapContainer = MapUtils.createTunisiaMap("Session Locations (Tunisia)");
        VBox.setVgrow(mapContainer, Priority.ALWAYS);

        SplitPane contentSplitPane = new SplitPane();
        contentSplitPane.setStyle("-fx-background-color: transparent; -fx-padding: 0; -fx-background-insets: 0;");
        contentSplitPane.setDividerPositions(0.65);

        VBox tableSection = new VBox(20);
        tableSection.setPadding(new Insets(0, 10, 0, 0));

        TableView<TrainingSession> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getStyleClass().add("interactive-table");

        TableColumn<TrainingSession, String> titleCol = createColumn("Session Title", FontAwesomeSolid.CLOCK);
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(250);

        TableColumn<TrainingSession, String> dayCol = createColumn("Day", FontAwesomeSolid.CALENDAR_DAY);
        dayCol.setCellValueFactory(
                d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getDayOfWeek().toString()));
        dayCol.setPrefWidth(150);

        TableColumn<TrainingSession, String> timeCol = createColumn("Time Window", FontAwesomeSolid.HOURGLASS_HALF);
        timeCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getTimeRange()));
        timeCol.setPrefWidth(200);

        TableColumn<TrainingSession, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setPrefWidth(160);
        actionsCol.setResizable(false);
        actionsCol.setCellFactory(col -> new TableCell<TrainingSession, Void>() {
            private final HBox actions = new HBox(8);
            private final MFXButton editBtn = new MFXButton("");
            private final MFXButton deleteBtn = new MFXButton("");
            private final MFXButton manageBtn = new MFXButton("");

            {
                actions.setAlignment(Pos.CENTER);

                FontIcon editIcon = new FontIcon(FontAwesomeSolid.PENCIL_ALT);
                editIcon.setIconSize(14);
                editIcon.setIconColor(Color.web("#22c55e"));
                editBtn.setGraphic(editIcon);
                editBtn.setStyle("-fx-background-color: #1e1e2e; -fx-background-radius: 6; -fx-padding: 8;");
                Tooltip.install(editBtn, new Tooltip("Edit Session"));

                FontIcon manageIcon = new FontIcon(FontAwesomeSolid.USERS);
                manageIcon.setIconSize(14);
                manageIcon.setIconColor(Color.web("#3b82f6"));
                manageBtn.setGraphic(manageIcon);
                manageBtn.setStyle("-fx-background-color: #1e1e2e; -fx-background-radius: 6; -fx-padding: 8;");
                Tooltip.install(manageBtn, new Tooltip("Manage Participants"));

                FontIcon deleteIcon = new FontIcon(FontAwesomeSolid.TRASH_ALT);
                deleteIcon.setIconSize(14);
                deleteIcon.setIconColor(Color.web("#ef4444"));
                deleteBtn.setGraphic(deleteIcon);
                deleteBtn.setStyle("-fx-background-color: #1e1e2e; -fx-background-radius: 6; -fx-padding: 8;");
                Tooltip.install(deleteBtn, new Tooltip("Delete Session"));

                actions.getChildren().addAll(editBtn, manageBtn, deleteBtn);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty)
                    setGraphic(null);
                else {
                    TrainingSession s = getTableView().getItems().get(getIndex());
                    editBtn.setOnAction(e -> showSessionDialog(s));
                    manageBtn.setOnAction(e -> showParticipantsDialog(s));
                    deleteBtn.setOnAction(e -> {
                        if (confirmDelete(s.getTitle())) {
                            sessionDAO.delete(s.getId());
                            showMySessions();
                        }
                    });
                    setGraphic(actions);
                }
            }
        });

        table.getColumns().addAll(titleCol, dayCol, timeCol, actionsCol);

        List<TrainingSession> sessions = currentTrainer != null ? sessionDAO.findByTrainer(currentTrainer.getId())
                : List.of();
        table.setItems(FXCollections.observableArrayList(sessions));
        VBox.setVgrow(table, Priority.ALWAYS);

        tableSection.getChildren().addAll(table);

        contentSplitPane.getItems().addAll(tableSection, mapContainer);
        content.getChildren().addAll(header, contentSplitPane);

        // Apply staggering
        AnimationUtils.createStaggeredEntrance(List.of(header, contentSplitPane), 100);
        contentArea.getChildren().setAll(content);
    }

    private void showParticipantsDialog(TrainingSession session) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Manage Participants - " + session.getTitle());
        dialog.getDialogPane().setStyle("-fx-background-color: #18181b;");
        dialog.getDialogPane().setPrefSize(600, 500);

        VBox layout = new VBox(20);
        layout.setPadding(new Insets(24));
        layout.setStyle("-fx-background-color: #18181b;");

        Label headerLabel = new Label("Enroll/Unenroll Swimmers");
        headerLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        headerLabel.setTextFill(Color.WHITE);

        TextField searchField = createDarkField("");
        searchField.setPromptText("Search swimmers...");

        TableView<Swimmer> swimmerTable = new TableView<>();
        swimmerTable.getStyleClass().add("interactive-table");
        swimmerTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Swimmer, String> nameCol = new TableColumn<>("Swimmer Name");
        nameCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getFullName()));

        TableColumn<Swimmer, Void> actionCol = new TableColumn<>("Status");
        actionCol.setCellFactory(col -> new TableCell<Swimmer, Void>() {
            private final MFXButton btn = new MFXButton();

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Swimmer s = getTableView().getItems().get(getIndex());
                    boolean enrolled = session.getSwimmerIds().contains(s.getId());

                    if (enrolled) {
                        btn.setText("Unenroll");
                        btn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-min-width: 80;");
                        btn.setOnAction(e -> {
                            if (sessionDAO.unenrollSwimmer(session.getId(), s.getId())) {
                                session.removeSwimmer(s.getId());
                                updateItem(item, empty);
                            }
                        });
                    } else {
                        btn.setText("Enroll");
                        btn.setStyle("-fx-background-color: #22c55e; -fx-text-fill: white; -fx-min-width: 80;");
                        btn.setOnAction(e -> {
                            if (sessionDAO.enrollSwimmer(session.getId(), s.getId())) {
                                session.addSwimmer(s.getId());
                                updateItem(item, empty);
                            }
                        });
                    }
                    setGraphic(btn);
                }
            }
        });

        swimmerTable.getColumns().addAll(nameCol, actionCol);

        List<Swimmer> allSwimmers = swimmerDAO.findAll();
        FilteredList<Swimmer> filteredSwimmers = new FilteredList<>(FXCollections.observableArrayList(allSwimmers),
                p -> true);

        searchField.textProperty().addListener((obs, oldV, newV) -> {
            filteredSwimmers.setPredicate(s -> newV == null || newV.isEmpty() ||
                    s.getFullName().toLowerCase().contains(newV.toLowerCase()));
        });

        swimmerTable.setItems(filteredSwimmers);
        VBox.setVgrow(swimmerTable, Priority.ALWAYS);

        layout.getChildren().addAll(headerLabel, searchField, swimmerTable);
        dialog.getDialogPane().setContent(layout);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        dialog.showAndWait();
        showMySessions(); // Refresh enrollment counts
    }

    private void showCompetitions() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #09090b;");

        VBox header = new VBox(6);
        Label titleLabel = new Label("Upcoming Competitions");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);
        header.getChildren().add(titleLabel);

        VBox mapContainer = MapUtils.createTunisiaMap("Tournament Geographic Context");
        HBox.setHgrow(mapContainer, Priority.ALWAYS);

        HBox contentRow = new HBox(20);

        VBox tableSection = new VBox(20);
        HBox.setHgrow(tableSection, Priority.ALWAYS);

        TableView<Competition> table = new TableView<>();
        table.getStyleClass().add("interactive-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Competition, String> nameCol = createColumn("Event", FontAwesomeSolid.TROPHY);
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<Competition, String> locCol = createColumn("Location", FontAwesomeSolid.MAP_MARKER_ALT);
        locCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        TableColumn<Competition, java.time.LocalDate> dateCol = createColumn("Date", FontAwesomeSolid.CALENDAR_DAY);
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        nameCol.setPrefWidth(300);
        locCol.setPrefWidth(250);
        dateCol.setPrefWidth(150);

        TableColumn<Competition, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setPrefWidth(120);
        actionsCol.setResizable(false);
        actionsCol.setCellFactory(col -> new TableCell<Competition, Void>() {
            private final MFXButton regBtn = new MFXButton("");
            {
                FontIcon regIcon = new FontIcon(FontAwesomeSolid.USER_PLUS);
                regIcon.setIconSize(14);
                regIcon.setIconColor(Color.web("#a855f7"));
                regBtn.setGraphic(regIcon);
                regBtn.setStyle("-fx-background-color: #1e1e2e; -fx-background-radius: 6; -fx-padding: 8;");
                Tooltip.install(regBtn, new Tooltip("Manage Registrations"));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty)
                    setGraphic(null);
                else {
                    Competition c = getTableView().getItems().get(getIndex());
                    regBtn.setOnAction(e -> showCompetitionRegistrationsDialog(c));
                    setGraphic(regBtn);
                }
            }
        });

        table.getColumns().addAll(nameCol, locCol, dateCol, actionsCol);
        table.setItems(FXCollections.observableArrayList(competitionDAO.findUpcoming()));
        VBox.setVgrow(table, Priority.ALWAYS);

        tableSection.getChildren().addAll(table);

        contentRow.getChildren().addAll(tableSection, mapContainer);
        content.getChildren().addAll(header, contentRow);

        // Apply staggering
        AnimationUtils.createStaggeredEntrance(List.of(header, contentRow), 100);
    }

    private void showCompetitionRegistrationsDialog(Competition competition) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Competition Registrations - " + competition.getName());
        dialog.getDialogPane().setStyle("-fx-background-color: #18181b;");
        dialog.getDialogPane().setPrefSize(600, 500);

        VBox layout = new VBox(20);
        layout.setPadding(new Insets(24));
        layout.setStyle("-fx-background-color: #18181b;");

        Label headerLabel = new Label("Register/Unregister My Swimmers");
        headerLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        headerLabel.setTextFill(Color.WHITE);

        TextField searchField = createDarkField("");
        searchField.setPromptText("Search swimmers...");

        TableView<Swimmer> swimmerTable = new TableView<>();
        swimmerTable.getStyleClass().add("interactive-table");
        swimmerTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Swimmer, String> nameCol = new TableColumn<>("Swimmer Name");
        nameCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getFullName()));

        TableColumn<Swimmer, Void> actionCol = new TableColumn<>("Status");
        actionCol.setCellFactory(col -> new TableCell<Swimmer, Void>() {
            private final MFXButton btn = new MFXButton();

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Swimmer s = getTableView().getItems().get(getIndex());
                    boolean registered = competition.getRegisteredSwimmerIds().contains(s.getId());

                    if (registered) {
                        btn.setText("Unregister");
                        btn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-min-width: 80;");
                        btn.setOnAction(e -> {
                            if (competitionDAO.unregisterSwimmer(competition.getId(), s.getId())) {
                                competition.getRegisteredSwimmerIds().remove(Integer.valueOf(s.getId()));
                                updateItem(item, empty);
                            }
                        });
                    } else {
                        btn.setText("Register");
                        btn.setStyle("-fx-background-color: #22c55e; -fx-text-fill: white; -fx-min-width: 80;");
                        btn.setOnAction(e -> {
                            if (competitionDAO.registerSwimmer(competition.getId(), s.getId())) {
                                competition.getRegisteredSwimmerIds().add(s.getId());
                                updateItem(item, empty);
                            }
                        });
                    }
                    setGraphic(btn);
                }
            }
        });

        swimmerTable.getColumns().addAll(nameCol, actionCol);

        // Only show swimmers assigned to this trainer
        List<Swimmer> mySwimmers = currentTrainer != null ? swimmerDAO.findByTrainer(currentTrainer.getId())
                : List.of();
        FilteredList<Swimmer> filteredSwimmers = new FilteredList<>(FXCollections.observableArrayList(mySwimmers),
                p -> true);

        searchField.textProperty().addListener((obs, oldV, newV) -> {
            filteredSwimmers.setPredicate(s -> newV == null || newV.isEmpty() ||
                    s.getFullName().toLowerCase().contains(newV.toLowerCase()));
        });

        swimmerTable.setItems(filteredSwimmers);
        VBox.setVgrow(swimmerTable, Priority.ALWAYS);

        layout.getChildren().addAll(headerLabel, searchField, swimmerTable);
        dialog.getDialogPane().setContent(layout);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        dialog.showAndWait();
    }

    private void showSessionDialog(TrainingSession session) {
        if (session != null) {
            // Ensure session has the latest swimmer IDs from the DB
            session.setSwimmerIds(sessionDAO.loadEnrolledSwimmersIds(session.getId()));
        }

        Dialog<TrainingSession> dialog = new Dialog<>();
        dialog.setTitle(session == null ? "Add Session" : "Edit Session");
        dialog.getDialogPane().setStyle("-fx-background-color: #18181b;");
        dialog.getDialogPane().setPrefWidth(500);

        VBox mainLayout = new VBox(20);
        mainLayout.setPadding(new Insets(20));
        mainLayout.setStyle("-fx-background-color: #18181b;");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);

        TextField titleField = createDarkField(session != null ? session.getTitle() : "");
        ComboBox<String> dayCombo = new ComboBox<>(FXCollections.observableArrayList("MONDAY", "TUESDAY", "WEDNESDAY",
                "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"));
        if (session != null && session.getDayOfWeek() != null) {
            dayCombo.setValue(session.getDayOfWeek().name());
        } else {
            dayCombo.setValue("MONDAY");
        }

        TextField startField = createDarkField(
                session != null && session.getStartTime() != null ? session.getStartTime().toString() : "09:00");
        TextField endField = createDarkField(
                session != null && session.getEndTime() != null ? session.getEndTime().toString() : "10:00");
        TextField locField = createDarkField(session != null ? session.getLocation() : "");
        TextField typeField = createDarkField(session != null ? session.getSessionType() : "GENERAL");
        TextField capField = createDarkField(session != null ? String.valueOf(session.getMaxCapacity()) : "20");

        grid.addRow(0, createLabel("Title:"), titleField);
        grid.addRow(1, createLabel("Day:"), dayCombo);
        grid.addRow(2, createLabel("Start Time:"), startField);
        grid.addRow(3, createLabel("End Time:"), endField);
        grid.addRow(4, createLabel("Location:"), locField);
        grid.addRow(5, createLabel("Session Type:"), typeField);
        grid.addRow(6, createLabel("Max Capacity:"), capField);

        // Swimmer Selection Section
        VBox swimmerSection = new VBox(10);
        HBox swimmerHeader = new HBox(10);
        swimmerHeader.setAlignment(Pos.CENTER_LEFT);

        Label swimmerLabel = createLabel("Enrolled Swimmers:");
        swimmerLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        MFXButton addNewSwimmerBtn = new MFXButton("Add New Swimmer");
        addNewSwimmerBtn.setStyle(
                "-fx-background-color: #a855f7; -fx-text-fill: white; -fx-font-size: 11; -fx-background-radius: 4;");

        swimmerHeader.getChildren().addAll(swimmerLabel, spacer, addNewSwimmerBtn);

        TextField swimmerSearch = createDarkField("");
        swimmerSearch.setPromptText("Search swimmers...");

        ListView<CheckBox> swimmerList = new ListView<>();
        swimmerList.setPrefHeight(150);
        swimmerList.setStyle("-fx-background-color: #27272a; -fx-control-inner-background: #27272a;");

        List<CheckBox> checkBoxes = new ArrayList<>();
        Runnable refreshSwimmers = () -> {
            checkBoxes.clear();
            List<Swimmer> swimmers = swimmerDAO.findAll();
            for (Swimmer sw : swimmers) {
                CheckBox cb = new CheckBox(sw.getFullName());
                cb.setUserData(sw.getId());
                cb.setTextFill(Color.WHITE);
                if (session != null && session.getSwimmerIds().contains(sw.getId())) {
                    cb.setSelected(true);
                }
                checkBoxes.add(cb);
            }
            swimmerList.setItems(FXCollections.observableArrayList(checkBoxes));
        };

        refreshSwimmers.run();

        addNewSwimmerBtn.setOnAction(e -> {
            showSwimmerDialog(null);
            refreshSwimmers.run();
        });

        swimmerSearch.textProperty().addListener((obs, oldV, newV) -> {
            List<CheckBox> filtered = checkBoxes.stream()
                    .filter(cb -> newV == null || newV.isEmpty()
                            || cb.getText().toLowerCase().contains(newV.toLowerCase()))
                    .toList();
            swimmerList.setItems(FXCollections.observableArrayList(filtered));
        });

        swimmerSection.getChildren().addAll(swimmerHeader, swimmerSearch, swimmerList);
        mainLayout.getChildren().addAll(grid, new Separator(), swimmerSection);

        dialog.getDialogPane().setContent(mainLayout);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                TrainingSession s = session != null ? session : new TrainingSession();
                s.setTitle(titleField.getText());
                s.setTrainerId(currentTrainer.getId());
                s.setDayOfWeek(DayOfWeek.valueOf(dayCombo.getValue()));
                try {
                    s.setStartTime(LocalTime.parse(startField.getText()));
                    s.setEndTime(LocalTime.parse(endField.getText()));
                } catch (Exception e) {
                }
                s.setLocation(locField.getText());
                s.setSessionType(typeField.getText());
                try {
                    s.setMaxCapacity(Integer.parseInt(capField.getText()));
                } catch (Exception e) {
                    s.setMaxCapacity(20);
                }

                // Track selected swimmer IDs
                List<Integer> selectedIds = checkBoxes.stream()
                        .filter(CheckBox::isSelected)
                        .map(cb -> (Integer) cb.getUserData())
                        .toList();
                s.setSwimmerIds(new ArrayList<>(selectedIds));

                return s;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(s -> {
            int sessionId;
            if (session == null) {
                sessionId = sessionDAO.save(s);
            } else {
                sessionId = session.getId();
                sessionDAO.update(s);
                // Clear existing enrollments for update handled by sessionDAO usually,
                // but we need to ensure the DB reflects the new list.
                // For simplicity, we'll unenroll all and re-enroll selected ones if not already
                // handled.
            }

            if (sessionId > 0) {
                // Remove all current enrollments and re-add (brute force sync for now)
                // In a production app, we'd diff the lists.
                List<Integer> existingIds = sessionDAO.loadEnrolledSwimmersIds(sessionId);
                for (Integer id : existingIds) {
                    if (!s.getSwimmerIds().contains(id)) {
                        sessionDAO.unenrollSwimmer(sessionId, id);
                    }
                }
                for (Integer id : s.getSwimmerIds()) {
                    sessionDAO.enrollSwimmer(sessionId, id);
                }
            }
            showMySessions();
        });
    }

    private TextField createDarkField(String text) {
        TextField f = new TextField(text);
        f.setStyle(
                "-fx-background-color: #27272a; -fx-text-fill: white; -fx-border-color: #3f3f46; -fx-background-radius: 6;");
        return f;
    }

    private Label createLabel(String text) {
        Label l = new Label(text);
        l.setTextFill(Color.web("#a1a1aa"));
        return l;
    }

    private void showSwimmerDialog(Swimmer swimmer) {
        Dialog<Swimmer> dialog = new Dialog<>();
        dialog.setTitle(swimmer == null ? "Register Swimmer" : "Edit Swimmer");
        dialog.getDialogPane().setStyle("-fx-background-color: #18181b;");

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setPadding(new Insets(32));

        TextField firstNameField = createDarkField(swimmer != null ? swimmer.getFirstName() : "");
        TextField lastNameField = createDarkField(swimmer != null ? swimmer.getLastName() : "");
        TextField emailField = createDarkField(swimmer != null ? swimmer.getEmail() : "");
        TextField specField = createDarkField(swimmer != null ? swimmer.getSpecialization() : "");
        DatePicker dobPicker = new DatePicker(swimmer != null ? swimmer.getDateOfBirth() : LocalDate.now());
        dobPicker.setStyle("-fx-background-color: #27272a;");

        grid.addRow(0, createLabel("First Name:"), firstNameField);
        grid.addRow(1, createLabel("Last Name:"), lastNameField);
        grid.addRow(2, createLabel("Email:"), emailField);
        grid.addRow(3, createLabel("Specialization:"), specField);
        grid.addRow(4, createLabel("Birth Date:"), dobPicker);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                Swimmer s = swimmer != null ? swimmer : new Swimmer();
                s.setFirstName(firstNameField.getText());
                s.setLastName(lastNameField.getText());
                s.setEmail(emailField.getText());
                s.setSpecialization(specField.getText());
                s.setDateOfBirth(dobPicker.getValue());
                s.setAssignedTrainerId(currentTrainer != null ? currentTrainer.getId() : 0);
                s.setRegistrationDate(LocalDate.now());
                return s;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(s -> {
            if (swimmer == null)
                swimmerDAO.save(s);
            else {
                s.setId(swimmer.getId());
                swimmerDAO.update(s);
            }
            showMySwimmers();
        });
    }

    private boolean confirmDelete(String name) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Action");
        alert.setHeaderText("Permanently delete " + name + "?");
        alert.setContentText("This action cannot be undone.");
        alert.getDialogPane().setStyle("-fx-background-color: #18181b;");
        return alert.showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }

    private void handleLogout() {
        SessionManager.getInstance().logout();
        NavigationManager.getInstance().clearCache();
        NavigationManager.getInstance().switchScene(new LoginView().getView());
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

        if (currentTrainer != null) {
            HBox header = new HBox(24);
            header.setAlignment(Pos.CENTER_LEFT);

            StackPane avatar = new StackPane();
            avatar.setMinSize(80, 80);
            avatar.setStyle(
                    "-fx-background-color: linear-gradient(135deg, #22c55e, #15803d); -fx-background-radius: 40;");
            String initial1 = (currentTrainer.getFirstName() != null && !currentTrainer.getFirstName().isEmpty())
                    ? currentTrainer.getFirstName().substring(0, 1)
                    : "?";
            String initial2 = (currentTrainer.getLastName() != null && !currentTrainer.getLastName().isEmpty())
                    ? currentTrainer.getLastName().substring(0, 1)
                    : "?";
            Label initials = new Label(initial1 + initial2);
            initials.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
            initials.setTextFill(Color.WHITE);
            avatar.getChildren().add(initials);

            VBox info = new VBox(6);
            Label name = new Label(currentTrainer.getFullName());
            name.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
            name.setTextFill(Color.WHITE);
            Label sub = new Label("Trainer - Member since "
                    + (currentTrainer.getHireDate() != null ? currentTrainer.getHireDate().toString() : "2024"));
            sub.setTextFill(Color.web("#71717a"));
            info.getChildren().addAll(name, sub);
            header.getChildren().addAll(avatar, info);

            GridPane details = new GridPane();
            details.setHgap(40);
            details.setVgap(16);
            details.setPadding(new Insets(24, 0, 0, 0));

            addDetailRow(details, 0, "Specialization", currentTrainer.getSpecialization());
            addDetailRow(details, 1, "Certification", currentTrainer.getCertification());
            addDetailRow(details, 2, "Email", currentTrainer.getEmail());
            addDetailRow(details, 3, "Phone", currentTrainer.getPhoneNumber());

            String username = "Not linked";
            if (currentTrainer.getUserId() > 0) {
                username = userDAO.findById(currentTrainer.getUserId())
                        .map(User::getUsername)
                        .orElse("Unknown");
            }
            addDetailRow(details, 4, "Username", username);

            MFXButton editBtn = new MFXButton("Edit Profile");
            editBtn.setStyle(
                    "-fx-background-color: #22c55e; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8 24;");
            editBtn.setOnAction(e -> showEditProfileDialog());

            card.getChildren().addAll(header, new Separator(), details, editBtn);
        }

        content.getChildren().addAll(titleLabel, card);
        contentArea.getChildren().setAll(content);
    }

    private void addDetailRow(GridPane grid, int row, String label, String value) {
        Label l = new Label(label);
        l.setTextFill(Color.web("#71717a"));
        l.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 14));
        Label v = new Label(value != null && !value.isEmpty() ? value : "Not specified");
        v.setTextFill(Color.WHITE);
        v.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        grid.add(l, 0, row);
        grid.add(v, 1, row);
    }

    private void showEditProfileDialog() {
        Dialog<Trainer> dialog = new Dialog<>();
        dialog.setTitle("Edit My Profile");
        dialog.getDialogPane().setStyle("-fx-background-color: #18181b;");
        dialog.getDialogPane().setPrefWidth(500);

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setPadding(new Insets(32));

        TextField firstNameField = createDarkField(currentTrainer.getFirstName());
        TextField lastNameField = createDarkField(currentTrainer.getLastName());
        TextField specField = createDarkField(currentTrainer.getSpecialization());
        TextField certField = createDarkField(currentTrainer.getCertification());
        TextField emailField = createDarkField(currentTrainer.getEmail());
        TextField phoneField = createDarkField(currentTrainer.getPhoneNumber());

        // Account fields
        User currentUserAccount = userDAO.findById(currentTrainer.getUserId()).orElse(null);
        TextField usernameField = createDarkField(currentUserAccount != null ? currentUserAccount.getUsername() : "");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Leave blank to keep current");
        passwordField.setStyle(
                "-fx-background-color: #27272a; -fx-text-fill: white; -fx-border-color: #3f3f46; -fx-border-radius: 6; -fx-background-radius: 6;");

        grid.addRow(0, createLabel("First Name:"), firstNameField);
        grid.addRow(1, createLabel("Last Name:"), lastNameField);
        grid.addRow(2, createLabel("Specialization:"), specField);
        grid.addRow(3, createLabel("Certification:"), certField);
        grid.addRow(4, createLabel("Email:"), emailField);
        grid.addRow(5, createLabel("Phone:"), phoneField);
        grid.addRow(6, new Separator(), new Separator());
        grid.addRow(7, createLabel("Username:"), usernameField);
        grid.addRow(8, createLabel("New Password:"), passwordField);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                currentTrainer.setFirstName(firstNameField.getText());
                currentTrainer.setLastName(lastNameField.getText());
                currentTrainer.setSpecialization(specField.getText());
                currentTrainer.setCertification(certField.getText());
                currentTrainer.setEmail(emailField.getText());
                currentTrainer.setPhoneNumber(phoneField.getText());

                if (currentUserAccount != null) {
                    currentUserAccount.setUsername(usernameField.getText());
                    currentUserAccount.setEmail(emailField.getText()); // Sync email
                    if (!passwordField.getText().isEmpty()) {
                        String hash = at.favre.lib.crypto.bcrypt.BCrypt.withDefaults().hashToString(12,
                                passwordField.getText().toCharArray());
                        currentUserAccount.setPasswordHash(hash);
                    }
                }

                return currentTrainer;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(t -> {
            boolean trainerUpdated = trainerDAO.update(t);
            boolean userUpdated = true;
            if (currentUserAccount != null) {
                userUpdated = userDAO.update(currentUserAccount);
                if (!passwordField.getText().isEmpty()) {
                    userDAO.updatePassword(currentUserAccount.getId(), currentUserAccount.getPasswordHash());
                }
            }

            if (trainerUpdated && userUpdated) {
                showMyProfile();
            }
        });
    }
}

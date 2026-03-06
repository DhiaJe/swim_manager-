package com.swimmanager.view;

import com.swimmanager.dao.*;
import com.swimmanager.model.*;
import com.swimmanager.util.AnimationUtils;
import com.swimmanager.util.ChartUtils;
import com.swimmanager.util.MapUtils;
import com.swimmanager.util.NavigationManager;
import com.swimmanager.util.SessionManager;
import com.swimmanager.view.components.CalendarView;
import io.github.palexdev.materialfx.controls.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import java.util.*;

/**
 * Enhanced Dark mode Admin Dashboard with interactive DataTables and
 * Search/Filter capabilities.
 */
public class AdminDashboardView {
    private final SwimmerDAO swimmerDAO;
    private final TrainerDAO trainerDAO;
    private final CompetitionDAO competitionDAO;
    private final TrainingSessionDAO sessionDAO;
    private final UserDAO userDAO;

    private BorderPane mainLayout;
    private StackPane contentArea;
    private String currentSection = "dashboard";
    private Map<String, Button> navButtons = new HashMap<>();

    public AdminDashboardView() {
        this.swimmerDAO = new SwimmerDAO();
        this.trainerDAO = new TrainerDAO();
        this.competitionDAO = new CompetitionDAO();
        this.sessionDAO = new TrainingSessionDAO();
        this.userDAO = new UserDAO();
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

        VBox header = new VBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(28, 24, 28, 24));

        HBox logoBox = new HBox(12);
        logoBox.setAlignment(Pos.CENTER_LEFT);
        FontIcon swimIcon = new FontIcon(FontAwesomeSolid.WATER);
        swimIcon.setIconSize(26);
        swimIcon.setIconColor(Color.web("#3b82f6"));
        Label title = new Label("SwimManager");
        title.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 22));
        title.setTextFill(Color.WHITE);
        logoBox.getChildren().addAll(swimIcon, title);

        Label role = new Label("Administrator");
        role.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 13));
        role.setTextFill(Color.web("#71717a"));

        header.getChildren().addAll(logoBox, role);

        VBox navItems = new VBox(6);
        navItems.setPadding(new Insets(16, 12, 16, 12));

        navItems.getChildren().addAll(
                createNavButton(FontAwesomeSolid.TACHOMETER_ALT, "Dashboard", "dashboard", true),
                createNavButton(FontAwesomeSolid.SWIMMER, "Swimmers", "swimmers", false),
                createNavButton(FontAwesomeSolid.USER_TIE, "Trainers", "trainers", false),
                createNavButton(FontAwesomeSolid.TROPHY, "Competitions", "competitions", false),
                createNavButton(FontAwesomeSolid.CALENDAR_ALT, "Schedules", "schedules", false),
                createNavButton(FontAwesomeSolid.USERS_COG, "Users", "users", false));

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
        btn.setStyle(style + (active ? "-fx-background-color: #3b82f6;" : "-fx-background-color: transparent;"));
    }

    private void showSection(String section) {
        switch (section) {
            case "dashboard" -> showDashboard();
            case "swimmers" -> showSwimmers();
            case "trainers" -> showTrainers();
            case "users" -> showUsers();
            case "competitions" -> showCompetitions();
            case "schedules" -> showSchedules();
        }
    }

    private void showUsers() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #09090b;");

        VBox titleBox = new VBox(6);
        Label titleLabel = new Label("User Management");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);
        Label subtitleLabel = new Label("Manage system accounts and access permissions");
        subtitleLabel.setTextFill(Color.web("#71717a"));
        titleBox.getChildren().addAll(titleLabel, subtitleLabel);

        // Table Controls Row
        HBox controls = new HBox(16);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.getStyleClass().add("table-controls");

        StackPane searchBox = new StackPane();
        TextField searchField = new TextField();
        searchField.setPromptText("Search by username or email...");
        searchField.setPrefWidth(350);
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

        MFXButton addBtn = new MFXButton("Create User");
        addBtn.setStyle(
                "-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8 16;");
        addBtn.setOnAction(e -> showUserDialog(null));

        controls.getChildren().addAll(searchBox, spacer, addBtn);

        TableView<User> table = createInteractiveUserTable();

        content.getChildren().addAll(titleBox, controls, table);
        contentArea.getChildren().setAll(content);
        AnimationUtils.createStaggeredEntrance(List.of(titleBox, controls, table), 100);
    }

    private void showDashboard() {
        VBox dashboard = new VBox(28);
        dashboard.setPadding(new Insets(32));
        dashboard.setStyle("-fx-background-color: #09090b;");

        VBox header = new VBox(6);
        Label titleLabel = new Label("Dashboard");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 32));
        titleLabel.setTextFill(Color.WHITE);
        Label subtitleLabel = new Label("Welcome back, " + SessionManager.getInstance().getCurrentUser().getUsername());
        subtitleLabel.setFont(Font.font("Segoe UI", 15));
        subtitleLabel.setTextFill(Color.web("#71717a"));
        header.getChildren().addAll(titleLabel, subtitleLabel);

        HBox statsRow = new HBox(20);
        statsRow.getChildren().addAll(
                createStatCard("Swimmers", swimmerDAO.count(true), FontAwesomeSolid.SWIMMER, "#3b82f6", "#1e3a8a"),
                createStatCard("Trainers", trainerDAO.count(), FontAwesomeSolid.USER_TIE, "#22d3ee", "#164e63"),
                createStatCard("Users", userDAO.count(), FontAwesomeSolid.USER_SHIELD, "#a855f7", "#581c87"),
                createStatCard("Events", competitionDAO.countUpcoming(), FontAwesomeSolid.TROPHY, "#22c55e", "#14532d"),
                createStatCard("Sessions", sessionDAO.count(), FontAwesomeSolid.CALENDAR_CHECK, "#f59e0b", "#78350f"));

        HBox chartsRow = new HBox(20);
        chartsRow.getChildren().addAll(createCategoryChart(), createSessionsChart(), createClubGoalsRadial());

        HBox advancedChartsRow = new HBox(20);
        advancedChartsRow.getChildren().addAll(createPerformanceScatter(), createClubPerformanceRadar());

        VBox registrationTrends = createAdvancedGrowthChart();
        VBox.setVgrow(registrationTrends, Priority.ALWAYS);

        VBox peakActivityBox = createActivityHeatmap();
        VBox.setVgrow(peakActivityBox, Priority.ALWAYS);

        HBox bottomRow = new HBox(20);
        bottomRow.getChildren().addAll(createCalendarCard(), createRecentSwimmers());

        dashboard.getChildren().addAll(header, statsRow, chartsRow, advancedChartsRow, registrationTrends,
                peakActivityBox, bottomRow);

        // Apply Premium Staggered Entrance (GSAP style)
        AnimationUtils.createStaggeredEntrance(
                List.of(header, statsRow, chartsRow, advancedChartsRow, registrationTrends, peakActivityBox, bottomRow),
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

    private VBox createCategoryChart() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(24));
        container.setStyle("-fx-background-color: #18181b; -fx-background-radius: 16; " +
                "-fx-border-color: #27272a; -fx-border-radius: 16;");
        container.setPrefWidth(450);
        HBox.setHgrow(container, Priority.ALWAYS);

        Label title = new Label("Swimmers by Category");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.WHITE);

        Map<String, Integer> data = new LinkedHashMap<>();
        swimmerDAO.findAll(true).forEach(s -> {
            String cat = s.getCategory() != null ? s.getCategory() : "Other";
            data.merge(cat, 1, Integer::sum);
        });

        PieChart chart = ChartUtils.createInteractivePieChart("", data);
        chart.setPrefHeight(280);
        chart.setStyle("-fx-background-color: transparent;");

        container.getChildren().addAll(title, chart);
        return container;
    }

    private VBox createPerformanceScatter() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(24));
        container.setStyle(
                "-fx-background-color: #18181b; -fx-background-radius: 16; -fx-border-color: #27272a; -fx-border-radius: 16;");
        container.setPrefWidth(550);
        HBox.setHgrow(container, Priority.ALWAYS);

        Label title = new Label("Score vs Attendance");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.WHITE);

        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName("Swimmers");
        series.getData().add(new XYChart.Data<>(10, 65));
        series.getData().add(new XYChart.Data<>(40, 85));
        series.getData().add(new XYChart.Data<>(80, 98));

        ScatterChart<Number, Number> chart = ChartUtils.createInteractiveScatterChart("", "Attendance %", "Score",
                java.util.Collections.singletonList(series));
        chart.setPrefHeight(300);
        container.getChildren().addAll(title, chart);
        return container;
    }

    private VBox createClubPerformanceRadar() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(24));
        container.setStyle(
                "-fx-background-color: #18181b; -fx-background-radius: 16; -fx-border-color: #27272a; -fx-border-radius: 16;");
        container.setPrefWidth(450);
        HBox.setHgrow(container, Priority.ALWAYS);

        Map<String, Double> metrics = new LinkedHashMap<>();
        metrics.put("Speed", 82.0);
        metrics.put("Power", 75.0);
        metrics.put("Endurance", 68.0);
        metrics.put("Focus", 90.0);
        metrics.put("Skills", 85.0);

        Parent radar = ChartUtils.createRadarChart("Avg. Metrics", metrics);
        container.getChildren().add(radar);
        return container;
    }

    private VBox createSessionsChart() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(24));
        container.setStyle("-fx-background-color: #18181b; -fx-background-radius: 16; " +
                "-fx-border-color: #27272a; -fx-border-radius: 16;");
        container.setPrefWidth(450);
        HBox.setHgrow(container, Priority.ALWAYS);

        Label title = new Label("Sessions per Day");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.WHITE);

        Map<String, Integer> data = new LinkedHashMap<>();
        String[] days = { "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun" };
        java.time.DayOfWeek[] dayEnums = java.time.DayOfWeek.values();
        for (int i = 0; i < days.length; i++) {
            data.put(days[i], (int) sessionDAO.findByDay(dayEnums[i]).size());
        }

        BarChart<String, Number> chart = ChartUtils.createInteractiveBarChart("", "", "", data);
        chart.setPrefHeight(280);
        chart.setStyle("-fx-background-color: transparent;");

        container.getChildren().addAll(title, chart);
        return container;
    }

    private VBox createClubGoalsRadial() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(24));
        container.setStyle("-fx-background-color: #18181b; -fx-background-radius: 16; " +
                "-fx-border-color: #27272a; -fx-border-radius: 16;");
        container.setPrefWidth(350);
        HBox.setHgrow(container, Priority.ALWAYS);

        Map<String, Double> data = new LinkedHashMap<>();
        data.put("Registration Goal", 85.0);
        data.put("Attendance Goal", 92.0);
        data.put("Event Revenue", 65.0);

        Parent radialChart = ChartUtils.createRadialBarChart("Monthly Club Targets", data);
        container.getChildren().add(radialChart);
        return container;
    }

    private VBox createAdvancedGrowthChart() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(24));
        container.setStyle("-fx-background-color: #18181b; -fx-background-radius: 16; " +
                "-fx-border-color: #27272a; -fx-border-radius: 16;");
        HBox.setHgrow(container, Priority.ALWAYS);

        Label title = new Label("Advanced Growth Analysis (By Category)");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.WHITE);

        Map<String, List<Integer>> data = new LinkedHashMap<>();
        data.put("Juniors", List.of(10, 15, 12, 20, 18, 25, 22, 30, 28, 35, 32, 40));
        data.put("Seniors", List.of(20, 22, 25, 28, 30, 35, 33, 40, 38, 45, 42, 50));
        data.put("Elite", List.of(5, 7, 6, 10, 8, 12, 11, 15, 14, 18, 17, 20));

        StackedAreaChart<String, Number> chart = ChartUtils.createInteractiveStackedAreaChart("", "Timeline",
                "Swimmers", data);
        chart.setPrefHeight(350);
        chart.setStyle("-fx-background-color: transparent;");

        container.getChildren().addAll(title, chart);
        return container;
    }

    private VBox createCalendarCard() {
        CalendarView calendar = new CalendarView();
        calendar.setPrefWidth(350);
        calendar.setStyle("-fx-background-color: #18181b; -fx-border-color: #27272a;");
        return calendar;
    }

    private VBox createRecentSwimmers() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(24));
        container.setStyle("-fx-background-color: #18181b; -fx-background-radius: 16; " +
                "-fx-border-color: #27272a; -fx-border-radius: 16;");
        HBox.setHgrow(container, Priority.ALWAYS);

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Recent Swimmers");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.WHITE);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button viewAll = new Button("View All");
        viewAll.setStyle("-fx-background-color: transparent; -fx-text-fill: #3b82f6; " +
                "-fx-font-weight: bold; -fx-cursor: hand;");
        viewAll.setOnAction(e -> showSwimmers());
        header.getChildren().addAll(title, spacer, viewAll);

        VBox swimmersList = new VBox(12);
        List<Swimmer> swimmers = swimmerDAO.findAll(true);
        for (int i = 0; i < Math.min(5, swimmers.size()); i++) {
            swimmersList.getChildren().add(createSwimmerRow(swimmers.get(i)));
        }

        container.getChildren().addAll(header, swimmersList);
        return container;
    }

    private HBox createSwimmerRow(Swimmer swimmer) {
        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14));
        row.setStyle("-fx-background-color: #27272a; -fx-background-radius: 10;");

        StackPane avatar = new StackPane();
        avatar.setMinSize(42, 42);
        avatar.setStyle("-fx-background-color: linear-gradient(135deg, #3b82f6, #1d4ed8); -fx-background-radius: 21;");
        String initials = swimmer.getFirstName().substring(0, 1) + swimmer.getLastName().substring(0, 1);
        Label initialsLabel = new Label(initials);
        initialsLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        initialsLabel.setTextFill(Color.WHITE);
        avatar.getChildren().add(initialsLabel);

        VBox info = new VBox(3);
        Label name = new Label(swimmer.getFullName());
        name.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        name.setTextFill(Color.WHITE);
        Label category = new Label(swimmer.getCategory() != null ? swimmer.getCategory() : "No category");
        category.setFont(Font.font("Segoe UI", 12));
        category.setTextFill(Color.web("#71717a"));
        info.getChildren().addAll(name, category);
        HBox.setHgrow(info, Priority.ALWAYS);

        row.getChildren().addAll(avatar, info);
        return row;
    }

    private void showSwimmers() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #09090b;");

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(6);
        Label titleLabel = new Label("Swimmers List");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);
        Label subtitleLabel = new Label("Comprehensive directory of all club members");
        subtitleLabel.setTextFill(Color.web("#71717a"));
        titleBox.getChildren().addAll(titleLabel, subtitleLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        MFXButton addBtn = new MFXButton("Register Swimmer");
        FontIcon addIcon = new FontIcon(FontAwesomeSolid.PLUS);
        addIcon.setIconSize(14);
        addBtn.setGraphic(addIcon);
        addBtn.setStyle(
                "-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 20;");
        addBtn.setOnAction(e -> showSwimmerDialog(null));
        header.getChildren().addAll(titleBox, spacer, addBtn);

        // Table Controls Row
        HBox controls = new HBox(16);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.getStyleClass().add("table-controls");

        StackPane searchBox = new StackPane();
        TextField searchField = new TextField();
        searchField.setPromptText("Search by name or specialization...");
        searchField.setPrefWidth(350);
        searchField.getStyleClass().add("search-field");
        searchField.setStyle("-fx-padding: 0 0 0 35;"); // Prevent overlap with icon

        FontIcon searchIcon = new FontIcon(FontAwesomeSolid.SEARCH);
        searchIcon.setIconSize(14);
        searchIcon.setIconColor(Color.web("#71717a"));
        StackPane.setAlignment(searchIcon, Pos.CENTER_LEFT);
        StackPane.setMargin(searchIcon, new Insets(0, 0, 0, 12));

        searchBox.getChildren().addAll(searchField, searchIcon);

        ComboBox<String> categoryFilter = new ComboBox<>(
                FXCollections.observableArrayList("All Categories", "Junior", "Senior", "Masters"));
        categoryFilter.setValue("All Categories");
        categoryFilter.setStyle(
                "-fx-background-color: #18181b; -fx-border-color: #27272a; -fx-border-radius: 8; -fx-text-fill: white; -fx-padding: 6;");

        Region ctrlSpacer = new Region();
        HBox.setHgrow(ctrlSpacer, Priority.ALWAYS);

        MenuButton columnsFilter = new MenuButton("Columns");
        columnsFilter.setStyle(
                "-fx-background-color: #18181b; -fx-border-color: #27272a; -fx-text-fill: white; -fx-background-radius: 8; -fx-border-radius: 8;");
        columnsFilter.getStyleClass().add("pagination-button");

        controls.getChildren().addAll(searchBox, categoryFilter, ctrlSpacer, columnsFilter);

        TableView<Swimmer> table = createInteractiveSwimmerTable();
        ObservableList<Swimmer> masterList = FXCollections.observableArrayList(swimmerDAO.findAll(true));
        FilteredList<Swimmer> filteredData = new FilteredList<>(masterList, p -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateFilter(filteredData, newValue, categoryFilter.getValue());
        });

        categoryFilter.valueProperty().addListener((observable, oldValue, newValue) -> {
            updateFilter(filteredData, searchField.getText(), newValue);
        });

        table.setItems(filteredData);
        VBox.setVgrow(table, Priority.ALWAYS);

        HBox footer = createTableFooter(table, masterList);

        content.getChildren().addAll(header, controls, table, footer);
        contentArea.getChildren().setAll(content);
    }

    private void updateFilter(FilteredList<Swimmer> filteredData, String searchText, String category) {
        filteredData.setPredicate(s -> {
            boolean matchesSearch = searchText == null || searchText.isEmpty() ||
                    s.getFullName().toLowerCase().contains(searchText.toLowerCase()) ||
                    (s.getSpecialization() != null
                            && s.getSpecialization().toLowerCase().contains(searchText.toLowerCase()));

            boolean matchesCategory = category == null || category.equals("All Categories") ||
                    (s.getCategory() != null && s.getCategory().equals(category));

            return matchesSearch && matchesCategory;
        });
    }

    private TableView<Swimmer> createInteractiveSwimmerTable() {
        TableView<Swimmer> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getStyleClass().add("interactive-table");
        table.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        // Checkbox Column
        TableColumn<Swimmer, Boolean> checkCol = new TableColumn<>("");
        checkCol.setPrefWidth(40);
        checkCol.setResizable(false);
        checkCol.setCellFactory(col -> new TableCell<Swimmer, Boolean>() {
            private final MFXCheckbox checkbox = new MFXCheckbox();
            {
                checkbox.setOnAction(e -> {
                    if (checkbox.isSelected())
                        table.getSelectionModel().select(getIndex());
                    else
                        table.getSelectionModel().clearSelection(getIndex());
                });
            }

            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty)
                    setGraphic(null);
                else {
                    checkbox.setSelected(table.getSelectionModel().isSelected(getIndex()));
                    setGraphic(checkbox);
                }
            }
        });

        TableColumn<Swimmer, String> avatarCol = new TableColumn<>("");
        avatarCol.setPrefWidth(60);
        avatarCol.setResizable(false);
        avatarCol.setCellFactory(col -> new TableCell<Swimmer, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    Swimmer s = (Swimmer) getTableRow().getItem();
                    StackPane avatar = new StackPane();
                    avatar.setMinSize(36, 36);

                    String gender = s.getGender() != null ? s.getGender() : "Other";
                    String color = gender.equalsIgnoreCase("Male") ? "#1e3a8a"
                            : gender.equalsIgnoreCase("Female") ? "#701a75" : "#3f3f46";

                    avatar.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 18;");

                    String fName = s.getFirstName() != null && !s.getFirstName().isEmpty()
                            ? s.getFirstName().substring(0, 1)
                            : "?";
                    String lName = s.getLastName() != null && !s.getLastName().isEmpty()
                            ? s.getLastName().substring(0, 1)
                            : "?";

                    Label initials = new Label(fName + lName);
                    initials.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
                    initials.setTextFill(Color.WHITE);
                    avatar.getChildren().add(initials);
                    setGraphic(avatar);
                }
            }
        });

        TableColumn<Swimmer, String> nameCol = createColumn("Name", FontAwesomeSolid.USER);
        nameCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getFullName()));

        TableColumn<Swimmer, String> genderCol = createColumn("Gender", FontAwesomeSolid.VENUS_MARS);
        genderCol.setCellValueFactory(new PropertyValueFactory<>("gender"));

        TableColumn<Swimmer, String> categoryCol = createColumn("Category", FontAwesomeSolid.TAGS);
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<Swimmer, String> specCol = createColumn("Specialization", FontAwesomeSolid.SWIMMER);
        specCol.setCellValueFactory(new PropertyValueFactory<>("specialization"));
        specCol.setPrefWidth(220);

        TableColumn<Swimmer, Integer> ageCol = createColumn("Age", FontAwesomeSolid.BIRTHDAY_CAKE);
        ageCol.setCellValueFactory(
                d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getAge()).asObject());
        ageCol.setPrefWidth(120);

        TableColumn<Swimmer, String> phoneCol = createColumn("Phone", FontAwesomeSolid.PHONE);
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        phoneCol.setPrefWidth(150);

        TableColumn<Swimmer, Boolean> statusCol = createColumn("Status", FontAwesomeSolid.INFO_CIRCLE);
        statusCol.setCellValueFactory(new PropertyValueFactory<>("active"));
        statusCol.setCellFactory(col -> new TableCell<Swimmer, Boolean>() {
            @Override
            protected void updateItem(Boolean active, boolean empty) {
                super.updateItem(active, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    boolean isActive = active != null && active;
                    Label statusLabel = new Label(isActive ? "ACTIVE" : "INACTIVE");
                    statusLabel.setStyle(isActive
                            ? "-fx-background-color: #064e3b; -fx-text-fill: #10b981; -fx-padding: 4 10; -fx-background-radius: 12; -fx-font-weight: bold; -fx-font-size: 11;"
                            : "-fx-background-color: #450a0a; -fx-text-fill: #fca5a5; -fx-padding: 4 10; -fx-background-radius: 12; -fx-font-weight: bold; -fx-font-size: 11;");
                    setGraphic(statusLabel);
                }
            }
        });
        statusCol.setPrefWidth(120);

        TableColumn<Swimmer, Void> actionsCol = new TableColumn<>("");
        actionsCol.setPrefWidth(80);
        actionsCol.setResizable(false);
        actionsCol.setCellFactory(col -> new TableCell<Swimmer, Void>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    Swimmer s = (Swimmer) getTableRow().getItem();
                    setGraphic(createActionMenu(s,
                            () -> showSwimmerDialog(s),
                            () -> {
                                if (confirmDelete(s.getFullName())) {
                                    swimmerDAO.delete(s.getId());
                                    showSwimmers();
                                }
                            }));
                }
            }
        });

        table.getColumns().addAll(checkCol, avatarCol, nameCol, genderCol, phoneCol, categoryCol, specCol, ageCol,
                statusCol, actionsCol);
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

    private void showTrainers() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #09090b;");

        VBox titleBox = new VBox(6);
        Label titleLabel = new Label("Trainers Directory");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);
        Label subtitleLabel = new Label("Manage coaching staff and their specializations");
        subtitleLabel.setTextFill(Color.web("#71717a"));
        titleBox.getChildren().addAll(titleLabel, subtitleLabel);

        // Table Controls Row
        HBox controls = new HBox(16);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.getStyleClass().add("table-controls");

        StackPane searchBox = new StackPane();
        TextField searchField = new TextField();
        searchField.setPromptText("Search by name...");
        searchField.setPrefWidth(350);
        searchField.getStyleClass().add("search-field");
        searchField.setStyle("-fx-padding: 0 0 0 35;"); // Prevent overlap with icon

        FontIcon searchIcon = new FontIcon(FontAwesomeSolid.SEARCH);
        searchIcon.setIconSize(14);
        searchIcon.setIconColor(Color.web("#71717a"));
        StackPane.setAlignment(searchIcon, Pos.CENTER_LEFT);
        StackPane.setMargin(searchIcon, new Insets(0, 0, 0, 12));
        searchBox.getChildren().addAll(searchField, searchIcon);

        ComboBox<String> specFilter = new ComboBox<>(
                FXCollections.observableArrayList("All Specializations", "Head Coach", "Junior Coach",
                        "Fitness Specialist"));
        specFilter.setValue("All Specializations");
        specFilter.setStyle(
                "-fx-background-color: #18181b; -fx-border-color: #27272a; -fx-border-radius: 8; -fx-text-fill: white; -fx-padding: 6;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        MFXButton addBtn = new MFXButton("Register Trainer");
        addBtn.setStyle(
                "-fx-background-color: #0d9488; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8 16;");
        addBtn.setOnAction(e -> showTrainerDialog(null));

        controls.getChildren().addAll(searchBox, specFilter, spacer, addBtn);

        TableView<Trainer> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getStyleClass().add("zinc-table"); // Using the new zinc-table style
        table.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        ObservableList<Trainer> masterList = FXCollections.observableArrayList(trainerDAO.findAll());
        FilteredList<Trainer> filteredData = new FilteredList<>(masterList, p -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateTrainerFilter(filteredData, newValue, specFilter.getValue());
        });

        specFilter.valueProperty().addListener((observable, oldValue, newValue) -> {
            updateTrainerFilter(filteredData, searchField.getText(), newValue);
        });

        // Checkbox Column
        TableColumn<Trainer, Boolean> checkCol = new TableColumn<>("");
        checkCol.setPrefWidth(40);
        checkCol.setResizable(false);
        checkCol.setCellFactory(col -> new TableCell<Trainer, Boolean>() {
            private final MFXCheckbox checkbox = new MFXCheckbox();
            {
                checkbox.setOnAction(e -> {
                    if (checkbox.isSelected())
                        table.getSelectionModel().select(getIndex());
                    else
                        table.getSelectionModel().clearSelection(getIndex());
                });
            }

            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty)
                    setGraphic(null);
                else {
                    checkbox.setSelected(table.getSelectionModel().isSelected(getIndex()));
                    setGraphic(checkbox);
                }
            }
        });

        TableColumn<Trainer, String> avatarCol = new TableColumn<>("");
        avatarCol.setPrefWidth(60);
        avatarCol.setResizable(false);
        avatarCol.setCellFactory(col -> new TableCell<Trainer, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty)
                    setGraphic(null);
                else {
                    Trainer t = getTableView().getItems().get(getIndex());
                    StackPane avatar = new StackPane();
                    avatar.setMinSize(36, 36);
                    avatar.setStyle("-fx-background-color: #0d9488; -fx-background-radius: 18;");
                    Label initials = new Label(t.getFirstName().substring(0, 1) + t.getLastName().substring(0, 1));
                    initials.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
                    initials.setTextFill(Color.WHITE);
                    avatar.getChildren().add(initials);
                    setGraphic(avatar);
                }
            }
        });

        TableColumn<Trainer, String> nameCol = createColumn("Name", FontAwesomeSolid.USER_TIE);
        nameCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getFullName()));

        TableColumn<Trainer, String> specCol = createColumn("Specialization", FontAwesomeSolid.AWARD);
        specCol.setCellValueFactory(new PropertyValueFactory<>("specialization"));
        specCol.setPrefWidth(220);

        TableColumn<Trainer, String> emailCol = createColumn("Email", FontAwesomeSolid.ENVELOPE);
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(300);

        TableColumn<Trainer, Void> actionsCol = new TableColumn<>("");
        actionsCol.setPrefWidth(60);
        actionsCol.setResizable(false);
        actionsCol.setCellFactory(col -> new TableCell<Trainer, Void>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty)
                    setGraphic(null);
                else {
                    Trainer t = getTableView().getItems().get(getIndex());
                    setGraphic(createActionMenu(t,
                            () -> showTrainerDialog(t),
                            () -> {
                                if (confirmDelete(t.getFullName())) {
                                    trainerDAO.delete(t.getId());
                                    showTrainers();
                                }
                            }));
                }
            }
        });

        table.getColumns().addAll(checkCol, avatarCol, nameCol, specCol, emailCol, actionsCol);
        table.setItems(filteredData);

        VBox.setVgrow(table, Priority.ALWAYS);
        HBox footer = createTableFooter(table, masterList);

        content.getChildren().addAll(titleBox, controls, table, footer);
        contentArea.getChildren().setAll(content);
    }

    private void updateTrainerFilter(FilteredList<Trainer> filteredData, String searchText, String specialization) {
        filteredData.setPredicate(t -> {
            boolean matchesSearch = searchText == null || searchText.isEmpty() ||
                    t.getFullName().toLowerCase().contains(searchText.toLowerCase());

            boolean matchesSpec = specialization == null || specialization.equals("All Specializations") ||
                    (t.getSpecialization() != null && t.getSpecialization().equals(specialization));

            return matchesSearch && matchesSpec;
        });
    }

    private void showCompetitions() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #09090b;");

        VBox headerRow = new VBox(6);
        Label titleLabel = new Label("Competition Events");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);
        Label subtitleLabel = new Label("Schedule and manage upcoming swimming tournaments");
        subtitleLabel.setTextFill(Color.web("#71717a"));
        headerRow.getChildren().addAll(titleLabel, subtitleLabel);

        VBox mapContainer = MapUtils.createTunisiaMap("Event Geographic Context (Tunisia)");
        HBox.setHgrow(mapContainer, Priority.ALWAYS);

        HBox contentRow = new HBox(20);
        contentRow.setAlignment(Pos.TOP_LEFT);

        VBox tableSection = new VBox(20);
        HBox.setHgrow(tableSection, Priority.ALWAYS);

        // Table Controls Row
        HBox controls = new HBox(16);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.getStyleClass().add("table-controls");

        StackPane searchBox = new StackPane();
        TextField searchField = new TextField();
        searchField.setPromptText("Search by event name or location...");
        searchField.setPrefWidth(350);
        searchField.getStyleClass().add("search-field");
        searchField.setStyle("-fx-padding: 0 0 0 35;"); // Prevent overlap with icon

        FontIcon searchIcon = new FontIcon(FontAwesomeSolid.SEARCH);
        searchIcon.setIconSize(14);
        searchIcon.setIconColor(Color.web("#71717a"));
        StackPane.setAlignment(searchIcon, Pos.CENTER_LEFT);
        StackPane.setMargin(searchIcon, new Insets(0, 0, 0, 12));
        searchBox.getChildren().addAll(searchField, searchIcon);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        MFXButton addBtn = new MFXButton("Add Competition");
        addBtn.setStyle(
                "-fx-background-color: #a855f7; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8 16;");
        addBtn.setOnAction(e -> showCompetitionDialog(null));

        controls.getChildren().addAll(searchBox, spacer, addBtn);

        TableView<Competition> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getStyleClass().add("zinc-table");
        table.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        ObservableList<Competition> masterList = FXCollections.observableArrayList(competitionDAO.findAll());
        FilteredList<Competition> filteredData = new FilteredList<>(masterList, p -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(c -> {
                if (newValue == null || newValue.isEmpty())
                    return true;
                String lower = newValue.toLowerCase();
                return c.getName().toLowerCase().contains(lower) ||
                        c.getLocation().toLowerCase().contains(lower);
            });
        });

        // Checkbox Column
        TableColumn<Competition, Boolean> checkCol = new TableColumn<>("");
        checkCol.setPrefWidth(40);
        checkCol.setResizable(false);
        checkCol.setCellFactory(col -> new TableCell<Competition, Boolean>() {
            private final MFXCheckbox checkbox = new MFXCheckbox();
            {
                checkbox.setOnAction(e -> {
                    if (checkbox.isSelected())
                        table.getSelectionModel().select(getIndex());
                    else
                        table.getSelectionModel().clearSelection(getIndex());
                });
            }

            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty)
                    setGraphic(null);
                else {
                    checkbox.setSelected(table.getSelectionModel().isSelected(getIndex()));
                    setGraphic(checkbox);
                }
            }
        });

        TableColumn<Competition, String> nameCol = createColumn("Event Name", FontAwesomeSolid.TROPHY);
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(250);

        TableColumn<Competition, String> locCol = createColumn("Location", FontAwesomeSolid.MAP_MARKER_ALT);
        locCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        locCol.setPrefWidth(220);

        TableColumn<Competition, LocalDate> dateCol = createColumn("Date", FontAwesomeSolid.CALENDAR_DAY);
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setPrefWidth(150);

        TableColumn<Competition, Void> actionsCol = new TableColumn<>("");
        actionsCol.setPrefWidth(80);
        actionsCol.setResizable(false);
        actionsCol.setCellFactory(col -> new TableCell<Competition, Void>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty)
                    setGraphic(null);
                else {
                    Competition c = getTableView().getItems().get(getIndex());
                    setGraphic(createActionMenu(c,
                            () -> showCompetitionDialog(c),
                            () -> {
                                if (confirmDelete(c.getName())) {
                                    competitionDAO.delete(c.getId());
                                    showCompetitions();
                                }
                            }));
                }
            }
        });

        table.getColumns().addAll(checkCol, nameCol, locCol, dateCol, actionsCol);
        table.setItems(filteredData);

        VBox.setVgrow(table, Priority.ALWAYS);
        HBox footer = createTableFooter(table, masterList);
        tableSection.getChildren().addAll(controls, table, footer);

        contentRow.getChildren().addAll(tableSection, mapContainer);
        content.getChildren().addAll(headerRow, contentRow);

        // Apply staggered entrance
        AnimationUtils.createStaggeredEntrance(List.of(headerRow, contentRow), 100);

        contentArea.getChildren().setAll(content);
    }

    private void showSchedules() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #09090b;");

        VBox headerRow = new VBox(6);
        Label titleLabel = new Label("Training Sessions");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);
        Label subtitleLabel = new Label("Weekly training schedule and session management");
        subtitleLabel.setTextFill(Color.web("#71717a"));
        headerRow.getChildren().addAll(titleLabel, subtitleLabel);

        VBox mapContainer = MapUtils.createTunisiaMap("Club Locations & Facilities");
        VBox.setVgrow(mapContainer, Priority.ALWAYS);

        SplitPane contentSplitPane = new SplitPane();
        contentSplitPane.setStyle("-fx-background-color: transparent; -fx-padding: 0; -fx-background-insets: 0;");
        contentSplitPane.setDividerPositions(0.65);

        VBox tableSection = new VBox(20);
        tableSection.setPadding(new Insets(0, 10, 0, 0));

        // Table Controls Row
        HBox controls = new HBox(16);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.getStyleClass().add("table-controls");

        StackPane searchBox = new StackPane();
        TextField searchField = new TextField();
        searchField.setPromptText("Search by session title...");
        searchField.setPrefWidth(350);
        searchField.getStyleClass().add("search-field");
        searchField.setStyle("-fx-padding: 0 0 0 35;"); // Prevent overlap with icon

        FontIcon searchIcon = new FontIcon(FontAwesomeSolid.SEARCH);
        searchIcon.setIconSize(14);
        searchIcon.setIconColor(Color.web("#71717a"));
        StackPane.setAlignment(searchIcon, Pos.CENTER_LEFT);
        StackPane.setMargin(searchIcon, new Insets(0, 0, 0, 12));
        searchBox.getChildren().addAll(searchField, searchIcon);

        ComboBox<String> dayFilter = new ComboBox<>(FXCollections.observableArrayList("All Days", "MONDAY", "TUESDAY",
                "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"));
        dayFilter.setValue("All Days");
        dayFilter.setStyle(
                "-fx-background-color: #18181b; -fx-border-color: #27272a; -fx-border-radius: 8; -fx-text-fill: white; -fx-padding: 6;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        MFXButton addBtn = new MFXButton("Add Session");
        addBtn.setStyle(
                "-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8 16;");
        addBtn.setOnAction(e -> showSessionDialog(null));

        controls.getChildren().addAll(searchBox, dayFilter, spacer, addBtn);

        TableView<TrainingSession> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getStyleClass().add("zinc-table");
        table.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        ObservableList<TrainingSession> masterList = FXCollections.observableArrayList(sessionDAO.findAll());
        FilteredList<TrainingSession> filteredData = new FilteredList<>(masterList, p -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateScheduleFilter(filteredData, newValue, dayFilter.getValue());
        });

        dayFilter.valueProperty().addListener((observable, oldValue, newValue) -> {
            updateScheduleFilter(filteredData, searchField.getText(), newValue);
        });

        // Checkbox Column
        TableColumn<TrainingSession, Boolean> checkCol = new TableColumn<>("");
        checkCol.setPrefWidth(40);
        checkCol.setResizable(false);
        checkCol.setCellFactory(col -> new TableCell<TrainingSession, Boolean>() {
            private final MFXCheckbox checkbox = new MFXCheckbox();
            {
                checkbox.setOnAction(e -> {
                    if (checkbox.isSelected())
                        table.getSelectionModel().select(getIndex());
                    else
                        table.getSelectionModel().clearSelection(getIndex());
                });
            }

            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty)
                    setGraphic(null);
                else {
                    checkbox.setSelected(table.getSelectionModel().isSelected(getIndex()));
                    setGraphic(checkbox);
                }
            }
        });

        TableColumn<TrainingSession, String> titleCol = createColumn("Session", FontAwesomeSolid.CLOCK);
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(250);

        TableColumn<TrainingSession, String> dayCol = createColumn("Weekly Day", FontAwesomeSolid.CALENDAR_WEEK);
        dayCol.setCellValueFactory(
                d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getDayOfWeek().toString()));
        dayCol.setPrefWidth(180);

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
                editIcon.setIconColor(Color.web("#3b82f6"));
                editBtn.setGraphic(editIcon);
                editBtn.setStyle("-fx-background-color: #1e1e2e; -fx-background-radius: 6; -fx-padding: 8;");
                Tooltip.install(editBtn, new Tooltip("Edit Session"));

                FontIcon manageIcon = new FontIcon(FontAwesomeSolid.USERS);
                manageIcon.setIconSize(14);
                manageIcon.setIconColor(Color.web("#a855f7"));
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
                            showSchedules();
                        }
                    });
                    setGraphic(actions);
                }
            }
        });

        table.getColumns().addAll(checkCol, titleCol, dayCol, timeCol, actionsCol);
        table.setItems(filteredData);

        VBox.setVgrow(table, Priority.ALWAYS);
        HBox footer = createTableFooter(table, masterList);

        tableSection.getChildren().addAll(controls, table, footer);

        contentSplitPane.getItems().addAll(tableSection, mapContainer);
        content.getChildren().addAll(headerRow, contentSplitPane);

        // Apply staggered entrance
        AnimationUtils.createStaggeredEntrance(List.of(headerRow, contentSplitPane), 100);

        contentArea.getChildren().setAll(content);
    }

    private void updateScheduleFilter(FilteredList<TrainingSession> filteredData, String searchText, String day) {
        filteredData.setPredicate(s -> {
            boolean matchesSearch = searchText == null || searchText.isEmpty() ||
                    s.getTitle().toLowerCase().contains(searchText.toLowerCase());

            boolean matchesDay = day == null || day.equals("All Days") ||
                    s.getDayOfWeek().toString().equals(day);

            return matchesSearch && matchesDay;
        });
    }

    private void showSwimmerDialog(Swimmer swimmer) {
        Dialog<Swimmer> dialog = new Dialog<>();
        dialog.setTitle(swimmer == null ? "Add Swimmer" : "Edit Swimmer");
        dialog.getDialogPane().setStyle("-fx-background-color: #18181b;");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(24));

        TextField firstNameField = createDarkTextField(swimmer != null ? swimmer.getFirstName() : "");
        TextField lastNameField = createDarkTextField(swimmer != null ? swimmer.getLastName() : "");
        DatePicker dobPicker = new DatePicker(swimmer != null ? swimmer.getDateOfBirth() : null);
        dobPicker.setStyle("-fx-background-color: #27272a;");
        ComboBox<String> genderCombo = new ComboBox<>(FXCollections.observableArrayList("Male", "Female"));
        ComboBox<String> categoryCombo = new ComboBox<>(
                FXCollections.observableArrayList("Junior", "Senior", "Masters"));
        ComboBox<String> specCombo = new ComboBox<>(
                FXCollections.observableArrayList("Freestyle", "Backstroke", "Breaststroke", "Butterfly", "IM"));

        ComboBox<Trainer> trainerCombo = new ComboBox<>(FXCollections.observableArrayList(trainerDAO.findAll()));
        trainerCombo.setCellFactory(lv -> new ListCell<Trainer>() {
            @Override
            protected void updateItem(Trainer t, boolean empty) {
                super.updateItem(t, empty);
                setText(empty ? "No Trainer" : t.getFullName());
            }
        });
        trainerCombo.setButtonCell(new ListCell<Trainer>() {
            @Override
            protected void updateItem(Trainer t, boolean empty) {
                super.updateItem(t, empty);
                setText(empty ? "No Trainer" : t.getFullName());
            }
        });

        if (swimmer != null) {
            genderCombo.setValue(swimmer.getGender());
            categoryCombo.setValue(swimmer.getCategory());
            specCombo.setValue(swimmer.getSpecialization());
            trainerDAO.findById(swimmer.getAssignedTrainerId()).ifPresent(trainerCombo::setValue);
        }

        Label dialogErrorLabel = new Label();
        dialogErrorLabel.setTextFill(Color.web("#fca5a5"));
        dialogErrorLabel.setStyle("-fx-font-weight: bold;");
        dialogErrorLabel.setVisible(false);

        grid.addRow(0, createLabel("First Name:"), firstNameField);
        grid.addRow(1, createLabel("Last Name:"), lastNameField);
        grid.addRow(2, createLabel("Date of Birth:"), dobPicker);
        grid.addRow(3, createLabel("Gender:"), genderCombo);
        grid.addRow(4, createLabel("Category:"), categoryCombo);
        grid.addRow(5, createLabel("Specialization:"), specCombo);
        grid.addRow(6, createLabel("Assigned Trainer:"), trainerCombo);
        grid.add(dialogErrorLabel, 1, 7);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            String fName = firstNameField.getText().trim();
            String lName = lastNameField.getText().trim();

            if (fName.isEmpty() || lName.isEmpty() || dobPicker.getValue() == null ||
                    genderCombo.getValue() == null || categoryCombo.getValue() == null
                    || specCombo.getValue() == null) {
                dialogErrorLabel.setText("Please fill all fields");
                dialogErrorLabel.setVisible(true);
                AnimationUtils.shake(dialogErrorLabel);
                event.consume();
                return;
            }

            if (!fName.matches("^[a-zA-Z\\s]+$") || !lName.matches("^[a-zA-Z\\s]+$")) {
                dialogErrorLabel.setText("Names cannot contain numbers");
                dialogErrorLabel.setVisible(true);
                AnimationUtils.shake(dialogErrorLabel);
                event.consume();
            }
        });

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                Swimmer s = swimmer != null ? swimmer : new Swimmer();
                s.setFirstName(firstNameField.getText());
                s.setLastName(lastNameField.getText());
                s.setDateOfBirth(dobPicker.getValue());
                s.setGender(genderCombo.getValue());
                s.setCategory(categoryCombo.getValue());
                s.setSpecialization(specCombo.getValue());
                if (trainerCombo.getValue() != null) {
                    s.setAssignedTrainerId(trainerCombo.getValue().getId());
                } else {
                    s.setAssignedTrainerId(0);
                }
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
            showSwimmers();
        });
    }

    private TableView<User> createInteractiveUserTable() {
        TableView<User> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getStyleClass().add("interactive-table");

        TableColumn<User, Integer> idCol = createColumn("ID", FontAwesomeSolid.ID_CARD);
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(80);

        TableColumn<User, String> nameCol = createColumn("Username", FontAwesomeSolid.USER);
        nameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        nameCol.setPrefWidth(180);

        TableColumn<User, String> emailCol = createColumn("Email", FontAwesomeSolid.ENVELOPE);
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(250);

        TableColumn<User, String> roleCol = createColumn("Role", FontAwesomeSolid.USER_SHIELD);
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        roleCol.setPrefWidth(120);

        TableColumn<User, Boolean> statusCol = createColumn("Status", FontAwesomeSolid.USER_CHECK);
        statusCol.setCellValueFactory(new PropertyValueFactory<>("active"));
        statusCol.setCellFactory(col -> new TableCell<User, Boolean>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty)
                    setGraphic(null);
                else {
                    Label status = new Label(item ? "ACTIVE" : "INACTIVE");
                    status.setStyle("-fx-background-color: " + (item ? "#065f46" : "#991b1b")
                            + "; -fx-text-fill: white; -fx-padding: 4 8; -fx-background-radius: 4; -fx-font-size: 10;");
                    setGraphic(status);
                }
            }
        });

        TableColumn<User, Void> actionsCol = new TableColumn<>("");
        actionsCol.setPrefWidth(80);
        actionsCol.setResizable(false);
        actionsCol.setCellFactory(col -> new TableCell<User, Void>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty)
                    setGraphic(null);
                else {
                    User u = getTableView().getItems().get(getIndex());
                    setGraphic(createActionMenu(u,
                            () -> showUserDialog(u),
                            () -> {
                                if (confirmDelete(u.getUsername())) {
                                    userDAO.delete(u.getId());
                                    showUsers();
                                }
                            }));
                }
            }
        });

        table.getColumns().addAll(idCol, nameCol, emailCol, roleCol, statusCol, actionsCol);
        table.setItems(FXCollections.observableArrayList(userDAO.findAll()));
        return table;
    }

    private void showUserDialog(User user) {
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle(user == null ? "Create User Account" : "Edit User Account");
        dialog.getDialogPane().setStyle("-fx-background-color: #18181b;");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(24));

        TextField usernameField = createDarkTextField(user != null ? user.getUsername() : "");
        TextField emailField = createDarkTextField(user != null ? user.getEmail() : "");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText(user == null ? "Required" : "Leave blank to keep current");
        passwordField.setStyle(
                "-fx-background-color: #27272a; -fx-text-fill: white; -fx-border-color: #3f3f46; -fx-border-radius: 6; -fx-background-radius: 6;");

        ComboBox<Role> roleCombo = new ComboBox<>(FXCollections.observableArrayList(Role.values()));
        if (user != null)
            roleCombo.setValue(user.getRole());
        else
            roleCombo.setValue(Role.SWIMMER);
        roleCombo.setStyle(
                "-fx-background-color: #27272a; -fx-text-fill: white; -fx-border-color: #3f3f46; -fx-border-radius: 6;");

        grid.addRow(0, createLabel("Username:"), usernameField);
        grid.addRow(1, createLabel("Email:"), emailField);
        grid.addRow(2, createLabel("Password:"), passwordField);
        grid.addRow(3, createLabel("Role:"), roleCombo);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                User u = user != null ? user : new User();
                u.setUsername(usernameField.getText());
                u.setEmail(emailField.getText());
                u.setRole(roleCombo.getValue());
                u.setActive(true);

                if (!passwordField.getText().isEmpty()) {
                    String hash = at.favre.lib.crypto.bcrypt.BCrypt.withDefaults().hashToString(12,
                            passwordField.getText().toCharArray());
                    u.setPasswordHash(hash);
                }
                return u;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(u -> {
            if (user == null) {
                userDAO.save(u);
            } else {
                userDAO.update(u);
                if (!passwordField.getText().isEmpty()) {
                    userDAO.updatePassword(u.getId(), u.getPasswordHash());
                }
            }
            showUsers();
        });
    }

    private void showTrainerDialog(Trainer trainer) {
        Dialog<Trainer> dialog = new Dialog<>();
        dialog.setTitle(trainer == null ? "Add Trainer" : "Edit Trainer");
        dialog.getDialogPane().setStyle("-fx-background-color: #18181b;");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(24));

        TextField firstNameField = createDarkTextField(trainer != null ? trainer.getFirstName() : "");
        TextField lastNameField = createDarkTextField(trainer != null ? trainer.getLastName() : "");
        TextField emailField = createDarkTextField(trainer != null ? trainer.getEmail() : "");
        TextField phoneField = createDarkTextField(trainer != null ? trainer.getPhoneNumber() : "");
        TextField specField = createDarkTextField(trainer != null ? trainer.getSpecialization() : "");
        TextField certField = createDarkTextField(trainer != null ? trainer.getCertification() : "");
        DatePicker hireDateField = new DatePicker(trainer != null ? trainer.getHireDate() : LocalDate.now());
        hireDateField.setStyle(
                "-fx-control-inner-background: #27272a; -fx-text-fill: white;");

        grid.addRow(0, createLabel("First Name:"), firstNameField);
        grid.addRow(1, createLabel("Last Name:"), lastNameField);
        grid.addRow(2, createLabel("Email:"), emailField);
        grid.addRow(3, createLabel("Phone:"), phoneField);
        grid.addRow(4, createLabel("Specialization:"), specField);
        grid.addRow(5, createLabel("Certification:"), certField);
        grid.addRow(6, createLabel("Hire Date:"), hireDateField);

        Label dialogErrorLabel = new Label();
        dialogErrorLabel.setTextFill(Color.web("#fca5a5"));
        dialogErrorLabel.setStyle("-fx-font-weight: bold;");
        dialogErrorLabel.setVisible(false);
        grid.add(dialogErrorLabel, 1, 7);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            String fName = firstNameField.getText().trim();
            String lName = lastNameField.getText().trim();
            String email = emailField.getText().trim();

            if (fName.isEmpty() || lName.isEmpty() || email.isEmpty() || specField.getText().isEmpty()) {
                dialogErrorLabel.setText("Please fill all required fields");
                dialogErrorLabel.setVisible(true);
                AnimationUtils.shake(dialogErrorLabel);
                event.consume();
                return;
            }

            if (!fName.matches("^[a-zA-Z\\s]+$") || !lName.matches("^[a-zA-Z\\s]+$")) {
                dialogErrorLabel.setText("Names cannot contain numbers");
                dialogErrorLabel.setVisible(true);
                AnimationUtils.shake(dialogErrorLabel);
                event.consume();
                return;
            }

            if (!email.contains("@")) {
                dialogErrorLabel.setText("Invalid email address");
                dialogErrorLabel.setVisible(true);
                AnimationUtils.shake(dialogErrorLabel);
                event.consume();
            }
        });

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                Trainer t = trainer != null ? trainer : new Trainer();
                t.setFirstName(firstNameField.getText());
                t.setLastName(lastNameField.getText());
                t.setEmail(emailField.getText());
                t.setPhoneNumber(phoneField.getText());
                t.setSpecialization(specField.getText());
                t.setCertification(certField.getText());
                t.setHireDate(hireDateField.getValue());
                t.setActive(true);
                return t;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(t -> {
            if (trainer == null)
                trainerDAO.save(t);
            else {
                t.setId(trainer.getId());
                trainerDAO.update(t);
            }
            showTrainers();
        });
    }

    private void showCompetitionDialog(Competition competition) {
        Dialog<Competition> dialog = new Dialog<>();
        dialog.setTitle(competition == null ? "Add Competition" : "Edit Competition");
        dialog.getDialogPane().setStyle("-fx-background-color: #18181b;");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(24));

        TextField nameField = createDarkTextField(competition != null ? competition.getName() : "");
        TextField locField = createDarkTextField(competition != null ? competition.getLocation() : "");
        DatePicker datePicker = new DatePicker(competition != null ? competition.getDate() : LocalDate.now());
        datePicker.setStyle("-fx-background-color: #27272a;");

        grid.addRow(0, createLabel("Event Name:"), nameField);
        grid.addRow(1, createLabel("Location:"), locField);
        grid.addRow(2, createLabel("Date:"), datePicker);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                Competition c = competition != null ? competition : new Competition();
                c.setName(nameField.getText());
                c.setLocation(locField.getText());
                c.setDate(datePicker.getValue());
                return c;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(c -> {
            if (competition == null)
                competitionDAO.save(c);
            else {
                c.setId(competition.getId());
                competitionDAO.update(c);
            }
            showCompetitions();
        });
    }

    private void showSessionDialog(TrainingSession session) {
        Dialog<TrainingSession> dialog = new Dialog<>();
        dialog.setTitle(session == null ? "Add Session" : "Edit Session");
        dialog.getDialogPane().setStyle("-fx-background-color: #18181b;");
        dialog.getDialogPane().setPrefWidth(550);

        VBox mainLayout = new VBox(20);
        mainLayout.setPadding(new Insets(20));
        mainLayout.setStyle("-fx-background-color: #18181b;");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);

        TextField titleField = createDarkTextField(session != null ? session.getTitle() : "");

        ComboBox<Trainer> trainerCombo = new ComboBox<>(FXCollections.observableArrayList(trainerDAO.findAll()));
        trainerCombo.setCellFactory(lv -> new ListCell<Trainer>() {
            @Override
            protected void updateItem(Trainer t, boolean empty) {
                super.updateItem(t, empty);
                setText(empty ? "" : t.getFullName());
            }
        });
        trainerCombo.setButtonCell(new ListCell<Trainer>() {
            @Override
            protected void updateItem(Trainer t, boolean empty) {
                super.updateItem(t, empty);
                setText(empty ? "" : t.getFullName());
            }
        });

        if (session != null) {
            trainerDAO.findById(session.getTrainerId()).ifPresent(trainerCombo::setValue);
        }

        ComboBox<java.time.DayOfWeek> dayCombo = new ComboBox<>(
                FXCollections.observableArrayList(java.time.DayOfWeek.values()));
        if (session != null)
            dayCombo.setValue(session.getDayOfWeek());
        else
            dayCombo.setValue(java.time.DayOfWeek.MONDAY);

        TextField startField = createDarkTextField(
                session != null && session.getStartTime() != null ? session.getStartTime().toString() : "09:00");
        TextField endField = createDarkTextField(
                session != null && session.getEndTime() != null ? session.getEndTime().toString() : "10:00");
        TextField locField = createDarkTextField(session != null ? session.getLocation() : "");

        grid.addRow(0, createLabel("Title:"), titleField);
        grid.addRow(1, createLabel("Trainer:"), trainerCombo);
        grid.addRow(2, createLabel("Day:"), dayCombo);
        grid.addRow(3, createLabel("Start Time (HH:mm):"), startField);
        grid.addRow(4, createLabel("End Time (HH:mm):"), endField);
        grid.addRow(5, createLabel("Location:"), locField);

        // Swimmer Selection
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

        TextField swimmerSearch = createDarkTextField("");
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
                if (trainerCombo.getValue() != null) {
                    s.setTrainerId(trainerCombo.getValue().getId());
                }
                s.setDayOfWeek(dayCombo.getValue());
                try {
                    s.setStartTime(java.time.LocalTime.parse(startField.getText()));
                    s.setEndTime(java.time.LocalTime.parse(endField.getText()));
                } catch (Exception e) {
                }
                s.setLocation(locField.getText());

                List<Integer> selectedIds = checkBoxes.stream()
                        .filter(CheckBox::isSelected)
                        .map(cb -> (Integer) cb.getUserData())
                        .toList();
                s.setSwimmerIds(selectedIds);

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
                s.setId(sessionId);
                sessionDAO.update(s);
            }

            if (sessionId > 0) {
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
            showSchedules();
        });
    }

    private TextField createDarkTextField(String text) {
        TextField field = new TextField(text);
        field.setStyle(
                "-fx-background-color: #27272a; -fx-text-fill: white; -fx-border-color: #3f3f46; -fx-border-radius: 6; -fx-background-radius: 6;");
        return field;
    }

    private Label createLabel(String text) {
        Label label = new Label(text);
        label.setTextFill(Color.web("#a1a1aa"));
        label.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 13));
        return label;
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

    private <T> HBox createTableFooter(TableView<T> table, ObservableList<T> masterList) {
        HBox footer = new HBox();
        footer.getStyleClass().add("table-footer");
        footer.setAlignment(Pos.CENTER_LEFT);

        Label selectionLabel = new Label("0 of " + masterList.size() + " row(s) selected.");
        selectionLabel.getStyleClass().add("selection-status");

        // Simple listener for selection count (mocked for this specific UI requirement)
        // In a real app we'd track a selectedItems list
        table.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        table.getSelectionModel().getSelectedItems().addListener((javafx.collections.ListChangeListener<T>) c -> {
            int count = table.getSelectionModel().getSelectedItems().size();
            selectionLabel.setText(count + " of " + masterList.size() + " row(s) selected.");
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox pagination = new HBox(8);
        Button prevBtn = new Button("Previous");
        prevBtn.getStyleClass().add("pagination-button");
        prevBtn.setDisable(true);
        Button nextBtn = new Button("Next");
        nextBtn.getStyleClass().add("pagination-button");

        pagination.getChildren().addAll(prevBtn, nextBtn);
        footer.getChildren().addAll(selectionLabel, spacer, pagination);
        return footer;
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

        TextField searchField = createDarkTextField("");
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

        List<Swimmer> allSwimmers = swimmerDAO.findAll(true);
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
        showSchedules(); // Refresh enrollment counts
    }

    private <T> MenuButton createActionMenu(T item, Runnable onEdit, Runnable onDelete, MenuItem... extraItems) {
        MenuButton menuButton = new MenuButton();
        menuButton.getStyleClass().add("action-menu-button");

        FontIcon dots = new FontIcon(FontAwesomeSolid.ELLIPSIS_H);
        dots.setIconSize(16);
        dots.setIconColor(Color.web("#71717a"));
        menuButton.setGraphic(dots);

        MenuItem editItem = new MenuItem("Edit");
        editItem.setOnAction(e -> onEdit.run());

        MenuItem deleteItem = new MenuItem("Delete");
        deleteItem.setStyle("-fx-text-fill: #f43f5e;");
        deleteItem.setOnAction(e -> onDelete.run());

        menuButton.getItems().addAll(editItem, deleteItem);
        if (extraItems != null) {
            menuButton.getItems().addAll(extraItems);
        }
        return menuButton;
    }

    private VBox createActivityHeatmap() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(24));
        container.setStyle(
                "-fx-background-color: #18181b; -fx-background-radius: 16; -fx-border-color: #27272a; -fx-border-radius: 16;");

        Map<String, Map<String, Integer>> data = new LinkedHashMap<>();
        String[] days = { "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun" };
        String[] hours = { "06:00", "09:00", "12:00", "15:00", "18:00", "21:00" };

        java.util.Random rnd = new java.util.Random();
        for (String day : days) {
            Map<String, Integer> row = new LinkedHashMap<>();
            for (String hour : hours) {
                row.put(hour, rnd.nextInt(50));
            }
            data.put(day, row);
        }

        Parent heatmap = ChartUtils.createHeatmap("Peak Activity Intensity (Swimmer Check-ins)", data);
        container.getChildren().add(heatmap);
        return container;
    }
}

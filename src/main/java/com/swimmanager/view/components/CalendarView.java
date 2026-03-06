package com.swimmanager.view.components;

import com.swimmanager.model.TrainingSession;
import com.swimmanager.util.IconUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.animation.*;
import javafx.util.Duration;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;


public class CalendarView extends VBox {
    private YearMonth currentMonth;
    private Label monthLabel;
    private GridPane calendarGrid;
    private Map<LocalDate, List<TrainingSession>> events = new HashMap<>();
    private LocalDate selectedDate;

    public CalendarView() {
        this.currentMonth = YearMonth.now();
        this.selectedDate = LocalDate.now();
        initUI();
    }

    private void initUI() {
        setSpacing(16);
        setPadding(new Insets(20));
        setStyle("-fx-background-color: #18181b; -fx-background-radius: 12; " +
                "-fx-border-color: #27272a; -fx-border-radius: 12;");

        // Header with navigation
        HBox header = createHeader();

        // Day names row
        GridPane dayNames = createDayNamesRow();

        // Calendar grid
        calendarGrid = new GridPane();
        calendarGrid.setHgap(4);
        calendarGrid.setVgap(4);
        calendarGrid.setAlignment(Pos.CENTER);

        updateCalendar();

        getChildren().addAll(header, dayNames, calendarGrid);
    }

    private HBox createHeader() {
        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);

        // Previous month button
        Button prevBtn = new Button();
        FontIcon prevIcon = new FontIcon(FontAwesomeSolid.CHEVRON_LEFT);
        prevIcon.setIconSize(14);
        prevIcon.setIconColor(Color.web("#64748b"));
        prevBtn.setGraphic(prevIcon);
        prevBtn.setStyle("-fx-background-color: #27272a; -fx-background-radius: 8; " +
                "-fx-padding: 8 12; -fx-cursor: hand;");
        prevBtn.setOnAction(e -> {
            currentMonth = currentMonth.minusMonths(1);
            updateCalendar();
        });

        // Month/Year label
        monthLabel = new Label();
        monthLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        monthLabel.setTextFill(Color.web("#fafafa"));
        HBox.setHgrow(monthLabel, Priority.ALWAYS);

        // Next month button
        Button nextBtn = new Button();
        FontIcon nextIcon = new FontIcon(FontAwesomeSolid.CHEVRON_RIGHT);
        nextIcon.setIconSize(14);
        nextIcon.setIconColor(Color.web("#64748b"));
        nextBtn.setGraphic(nextIcon);
        nextBtn.setStyle("-fx-background-color: #27272a; -fx-background-radius: 8; " +
                "-fx-padding: 8 12; -fx-cursor: hand;");
        nextBtn.setOnAction(e -> {
            currentMonth = currentMonth.plusMonths(1);
            updateCalendar();
        });

        // Today button
        Button todayBtn = new Button("Today");
        todayBtn.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; " +
                "-fx-background-radius: 8; -fx-padding: 8 16; -fx-cursor: hand; " +
                "-fx-font-weight: bold;");
        todayBtn.setOnAction(e -> {
            currentMonth = YearMonth.now();
            selectedDate = LocalDate.now();
            updateCalendar();
        });

        header.getChildren().addAll(prevBtn, monthLabel, todayBtn, nextBtn);
        return header;
    }

    private GridPane createDayNamesRow() {
        GridPane dayNames = new GridPane();
        dayNames.setHgap(4);
        dayNames.setAlignment(Pos.CENTER);

        String[] days = { "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun" };
        for (int i = 0; i < days.length; i++) {
            Label label = new Label(days[i]);
            label.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
            label.setTextFill(Color.web("#71717a"));
            label.setMinWidth(40);
            label.setAlignment(Pos.CENTER);
            dayNames.add(label, i, 0);
        }

        return dayNames;
    }

    private void updateCalendar() {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(200), calendarGrid);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setOnFinished(e -> {
            calendarGrid.getChildren().clear();

            // Update month label
            String monthName = currentMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
            monthLabel.setText(monthName + " " + currentMonth.getYear());

            LocalDate firstOfMonth = currentMonth.atDay(1);
            int dayOfWeek = firstOfMonth.getDayOfWeek().getValue(); // 1=Monday, 7=Sunday
            int daysInMonth = currentMonth.lengthOfMonth();

            int row = 0;
            int col = dayOfWeek - 1;

            for (int day = 1; day <= daysInMonth; day++) {
                LocalDate date = currentMonth.atDay(day);
                Button dayBtn = createDayButton(date);
                calendarGrid.add(dayBtn, col, row);

                col++;
                if (col > 6) {
                    col = 0;
                    row++;
                }
            }

            FadeTransition fadeIn = new FadeTransition(Duration.millis(300), calendarGrid);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        });
        fadeOut.play();
    }

    private Button createDayButton(LocalDate date) {
        Button btn = new Button(String.valueOf(date.getDayOfMonth()));
        btn.setMinSize(40, 40);
        btn.setMaxSize(40, 40);
        btn.setFont(Font.font("Segoe UI", 13));

        boolean isToday = date.equals(LocalDate.now());
        boolean isSelected = date.equals(selectedDate);
        boolean hasEvents = events.containsKey(date) && !events.get(date).isEmpty();

        String style = "-fx-background-radius: 8; -fx-cursor: hand; ";

        if (isToday) {
            style += "-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-weight: bold;";
        } else if (isSelected) {
            style += "-fx-background-color: #1e3a8a; -fx-text-fill: white; -fx-font-weight: bold;";
        } else if (hasEvents) {
            style += "-fx-background-color: #14532d; -fx-text-fill: #86efac; " +
                    "-fx-border-color: #22c55e; -fx-border-radius: 8; -fx-border-width: 2;";
        } else {
            style += "-fx-background-color: transparent; -fx-text-fill: #fafafa;";
        }

        btn.setStyle(style);

        // Hover animations (Framer-style pop)
        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(150), btn);
        scaleIn.setToX(1.15);
        scaleIn.setToY(1.15);

        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(150), btn);
        scaleOut.setToX(1.0);
        scaleOut.setToY(1.0);

        btn.setOnMouseEntered(e -> scaleIn.playFromStart());
        btn.setOnMouseExited(e -> scaleOut.playFromStart());

        btn.setOnAction(e -> {
            selectedDate = date;
            updateCalendar();
        });

        return btn;
    }

    public void setEvents(Map<LocalDate, List<TrainingSession>> events) {
        this.events = events;
        updateCalendar();
    }

    public void addEvent(LocalDate date, TrainingSession session) {
        events.computeIfAbsent(date, k -> new ArrayList<>()).add(session);
        updateCalendar();
    }

    public LocalDate getSelectedDate() {
        return selectedDate;
    }

    public void setSelectedDate(LocalDate date) {
        this.selectedDate = date;
        this.currentMonth = YearMonth.from(date);
        updateCalendar();
    }
}

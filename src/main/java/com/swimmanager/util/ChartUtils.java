package com.swimmanager.util;

import javafx.animation.*;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.Group;
import javafx.scene.shape.*;
import javafx.scene.Parent;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;


public class ChartUtils {

    private static final String[] COLORS = {
            "#4f46e5", "#06b6d4", "#10b981", "#f59e0b", "#8b5cf6", "#f43f5e", "#14b8a6", "#ec4899", "#a855f7"
    };

    public static PieChart createInteractivePieChart(String title, Map<String, Integer> data) {
        PieChart chart = new PieChart();
        chart.setTitle(title);
        chart.setLegendSide(javafx.geometry.Side.BOTTOM);
        chart.setLabelsVisible(false);
        chart.setAnimated(true);
        chart.getStyleClass().add("chart");

        int total = data.values().stream().mapToInt(Integer::intValue).sum();
        int colorIndex = 0;

        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            PieChart.Data slice = new PieChart.Data(entry.getKey(), entry.getValue());
            chart.getData().add(slice);
            double percentage = total > 0 ? (entry.getValue() * 100.0 / total) : 0;
            String tooltipText = String.format("%s\n%d (%.1f%%)", entry.getKey(), entry.getValue(), percentage);
            slice.getNode().setStyle("-fx-pie-color: " + COLORS[colorIndex % COLORS.length] + ";");
            addPieSliceInteraction(slice, tooltipText, COLORS[colorIndex % COLORS.length]);
            colorIndex++;
        }
        return chart;
    }

    private static void addPieSliceInteraction(PieChart.Data slice, String tooltipText, String color) {
        Tooltip tooltip = new Tooltip(tooltipText);
        tooltip.setStyle(
                "-fx-font-size: 13px; -fx-background-color: #1e293b; -fx-text-fill: white; -fx-background-radius: 8; -fx-padding: 10 14;");
        slice.getNode().setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), slice.getNode());
            st.setToX(1.08);
            st.setToY(1.08);
            st.play();
            DropShadow shadow = new DropShadow();
            shadow.setColor(Color.web(color + "80"));
            shadow.setRadius(15);
            slice.getNode().setEffect(shadow);
            Tooltip.install(slice.getNode(), tooltip);
        });
        slice.getNode().setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), slice.getNode());
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
            slice.getNode().setEffect(null);
        });
    }

    public static BarChart<String, Number> createInteractiveBarChart(String title, String xLabel, String yLabel,
            Map<String, Integer> data) {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel(xLabel);
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(yLabel);

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle(title);
        chart.setLegendVisible(false);
        chart.setAnimated(true);
        chart.getStyleClass().add("chart");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        int i = 0;
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            XYChart.Data<String, Number> dataPoint = new XYChart.Data<>(entry.getKey(), entry.getValue());
            series.getData().add(dataPoint);
            final String barColor = COLORS[i % COLORS.length];
            dataPoint.nodeProperty().addListener((obs, old, newNode) -> {
                if (newNode != null) {
                    newNode.setStyle("-fx-bar-fill: " + barColor + "; -fx-background-radius: 6 6 0 0;");
                    Tooltip tt = new Tooltip(entry.getKey() + ": " + entry.getValue());
                    Tooltip.install(newNode, tt);
                }
            });
            i++;
        }
        chart.getData().add(series);
        return chart;
    }

    public static StackedAreaChart<String, Number> createInteractiveStackedAreaChart(String title, String xLabel,
            String yLabel, Map<String, List<Integer>> data) {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel(xLabel);
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(yLabel);
        StackedAreaChart<String, Number> chart = new StackedAreaChart<>(xAxis, yAxis);
        chart.setTitle(title);
        chart.setCreateSymbols(false);
        for (Map.Entry<String, List<Integer>> entry : data.entrySet()) {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(entry.getKey());
            int i = 0;
            String[] intervals = { "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec" };
            for (Integer val : entry.getValue()) {
                series.getData().add(new XYChart.Data<>(intervals[i % intervals.length], val));
                i++;
            }
            chart.getData().add(series);
        }
        return chart;
    }

    public static Parent createRadialBarChart(String title, Map<String, Double> data) {
        VBox container = new VBox(25);
        container.setAlignment(javafx.geometry.Pos.CENTER);
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

        StackPane canvas = new StackPane();
        Group chartGroup = new Group();
        canvas.getChildren().add(chartGroup);

        double centerX = 0, centerY = 0, radius = 90, strokeWidth = 14, spacing = 22;
        int i = 0;
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            double r = radius - (i * spacing);
            String color = COLORS[i % COLORS.length];

            // Track
            Arc track = new Arc(centerX, centerY, r, r, 0, 360);
            track.setFill(Color.TRANSPARENT);
            track.setStroke(Color.web("#ffffff10"));
            track.setStrokeWidth(strokeWidth);
            track.setStrokeLineCap(StrokeLineCap.ROUND);

            // Bar
            double angle = Math.min(100.0, entry.getValue()) * 3.6;
            Arc bar = new Arc(centerX, centerY, r, r, 90, -angle);
            bar.setFill(Color.TRANSPARENT);
            bar.setStroke(Color.web(color));
            bar.setStrokeWidth(strokeWidth);
            bar.setStrokeLineCap(StrokeLineCap.ROUND);

            // Label next to bar - Use a more robust placement
            Label label = new Label(entry.getKey() + " (" + entry.getValue().intValue() + "%)");
            label.setStyle(
                    "-fx-text-fill: white; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-color: #1e293b; -fx-padding: 2 6; -fx-background-radius: 4;");
            label.setLayoutX(centerX + r + 20);
            label.setLayoutY(centerY - (strokeWidth / 2.0));

            chartGroup.getChildren().addAll(track, bar, label);

            // Initial animation
            bar.setLength(0);
            Timeline tl = new Timeline(new KeyFrame(Duration.millis(1200),
                    new KeyValue(bar.lengthProperty(), -angle, Interpolator.EASE_OUT)));
            tl.play();

            i++;
        }
        container.getChildren().addAll(titleLabel, canvas);
        return container;
    }

    public static ScatterChart<Number, Number> createInteractiveScatterChart(String title, String xLabel, String yLabel,
            List<XYChart.Series<Number, Number>> seriesList) {
        NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel(xLabel);
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(yLabel);

        ScatterChart<Number, Number> chart = new ScatterChart<>(xAxis, yAxis);
        chart.setTitle(title);
        chart.setAnimated(true);
        chart.getStyleClass().add("chart");

        for (XYChart.Series<Number, Number> series : seriesList) {
            chart.getData().add(series);
        }
        return chart;
    }

    public static Parent createRadarChart(String title, Map<String, Double> data) {
        VBox container = new VBox(25);
        container.setAlignment(javafx.geometry.Pos.CENTER);
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

        StackPane chartPane = new StackPane();
        Group root = new Group();
        chartPane.getChildren().add(root);

        double centerX = 0, centerY = 0, radius = 100;
        int sides = Math.max(3, data.size());
        double angleStep = 360.0 / sides;

        // Grid lines
        for (int i = 1; i <= 5; i++) {
            Polygon poly = new Polygon();
            double r = radius * (i / 5.0);
            for (int s = 0; s < sides; s++) {
                double angle = Math.toRadians(s * angleStep - 90);
                poly.getPoints().addAll(centerX + r * Math.cos(angle), centerY + r * Math.sin(angle));
            }
            poly.setFill(Color.TRANSPARENT);
            poly.setStroke(Color.web("#ffffff15"));
            root.getChildren().add(poly);
        }

        // Axes and Labels
        List<String> keys = new ArrayList<>(data.keySet());
        for (int s = 0; s < sides; s++) {
            double angle = Math.toRadians(s * angleStep - 90);
            double endX = centerX + radius * Math.cos(angle);
            double endY = centerY + radius * Math.sin(angle);
            Line axis = new Line(centerX, centerY, endX, endY);
            axis.setStroke(Color.web("#ffffff10"));
            root.getChildren().add(axis);

            if (s < keys.size()) {
                Label label = new Label(keys.get(s));
                label.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11px; -fx-font-weight: bold;");
                double lx = centerX + (radius + 25) * Math.cos(angle);
                double ly = centerY + (radius + 25) * Math.sin(angle);
                label.setLayoutX(lx - 30);
                label.setLayoutY(ly - 10);
                root.getChildren().add(label);
            }
        }

        // Data Polygon
        Polygon dataPoly = new Polygon();
        for (int s = 0; s < sides; s++) {
            double val = (s < keys.size()) ? Math.min(100.0, data.get(keys.get(s))) : 0;
            double factor = val / 100.0;
            double angle = Math.toRadians(s * angleStep - 90);
            dataPoly.getPoints().addAll(centerX + (radius * factor) * Math.cos(angle),
                    centerY + (radius * factor) * Math.sin(angle));
        }
        dataPoly.setFill(Color.web("#4f46e540"));
        dataPoly.setStroke(Color.web("#4f46e5"));
        dataPoly.setStrokeWidth(3);
        root.getChildren().add(dataPoly);

        // Hover points
        for (int s = 0; s < keys.size(); s++) {
            double val = Math.min(100.0, data.get(keys.get(s)));
            double factor = val / 100.0;
            double angle = Math.toRadians(s * angleStep - 90);
            Circle point = new Circle(centerX + (radius * factor) * Math.cos(angle),
                    centerY + (radius * factor) * Math.sin(angle), 5);
            point.setFill(Color.WHITE);
            point.setStroke(Color.web("#4f46e5"));
            point.setStrokeWidth(2);
            Tooltip.install(point, new Tooltip(keys.get(s) + ": " + val));
            root.getChildren().add(point);
        }

        container.getChildren().addAll(titleLabel, chartPane);
        return container;
    }

    public static Parent createHeatmap(String title, Map<String, Map<String, Integer>> matrixData) {
        VBox container = new VBox(15);
        container.setAlignment(javafx.geometry.Pos.CENTER);
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");

        GridPane grid = new GridPane();
        grid.setHgap(4);
        grid.setVgap(4);
        grid.setAlignment(javafx.geometry.Pos.CENTER);

        if (matrixData.isEmpty())
            return container;

        List<String> yAxis = new ArrayList<>(matrixData.keySet());
        List<String> xAxis = new ArrayList<>(matrixData.values().iterator().next().keySet());

        // Header Labels (X-Axis)
        for (int x = 0; x < xAxis.size(); x++) {
            Label lbl = new Label(xAxis.get(x));
            lbl.setStyle("-fx-font-size: 10px; -fx-text-fill: #94a3b8;");
            grid.add(lbl, x + 1, 0);
        }

        // Side Labels (Y-Axis)
        for (int y = 0; y < yAxis.size(); y++) {
            Label lbl = new Label(yAxis.get(y));
            lbl.setStyle("-fx-font-size: 10px; -fx-text-fill: #94a3b8;");
            grid.add(lbl, 0, y + 1);
        }

        int maxVal = matrixData.values().stream()
                .flatMap(m -> m.values().stream())
                .mapToInt(v -> v).max().orElse(1);

        for (int y = 0; y < yAxis.size(); y++) {
            String rowKey = yAxis.get(y);
            for (int x = 0; x < xAxis.size(); x++) {
                String colKey = xAxis.get(x);
                int val = matrixData.get(rowKey).get(colKey);

                Rectangle rect = new Rectangle(28, 28);
                rect.setArcWidth(6);
                rect.setArcHeight(6);

                double intensity = (double) val / Math.max(1, maxVal);
                Color baseColor = Color.web("#4f46e5");
                rect.setFill(baseColor.deriveColor(0, 1, 1, 0.1 + (intensity * 0.9)));

                Tooltip.install(rect, new Tooltip(rowKey + ", " + colKey + ": " + val));

                // Add micro-interaction
                rect.setOnMouseEntered(e -> {
                    rect.setStroke(Color.WHITE);
                    rect.setStrokeWidth(1.5);
                });
                rect.setOnMouseExited(e -> rect.setStroke(null));

                grid.add(rect, x + 1, y + 1);
            }
        }

        container.getChildren().addAll(titleLabel, grid);
        return container;
    }
}

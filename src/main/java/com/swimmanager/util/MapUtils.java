package com.swimmanager.util;

import javafx.collections.ListChangeListener;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;


public class MapUtils {


    public static VBox createTunisiaMap(String title) {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));
        container.setStyle(
                "-fx-background-color: #18181b; -fx-background-radius: 16; -fx-border-color: #27272a; -fx-border-radius: 16;");

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.WHITE);

        WebView webView = new WebView();
        webView.setPrefHeight(400);
        webView.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(webView, Priority.ALWAYS);

        WebEngine engine = webView.getEngine();

        // Premium Dark Mode Leaflet Map HTML
        String htmlContent = "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <link rel=\"stylesheet\" href=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.css\" />\n" +
                "    <script src=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.js\"></script>\n" +
                "    <style>\n" +
                "        body { margin: 0; padding: 0; background: #09090b; }\n" +
                "        #map { height: 100vh; width: 100%; }\n" +
                "        /* Dark Theme Fixes for Leaflet */\n" +
                "        .leaflet-container { background: #09090b !important; }\n" +
                "        .leaflet-tile { filter: invert(100%) hue-rotate(180deg) brightness(95%) contrast(90%); }\n" +
                "        .leaflet-control-attribution { background: rgba(9, 9, 11, 0.8) !important; color: #71717a !important; }\n"
                +
                "        .leaflet-control-zoom-in, .leaflet-control-zoom-out { background: #18181b !important; color: #fff !important; border-color: #27272a !important; }\n"
                +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div id=\"map\"></div>\n" +
                "    <script>\n" +
                "        var map = L.map('map').setView([33.8869, 9.5375], 6);\n" +
                "        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {\n" +
                "            maxZoom: 19\n" +
                "        }).addTo(map);\n" +
                "\n" +
                "        // Function to add a dynamic marker\n" +
                "        function addMarker(lat, lng, label) {\n" +
                "            L.marker([lat, lng]).addTo(map)\n" +
                "                .bindPopup(label);\n" +
                "        }\n" +
                "        \n" +
                "        // Default locations for Tunisia context (Mocked locations)\n" +
                "        addMarker(36.8065, 10.1815, \"Tunis Swimming Center\");\n" +
                "        addMarker(35.8256, 10.6369, \"Sousse Olympic Pool\");\n" +
                "        addMarker(34.7406, 10.7603, \"Sfax Regional Center\");\n" +
                "    </script>\n" +
                "</body>\n" +
                "</html>";

        engine.loadContent(htmlContent);

        container.getChildren().addAll(titleLabel, webView);
        return container;
    }
}

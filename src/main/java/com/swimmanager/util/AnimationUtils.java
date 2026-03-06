package com.swimmanager.util;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.util.Duration;
import java.util.List;


public class AnimationUtils {


    public static void createStaggeredEntrance(List<? extends Node> nodes, double delayStepMs) {
        for (int i = 0; i < nodes.size(); i++) {
            Node node = nodes.get(i);
            node.setOpacity(0);
            node.setTranslateY(20);

            FadeTransition ft = new FadeTransition(Duration.millis(600), node);
            ft.setToValue(1.0);

            TranslateTransition tt = new TranslateTransition(Duration.millis(600), node);
            tt.setToY(0);

            ParallelTransition pt = new ParallelTransition(ft, tt);
            pt.setDelay(Duration.millis(i * delayStepMs));
            pt.setInterpolator(Interpolator.SPLINE(0.25, 0.1, 0.25, 1.0)); // Smooth "Ease Out"
            pt.play();
        }
    }

    /**
     * Applies a smooth scale-up effect on hover, mimicking Framer Motion's "pop".
     */
    public static void applyHoverScale(Node node, double scaleValue, double durationMs) {
        node.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(durationMs), node);
            st.setToX(scaleValue);
            st.setToY(scaleValue);
            st.setInterpolator(Interpolator.EASE_OUT);
            st.play();
        });

        node.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(durationMs), node);
            st.setToX(1.0);
            st.setToY(1.0);
            st.setInterpolator(Interpolator.EASE_IN);
            st.play();
        });
    }

    /**
     * Performs a smooth slide-in from a specified direction.
     */
    public static void slideIn(Node node, double startOffset, Duration duration) {
        node.setTranslateX(startOffset);
        TranslateTransition tt = new TranslateTransition(duration, node);
        tt.setToX(0);
        tt.setInterpolator(Interpolator.SPLINE(0.1, 0.8, 0.2, 1.0));
        tt.play();
    }

    /**
     * Subtle pulse animation for highlighting active elements.
     */
    public static void createPulse(Node node) {
        ScaleTransition pulse = new ScaleTransition(Duration.millis(1000), node);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.05);
        pulse.setToY(1.05);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setAutoReverse(true);
        pulse.play();
    }

    /**
     * Horizontal shake animation for error feedback.
     */
    public static void shake(Node node) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(50), node);
        tt.setFromX(0);
        tt.setByX(10);
        tt.setCycleCount(6);
        tt.setAutoReverse(true);
        tt.play();
    }
}

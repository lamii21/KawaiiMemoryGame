package com.kawaii.memory;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

public class ParticleSystem {

    public static void spawnSparkles(Pane root, double x, double y) {
        for (int i = 0; i < 10; i++) {
            Circle particle = new Circle(4, Color.GOLD);
            particle.setTranslateX(x);
            particle.setTranslateY(y);
            
            root.getChildren().add(particle);
            
            double angle = Math.random() * 360;
            double dist = 30 + Math.random() * 50;
            double destX = x + Math.cos(Math.toRadians(angle)) * dist;
            double destY = y + Math.sin(Math.toRadians(angle)) * dist;

            TranslateTransition tt = new TranslateTransition(Duration.millis(600), particle);
            tt.setToX(destX);
            tt.setToY(destY);
            
            FadeTransition ft = new FadeTransition(Duration.millis(600), particle);
            ft.setFromValue(1.0);
            ft.setToValue(0.0);

            ParallelTransition pt = new ParallelTransition(tt, ft);
            pt.setOnFinished(e -> root.getChildren().remove(particle));
            pt.play();
        }
    }

    public static void spawnHeart(Pane root, double x, double y) {
        Label heart = new Label("💖");
        heart.setStyle("-fx-font-size: 24px; -fx-text-fill: #ff66b2;");
        heart.setTranslateX(x);
        heart.setTranslateY(y);
        
        root.getChildren().add(heart);

        TranslateTransition tt = new TranslateTransition(Duration.millis(1000), heart);
        tt.setByY(-100);
        
        FadeTransition ft = new FadeTransition(Duration.millis(1000), heart);
        ft.setToValue(0);

        ParallelTransition pt = new ParallelTransition(tt, ft);
        pt.setOnFinished(e -> root.getChildren().remove(heart));
        pt.play();
    }
}

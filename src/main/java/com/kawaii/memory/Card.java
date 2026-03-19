package com.kawaii.memory;

import javafx.animation.RotateTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

public class Card extends StackPane {
    private final String id;
    private boolean isFlipped = false;
    private boolean isMatched = false;

    private VBox frontSide;
    private ImageView backSide;

    private GameController controller;

    public Card(String id, Image frontImage, Image backImage, String fallbackEmoji, GameController controller,
            double size) {
        this.id = id;
        this.controller = controller;
        this.getStyleClass().add("card-pane");

        double padding = size * 0.1;
        double imgSize = size - (padding * 2);

        // --- Back Side ---
        backSide = new ImageView(backImage);
        backSide.setFitWidth(size);
        backSide.setFitHeight(size);
        backSide.setPreserveRatio(true);
        backSide.getStyleClass().add("card-back");

        // --- Front Side ---
        frontSide = new VBox();
        frontSide.setAlignment(Pos.CENTER);
        frontSide.setPrefSize(size, size);
        frontSide.getStyleClass().add("card-front-container");

        if (frontImage != null) {
            ImageView frontView = new ImageView(frontImage);
            frontView.setFitWidth(imgSize);
            frontView.setFitHeight(imgSize);
            frontView.setPreserveRatio(true);
            frontSide.getChildren().add(frontView);
        } else {
            // Fallback if image is missing
            Label emojiLabel = new Label(fallbackEmoji);
            emojiLabel.setStyle("-fx-font-size: " + (size * 0.4) + "px;");
            frontSide.getChildren().add(emojiLabel);
        }

        // Hide front initially
        frontSide.setVisible(false);

        this.getChildren().addAll(frontSide, backSide);

        this.setOnMouseClicked(e -> handleMouseClick());
    }

    private void handleMouseClick() {
        if (isFlipped || isMatched || controller.isProcessingInput()) {
            return;
        }
        flip();
        controller.onCardFlip(this);
    }

    public void flip() {
        RotateTransition rot = new RotateTransition(Duration.millis(300), this);
        rot.setAxis(Rotate.Y_AXIS);
        rot.setFromAngle(0);
        rot.setToAngle(90);
        rot.setOnFinished(e -> {
            isFlipped = !isFlipped;
            if (isFlipped) {
                backSide.setVisible(false);
                frontSide.setVisible(true);
            } else {
                backSide.setVisible(true);
                frontSide.setVisible(false);
            }

            // Flip back from 90 to 0 (completing the 180 look, or just reversing)
            RotateTransition rot2 = new RotateTransition(Duration.millis(300), this);
            rot2.setAxis(Rotate.Y_AXIS);
            rot2.setFromAngle(90);
            rot2.setToAngle(0);
            rot2.play();
        });
        rot.play();
    }

    public void setMatched(boolean matched) {
        this.isMatched = matched;
        if (matched) {
            // Little pop animation for matching
            this.setOpacity(0.6); // Dim slightly or add sparkle effect later
        }
    }

    public boolean isMatched() {
        return isMatched;
    }

    public String getCardId() {
        return id;
    }

    public boolean isFlipped() {
        return isFlipped;
    }

    public void reset() {
        isMatched = false;
        if (isFlipped) {
            flip();
        }
    }
}

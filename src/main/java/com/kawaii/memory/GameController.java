package com.kawaii.memory;

import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameController {

    @FXML
    private BorderPane rootPane;
    @FXML
    private GridPane gameGrid;
    @FXML
    private Label scoreLabel;
    @FXML
    private Label timerLabel;
    @FXML
    private Button restartButton;
    @FXML
    private Button peekButton;
    @FXML
    private Button shuffleButton;
    @FXML
    private Button timeButton;
    @FXML
    private Slider gameVolumeSlider;

    // Mascot
    @FXML
    private Label mascotLabel;
    @FXML
    private Label mascotMessage;

    private List<Card> cards;
    private Card firstCard = null;
    private Card secondCard = null;
    private boolean processingInput = false;

    // Game State
    private int matchesFound = 0;
    private int score = 0;
    private int secondsElapsed = 0;
    private int timeRemaining = 60;
    private int comboStreak = 0;
    private boolean isChallengeMode = false;
    private Timeline timer;

    // Progression
    private int currentLevel = 1;
    private int rows = 4;
    private int cols = 4;
    private int totalPairs = 8;

    public void setGameMode(boolean challengeMode) {
        this.isChallengeMode = challengeMode;
        if (isChallengeMode) {
            timerLabel.setStyle("-fx-text-fill: #ff66b2;");
        } else {
            secondsElapsed = 0;
            timerLabel.setStyle("-fx-text-fill: #ff66b2;");
        }
        startNewGame();
    }

    @FXML
    public void initialize() {
        if (gameVolumeSlider != null) {
            gameVolumeSlider.setValue(SoundManager.getVolume());
            gameVolumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
                SoundManager.setVolume(newVal.doubleValue());
            });
        }
        // Safe default
        if (cards == null)
            startNewGame();
    }

    @FXML
    private void startNewGame() {
        // Reset level to 1 on full restart
        currentLevel = 1;
        startLevel();
    }

    private void startLevel() {
        // Configure Grid based on Level
        double cardSize = 100;
        if (currentLevel == 1) {
            rows = 2;
            cols = 2;
            totalPairs = 2;
            cardSize = 150;
        } else if (currentLevel == 2) {
            rows = 3;
            cols = 3;
            totalPairs = 4;
            cardSize = 120;
        } else if (currentLevel == 3) {
            rows = 4;
            cols = 4;
            totalPairs = 8;
            cardSize = 100;
        } else if (currentLevel == 4) {
            rows = 5;
            cols = 5;
            totalPairs = 12;
            cardSize = 80;
        } else {
            rows = 6;
            cols = 6;
            totalPairs = 18;
            cardSize = 70;
        }

        matchesFound = 0;
        comboStreak = 0;

        // Reset Timer
        if (isChallengeMode) {
            timeRemaining = 60 + (currentLevel * 20);
            timeButton.setDisable(false);
        } else {
            secondsElapsed = 0;
        }

        peekButton.setDisable(false);
        shuffleButton.setDisable(false);

        updateLabels();
        updateMascot("IDLE");

        if (timer != null)
            timer.stop();

        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (isChallengeMode) {
                timeRemaining--;
                if (timeRemaining <= 10) {
                    timerLabel.getStyleClass().add("critical-time");
                    if (timeRemaining % 2 == 0)
                        SoundManager.playError();
                    updateMascot("PANIC");
                }
                if (timeRemaining <= 0) {
                    gameOver(false);
                }
            } else {
                secondsElapsed++;
            }
            updateLabels();
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();

        prepareDeck(cardSize);
    }

    @FXML
    private void returnToMenu(ActionEvent event) {
        if (timer != null)
            timer.stop();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("MenuView.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- Power Ups ---
    @FXML
    private void usePeek() {
        SoundManager.playPowerUp();
        peekButton.setDisable(true);
        updateMascot("PEEK");
        for (Card c : cards) {
            if (!c.isMatched() && !c.isFlipped())
                c.flip();
        }
        PauseTransition pause = new PauseTransition(Duration.seconds(2));
        pause.setOnFinished(e -> {
            for (Card c : cards) {
                if (!c.isMatched() && c.isFlipped())
                    c.flip();
            }
        });
        pause.play();
    }

    @FXML
    private void useShuffle() {
        SoundManager.playPowerUp();
        shuffleButton.setDisable(true);
        updateMascot("SHUFFLE");

        List<Card> unmatched = new ArrayList<>();
        List<Integer> indices = new ArrayList<>();

        for (int i = 0; i < cards.size(); i++) {
            if (!cards.get(i).isMatched()) {
                unmatched.add(cards.get(i));
                indices.add(i);
            }
        }
        Collections.shuffle(unmatched);
        gameGrid.getChildren().removeAll(unmatched);

        for (int i = 0; i < unmatched.size(); i++) {
            Card c = unmatched.get(i);
            if (c.isFlipped())
                c.flip();
            int idx = indices.get(i);
            gameGrid.add(c, idx % cols, idx / cols); // Recalculate based on NEW dynamic cols
            cards.set(indices.get(i), c);
        }
    }

    @FXML
    private void useExtraTime() {
        SoundManager.playPowerUp();
        timeButton.setDisable(true);
        timeRemaining += 15;
        timerLabel.getStyleClass().remove("critical-time");
        updateMascot("HAPPY");
        updateLabels();
    }

    // --- Core Logic ---
    private void prepareDeck(double cardSize) {
        gameGrid.getChildren().clear();
        cards = new ArrayList<>();

        // Expanded Assets for Levels
        String[] emojis = {
                "🐱", "🌸", "🌼", "🐰", "💄", "👗", "👜", "🎀",
                "🍦", "🍭", "🧸", "🦄", "🌙", "⭐", "🌈", "🍓", "🍒", "💎"
        };

        Image backImg = loadImage("assets/card_back.png");
        // We only have images for first few, others use emoji fallback in Card.java
        Image catImg = loadImage("assets/cat.png");
        Image sakuraImg = loadImage("assets/sakura.png");
        Image daisyImg = loadImage("assets/daisy.png");

        for (int i = 0; i < totalPairs; i++) {
            String e = emojis[i % emojis.length];
            Image img = null;
            // Map known images
            if (i == 0)
                img = catImg;
            if (i == 1)
                img = sakuraImg;
            if (i == 2)
                img = daisyImg;

            addPair("pair_" + i, img, e, backImg, cardSize);
        }

        Collections.shuffle(cards);

        // Dynamic Grid Sizing
        gameGrid.getChildren().clear(); // redundant safety
        gameGrid.setHgap(10);
        gameGrid.setVgap(10);
        for (int i = 0; i < cards.size(); i++) {
            Card c = cards.get(i);
            int r = i / cols;
            int c_idx = i % cols;
            gameGrid.add(c, c_idx, r);
        }
    }

    private void addPair(String id, Image img, String emoji, Image backImg, double cardSize) {
        cards.add(new Card(id, img, backImg, emoji, this, cardSize));
        cards.add(new Card(id, img, backImg, emoji, this, cardSize));
    }

    private Image loadImage(String path) {
        try {
            InputStream is = getClass().getResourceAsStream(path);
            if (is == null)
                return null;
            return new Image(is);
        } catch (Exception e) {
            return null;
        }
    }

    public void onCardFlip(Card card) {
        SoundManager.playFlip();
        if (firstCard == null) {
            firstCard = card;
            updateMascot("THINK");
        } else if (secondCard == null && card != firstCard) {
            secondCard = card;
            processingInput = true;
            checkForMatch();
        }
    }

    private void checkForMatch() {
        if (firstCard.getCardId().equals(secondCard.getCardId())) {
            try {
                matchesFound++;
                comboStreak++;
                score += (100 * (1.0 + comboStreak * 0.5));

                SoundManager.playMatch();
                updateMascot("MATCH");
                if (rootPane != null) {
                    ParticleSystem.spawnSparkles(rootPane, firstCard.getLayoutX() + 300, firstCard.getLayoutY() + 200);
                    ParticleSystem.spawnHeart(rootPane, firstCard.getLayoutX() + 300, firstCard.getLayoutY() + 150);
                }
            } catch (Exception e) {
            }

            firstCard.setMatched(true);
            secondCard.setMatched(true);
            resetTurn();

            if (matchesFound >= totalPairs) {
                gameOver(true);
            }
        } else {
            comboStreak = 0;
            SoundManager.playError();
            updateMascot("ERROR");

            PauseTransition pause = new PauseTransition(Duration.seconds(1));
            pause.setOnFinished(e -> {
                firstCard.reset();
                secondCard.reset();
                resetTurn();
                updateMascot("IDLE");
            });
            pause.play();
        }
        updateLabels();
    }

    private void resetTurn() {
        firstCard = null;
        secondCard = null;
        processingInput = false;
    }

    private void gameOver(boolean won) {
        timer.stop();
        if (won) {
            SoundManager.playWin();
            updateMascot("WIN");

            if (currentLevel < 5) {
                // Next Level Logic
                scoreLabel.setText("Niveau complété ! Passage au niveau " + (currentLevel + 1) + "...");

                PauseTransition nextLvl = new PauseTransition(Duration.seconds(3));
                nextLvl.setOnFinished(e -> {
                    currentLevel++;
                    startLevel();
                });
                nextLvl.play();
            } else {
                scoreLabel.setText("Félicitations ! Vous avez bien fait ! 👑\nCongratulations! You did a great job! ✨");
                scoreLabel.setStyle("-fx-text-alignment: center;");
                mascotMessage.setText("Incroyable !! 🎉\nAmazing !! ✨");
                gameGrid.getChildren().clear(); // Clear grid for a cleaner final view
            }
        } else {
            SoundManager.playError();
            updateMascot("LOSE");
            scoreLabel.setText("Game Over. Score: " + score);
        }
        gameGrid.setDisable(won && currentLevel >= 5); // Disable if full won, otherwise keep active for transition
    }

    private void updateLabels() {
        scoreLabel.setText("Lvl " + currentLevel + " | Score: " + score
                + (comboStreak > 1 ? " 🔥x" + (1 + comboStreak * 0.5) : ""));
        if (isChallengeMode)
            timerLabel.setText("Time: " + timeRemaining + "s");
        else
            timerLabel.setText("Time: " + secondsElapsed + "s");
    }

    // --- Mascot Logic ---
    private void updateMascot(String state) {
        if (mascotLabel == null)
            return;

        switch (state) {
            case "IDLE":
                mascotLabel.setText("🐱");
                mascotMessage.setText("Good Luck!");
                break;
            case "THINK":
                mascotLabel.setText("🤔");
                mascotMessage.setText("Hmm...");
                break;
            case "MATCH":
                mascotLabel.setText("😻");
                mascotMessage.setText(getRandomPraise());
                break;
            case "ERROR":
                mascotLabel.setText("😿");
                mascotMessage.setText("Oops!");
                break;
            case "WIN":
                mascotLabel.setText("🦄");
                mascotMessage.setText("Amazing!!");
                break;
            case "LOSE":
                mascotLabel.setText("😭");
                mascotMessage.setText("Try Again!");
                break;
            case "PANIC":
                mascotLabel.setText("🙀");
                mascotMessage.setText("Hurry!!");
                break;
            case "PEEK":
                mascotLabel.setText("👀");
                mascotMessage.setText("I see all!");
                break;
            case "SHUFFLE":
                mascotLabel.setText("🌀");
                mascotMessage.setText("Mixing!");
                break;
            case "HAPPY":
                mascotLabel.setText("😸");
                mascotMessage.setText("Yay!");
                break;
        }
    }

    private String getRandomPraise() {
        String[] phrases = { "Wow!", "Super!", "Nice!", "Kawaii!", "Great!" };
        return phrases[(int) (Math.random() * phrases.length)];
    }

    public boolean isProcessingInput() {
        return processingInput;
    }
}

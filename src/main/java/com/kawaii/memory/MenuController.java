package com.kawaii.memory;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Slider;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.event.ActionEvent;
import java.io.IOException;

public class MenuController {

    @FXML private Slider volumeSlider;

    @FXML
    public void initialize() {
        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            SoundManager.setVolume(newVal.doubleValue());
        });
        
        // Start Music
        SoundManager.startBackgroundMusic();
    }

    @FXML
    private void startRelax(ActionEvent event) {
        startGame(event, false);
    }

    @FXML
    private void startChallenge(ActionEvent event) {
        startGame(event, true);
    }

    private void startGame(ActionEvent event, boolean isChallengeMode) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("GameView.fxml"));
            Parent root = loader.load();
            
            GameController controller = loader.getController();
            controller.setGameMode(isChallengeMode);

            Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root, 800, 750);
            
             // Load CSS always
            String css = getClass().getResource("styles.css").toExternalForm();
            scene.getStylesheets().add(css);
            
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

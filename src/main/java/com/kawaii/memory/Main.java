package com.kawaii.memory;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("MenuView.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 800, 750);

        String css = Main.class.getResource("styles.css").toExternalForm();
        scene.getStylesheets().add(css);

        stage.setTitle("Kawaii Memory Game");

        // Set icon if available, otherwise just skip
        try {
            stage.getIcons().add(new Image(Main.class.getResourceAsStream("assets/sakura.png")));
        } catch (Exception e) {
            // no icon, optional
        }

        stage.setScene(scene);
        stage.setResizable(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}

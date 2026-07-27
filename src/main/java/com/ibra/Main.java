package com.ibra;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        stage.getIcons().add(
                new Image(getClass().getResourceAsStream("/icons/youtube.ico"))
        );

        stage.setTitle("YouTube Downloader Pro");

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view.fxml")
        );

        Scene scene = new Scene(loader.load());

        scene.getStylesheets().add(
                getClass().getResource("/style.css").toExternalForm()
        );

        stage.setTitle("YouTube Downloader Pro");

        try {
            stage.getIcons().add(
                    new Image(getClass().getResourceAsStream("/youtube.png"))
            );
        } catch (Exception ignored) {
            // Ignore si l'icône n'existe pas
        }

        stage.setMinWidth(900);
        stage.setMinHeight(700);

        stage.setScene(scene);
        stage.show();
    }


    public static void main(String[] args) {
        launch(args);
    }
}
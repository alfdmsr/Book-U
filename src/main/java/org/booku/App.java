package org.booku;

/**
 * Hello world!
 *
 */

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;

import java.io.IOException;
import java.util.Objects;
import java.net.URL;



public class App extends Application {
    @Override
    public void start(Stage stage) throws  Exception {

        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/org/booku/ui/view/login-view.fxml")));

            Scene scene = new Scene(root);

            stage.setTitle("Book-U -  Login");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

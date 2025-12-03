package booku.ui.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import javax.imageio.IIOException;
import java.io.IOException;

public class WelcomeController {

    @FXML
    private Button loginButton;

    @FXML
    private Button registerButton;

    @FXML
    private Button guestButton;

//    method ketika user menekan tombol masuk
    @FXML
    protected void handleLoginButtonAction(ActionEvent event) {
        switchToView(event, "/booku/ui/views/login-view.fxml", "Book-U - Masuk");
    }

//    method ketika user menekan tombol daftar
    @FXML
    protected void handleRegisterButtonAction(ActionEvent event) {
        switchToView(event, "/booku/ui/views/register-view.fxml", "Book-U - Daftar");
    }

    @FXML
    protected void handleGuestButtonAction(ActionEvent event) {
        showAlert(Alert.AlertType.INFORMATION, "Mode Tamu", "Anda masuk sebagai Tamu. Fitur melihat-lihat buku ini akan segera hadir! Staytune yaa :)");
    }

    private void switchToView(ActionEvent event, String fxmlPath, String title) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle(title);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Tidak dapat memuat layar Tamu!");
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}

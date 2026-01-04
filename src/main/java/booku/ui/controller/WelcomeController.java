package booku.ui.controller;

import booku.util.NavigationHelper;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.io.IOException;

public class WelcomeController {

    @FXML private Button loginButton;
    @FXML private Button registerButton;
    @FXML private Button guestButton;

    // Method ketika user menekan tombol masuk (Sudah pakai Helper -> Aman)
    @FXML
    protected void handleLoginButtonAction(ActionEvent event) {
        NavigationHelper.switchScene(event, "/booku/ui/views/login-view.fxml", "Book-U - Masuk");
    }

    // Method ketika user menekan tombol daftar (Sudah pakai Helper -> Aman)
    @FXML
    protected void handleRegisterButtonAction(ActionEvent event) {
        NavigationHelper.switchScene(event, "/booku/ui/views/register-view.fxml", "Book-U - Daftar");
    }

    // Method Tamu (Manual karena butuh setGuestMode)
    @FXML
    protected void handleGuestButtonAction(ActionEvent event) {

        try {
            // 1. Load FXML Dashboard
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/booku/ui/views/dashboard-view.fxml"));
            Parent root = loader.load();

            // 2. Set Mode Tamu di Controller
            DashboardController dashboardController = loader.getController();
            dashboardController.setGuestMode();

            // 3. Ambil Stage yang sedang aktif
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            // 4. Ganti Scene
            stage.setScene(new Scene(root));
            stage.setTitle("Book-U - Mode Tamu");

            // 5. --- TRIK RAHASIA AGAR TETAP FULL SCREEN ---
            // Kita matikan dulu, lalu nyalakan lagi untuk memancing refresh layout
            stage.setMaximized(false);
            stage.setMaximized(true);
            // ---------------------------------------------

            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal memuat dashboard tamu.");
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
package booku.ui.controller;

import booku.model.Pengguna;
import booku.service.PenggunaService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    // --- Elemen-elemen UI dari FXML ---
    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Hyperlink forgotPasswordLink;

    @FXML
    private Hyperlink registerLink;

    private final PenggunaService penggunaService = new PenggunaService();

    @FXML
    protected void handleLoginButtonAction(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        // Validasi input sederhana
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Login Gagal", "Username dan password harus diisi!");
            return;
        }
        Pengguna loggedInUser = penggunaService.login(username, password);

        if (loggedInUser != null) {
            // Login berhasil
            showAlert(Alert.AlertType.INFORMATION, "Login Berhasil", "Selamat datang, " + loggedInUser.getNamaLengkap() + "!");
            // TODO: Di sini nanti akan pindah ke layar Dashboard
            System.out.println("Pengguna yang login: " + loggedInUser);
        } else {
            showAlert(Alert.AlertType.ERROR, "Login Gagal", "Username atau password salah.");
        }
    }

    @FXML
    protected void handleForgotPasswordLinkAction(ActionEvent event) {
        // fitur masih dalam tahap pengembangan
        showAlert(Alert.AlertType.INFORMATION, "Info", "Fitur 'Lupa Kata Sandi' masih dalam tahap pengembangan! Staytune yaa hehe:).");
    }

    @FXML
    protected void handleRegisterLinkAction(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/booku/ui/views/register-view.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Book-U - Daftar");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Tidak dapat memuat layar registrasi!");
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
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
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class RegisterController {

    @FXML
    private TextField namaLengkapField;

    @FXML
    private TextField usernameField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField nimField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField konfirmasiField;

    @FXML
    private Button registerButton;

    @FXML
    private Button backButton;

    private final PenggunaService penggunaService = new PenggunaService();

    @FXML
    protected void handleRegisterButtonAction(ActionEvent event) {
        String nama = namaLengkapField.getText();
        String username = usernameField.getText();
        String email = emailField.getText();
        String nim = nimField.getText();
        String password = passwordField.getText();
        String konfirmasiPassword = konfirmasiField.getText();

        if (nama.isEmpty() || username.isEmpty() || email.isEmpty() || nim.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Registrasi Gagal", "Pastikan semua kolom harus diisi!");
            return;
        }
        if (!password.equals(konfirmasiPassword)) {
            showAlert(Alert.AlertType.ERROR, "Registrasi Gagal", "Kata Sandi dan Konfirmasi Kata Sandi tidak cocok!");
            return;
        }

//        membuat objek pengguna baru
        Pengguna penggunaBaru = new Pengguna();
        penggunaBaru.setNamaLengkap(nama);
        penggunaBaru.setEmail(email);
        penggunaBaru.setNim(nim);
        penggunaBaru.setUsername(username);
        penggunaBaru.setPeran("Mahasiswa");

        boolean isRegistered = penggunaService.register(penggunaBaru, password);

        if (isRegistered) {
            showAlert(Alert.AlertType.INFORMATION, "Registrasi Berhasil", "Akun Anda berhasil dibuat! Silakan login!");
            switchToLoginView(event);
        } else {
            showAlert(Alert.AlertType.ERROR, "Registrasi Gagal", "Terjadi kesalahan!");
        }
    }

    @FXML
    protected void handleBackButtonAction(ActionEvent event) {
        switchToLoginView(event);
    }

//    method untuk membersihkan semua input dalam form registrasi
    private void clearFromFields() {
        namaLengkapField.clear();
        usernameField.clear();
        emailField.clear();
        nimField.clear();
        passwordField.clear();
        konfirmasiField.clear();
    }

    private void switchToLoginView(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/booku/ui/views/login-view.fxml"));

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Book-U - Masuk");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Tidak dapat memuat layar login!");
        }
    }

    private void  showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setContentText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

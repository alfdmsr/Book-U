package booku.ui.controller;

import booku.dao.PenggunaDAO;
import booku.model.Pengguna;
import booku.util.AlertHelper;
import booku.util.NavigationHelper; // Import Helper Ajaib

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Hyperlink forgotPasswordLink;
    @FXML private Hyperlink registerLink;

    @FXML
    protected void handleLoginButtonAction(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        // VALIDASI 1: Cek field kosong
        if (username.isEmpty() || password.isEmpty()) {
            AlertHelper.showAlert("Input Kosong", "Username dan password tidak boleh kosong!");
            return;
        }

        PenggunaDAO penggunaDAO = new PenggunaDAO();
        Pengguna pengguna = penggunaDAO.findByUsername(username);

        // LOGIKA LOGIN
        if (pengguna != null && org.mindrot.jbcrypt.BCrypt.checkpw(password, pengguna.getPasswordHash())) {

            // --- PERBAIKAN BUG LOGIN DIBLOKIR ---
            // Cek status aktif (boolean) dari database
            if (!pengguna.isActive()) {
                AlertHelper.showAlert("Akses Ditolak",
                        "Maaf, akun Anda telah DINONAKTIFKAN/DIBLOKIR oleh Admin.\n\nSilakan hubungi administrator untuk info lebih lanjut.");
                return; // STOP! Jangan lanjut ke dashboard.
            }
            // -------------------------------------

            try {
                if (pengguna.isAdmin()) {
                    // --- ADMIN ---
                    NavigationHelper.switchScene(event, "/booku/ui/views/admin-dashboard-view.fxml", "Book-U - Dashboard Admin");

                } else {
                    // --- USER BIASA ---
                    FXMLLoader userLoader = new FXMLLoader(getClass().getResource("/booku/ui/views/dashboard-view.fxml"));
                    Parent userRoot = userLoader.load();

                    DashboardController userController = userLoader.getController();
                    Stage currentStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();

                    userController.setPrimaryStage(currentStage);
                    userController.setUserData(pengguna);

                    Scene userScene = new Scene(userRoot);
                    currentStage.setScene(userScene);
                    currentStage.setTitle("Book-U - Dashboard");

                    currentStage.setMaximized(false);
                    currentStage.setMaximized(true);

                    currentStage.show();
                }

            } catch (IOException e) {
                e.printStackTrace();
                AlertHelper.showAlert("System Error", "Tidak dapat memuat dashboard. Hubungi Admin.");
            }

        } else {
            AlertHelper.showAlert("Login Gagal", "Username atau password salah. Silakan coba lagi.");
        }
    }

    @FXML
    protected void handleForgotPasswordLinkAction(ActionEvent event) {
        AlertHelper.showAlert("Segera Hadir", "Fitur 'Lupa Kata Sandi' masih dalam tahap pengembangan!");
    }

    @FXML
    protected void handleRegisterLinkAction(ActionEvent event) {
        // --- REGISTER: Pake Helper biar konsisten Full Screen ---
        NavigationHelper.switchScene(event, "/booku/ui/views/register-view.fxml", "Book-U - Daftar");
    }
}
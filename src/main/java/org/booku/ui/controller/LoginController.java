package org.booku.ui.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import org.booku.dao.PenggunaDAO;
import org.booku.dao.impl.PenggunaDAOImpl;
import org.booku.model.Pengguna;

import java.io.IOException;

public class LoginController {

    // Hubungkan dengan komponen di FXML
    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    // Buat instance dari DAO
    private final PenggunaDAO penggunaDAO = new PenggunaDAOImpl();

    // Method ini akan dipanggil saat tombol login diklik
    @FXML
    protected void handleLoginButtonAction(ActionEvent event) {
        // Ambil text dari field username dan password
        String username = usernameField.getText();
        String password = passwordField.getText();

        System.out.println("Mencoba login dengan username: " + username);

        // Cari pengguna di database berdasarkan username
        Pengguna pengguna = penggunaDAO.findByUsername(username);

        if (pengguna != null) {
            // Jika pengguna ditemukan, periksa passwordnya
            // PERINGATAN: Ini adalah perbandingan password plain-text, hanya untuk tes!
            // Nanti kita akan perbaiki dengan sistem hashing.
            if (pengguna.getPassword().equals(password)) {
                // Jika password cocok
                showAlert(Alert.AlertType.INFORMATION, "Login Berhasil", "Selamat datang, " + pengguna.getUsername() + "!");
                System.out.println("Login berhasil untuk user: " + username);
                // Di sini nanti kamu akan pindah ke halaman dashboard
            } else {
                // Jika password tidak cocok
                showAlert(Alert.AlertType.ERROR, "Login Gagal", "Username atau Password salah!");
                System.out.println("Login gagal: password salah untuk user: " + username);
            }
        } else {
            // Jika pengguna tidak ditemukan di database
            showAlert(Alert.AlertType.ERROR, "Login Gagal", "Username atau Password salah!");
            System.out.println("Login gagal: user tidak ditemukan dengan username: " + username);
        }
    }

    @FXML
    protected void onRegisterlabelClick(javafx.scene.input.MouseEvent event) {
        try {
            //FXMLLoader loader = new FXMLLoader(getClass().getResource("ui/view/register-view.fxml"));
            Parent root = FXMLLoader.load(getClass().getResource("/org/booku/ui/view/register-view.fxml"));

            Stage registerStage = new Stage();
            registerStage.setTitle("Registrasi Akun Baru");
            registerStage.setScene(new Scene(root));

            registerStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Tidak dapat membuka halaman registrasi!");
        }
    }

    // Method utilitas untuk menampilkan jendela peringatan (Alert)
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

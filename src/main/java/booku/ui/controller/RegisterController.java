package booku.ui.controller;

import booku.model.Pengguna;
import booku.service.PenggunaService;
import booku.util.AlertHelper;
import booku.util.NavigationHelper; // Import Helper Ajaib Kita

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class RegisterController {

    @FXML private TextField namaLengkapField;
    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private TextField nimField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField konfirmasiField;
    @FXML private Button registerButton;
    @FXML private Hyperlink backButton;

    private final PenggunaService penggunaService = new PenggunaService();

    @FXML
    protected void handleRegisterButtonAction(ActionEvent event) {
        String nama = namaLengkapField.getText();
        String username = usernameField.getText();
        String email = emailField.getText();
        String nim = nimField.getText();
        String password = passwordField.getText();
        String konfirmasiPassword = konfirmasiField.getText();

        // VALIDASI 1: Cek Kolom Kosong
        if (nama.isEmpty() || username.isEmpty() || email.isEmpty() || nim.isEmpty() || password.isEmpty()) {
            AlertHelper.showAlert("Data Tidak Lengkap", "Pastikan semua kolom telah diisi dengan benar.");
            return;
        }

        // --- PERBAIKAN BUG: CEK PANJANG PASSWORD ---
        // VALIDASI 2: Cek Minimal 8 Karakter
        if (password.length() < 8) {
            AlertHelper.showAlert("Password Terlalu Pendek", "Demi keamanan, kata sandi harus terdiri dari minimal 8 karakter!");
            return; // Stop proses di sini
        }
        // --------------------------------------------

        // VALIDASI 3: Cek Kesamaan Password
        if (!password.equals(konfirmasiPassword)) {
            AlertHelper.showAlert("Password Tidak Cocok", "Kata Sandi dan Konfirmasi Kata Sandi harus sama.");
            return;
        }

        // PROSES REGISTRASI
        Pengguna penggunaBaru = new Pengguna();
        penggunaBaru.setNamaLengkap(nama);
        penggunaBaru.setEmail(email);
        penggunaBaru.setNim(nim);
        penggunaBaru.setUsername(username);
        penggunaBaru.setPeran("Mahasiswa");

        boolean isRegistered = penggunaService.register(penggunaBaru, password);

        if (isRegistered) {
            AlertHelper.showAlert("Registrasi Berhasil!", "Akun Anda berhasil dibuat. Silakan login untuk melanjutkan.");

            // --- GANTI KE LOGIN PAKAI HELPER (Full Screen Aman) ---
            NavigationHelper.switchScene(event, "/booku/ui/views/login-view.fxml", "Book-U - Masuk");
        } else {
            AlertHelper.showAlert("Registrasi Gagal", "Terjadi kesalahan saat menyimpan data. Coba gunakan username/email lain.");
        }
    }

    @FXML
    protected void handleBackButtonAction(ActionEvent event) {
        // --- TOMBOL KEMBALI JUGA PAKAI HELPER ---
        NavigationHelper.switchScene(event, "/booku/ui/views/login-view.fxml", "Book-U - Masuk");
    }

}
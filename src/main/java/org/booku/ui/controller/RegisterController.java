package org.booku.ui.controller;


import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import org.booku.dao.PenggunaDAO;
import org.booku.dao.impl.PenggunaDAOImpl;
import org.booku.model.Pengguna;


public class RegisterController {

    @FXML
    private TextField namaLengkapField;

    @FXML
    private  TextField usernameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField konfirmasiPasswordField;

    @FXML
    protected  void onRegisterButtonClick(ActionEvent event) {
        // logika sementara
        String nama = namaLengkapField.getText();
        String username = usernameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();
        String konfirmasi = konfirmasiPasswordField.getText();

        System.out.println("Data Registrasi: ");
        System.out.println("Nama: " + nama);
        System.out.println("Username: " + username);
        System.out.println("Email: " + email);
        System.out.println("Password: " + password);
        System.out.println("Konfirmasi: " + konfirmasi);

        showAlert(Alert.AlertType.INFORMATION, "Registrasi Berhasil", "Akun untuk " + username + " berhasil dibuat!");
    }

    // method  untuk menampilkan alert
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

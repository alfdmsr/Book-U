package booku.ui.controller;

import booku.model.Pengguna;
import booku.util.AlertHelper; // Import AlertHelper

import javafx.application.Platform; // Untuk thread UI
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class EditProfilDialogController {

    @FXML private TextField namaLengkapField;
    @FXML private TextField emailField;
    @FXML private TextField nimField;
    @FXML private Button simpanButton;
    @FXML private Button batalButton;

    private Stage dialogStage;
    private Pengguna pengguna;
    private boolean okClicked = false;

    // Variabel untuk fitur geser jendela (Draggable)
    private double xOffset = 0;
    private double yOffset = 0;

//    ini untuk mengatur inisialisasi awal
    @FXML
    private void initialize() {
        // Menunggu sampai scene terbentuk sempurna
        Platform.runLater(() -> {
            if (namaLengkapField.getScene() != null) {
                Node root = namaLengkapField.getScene().getRoot();

                // Saat mouse ditekan, simpan posisi kursor
                root.setOnMousePressed(event -> {
                    xOffset = event.getSceneX();
                    yOffset = event.getSceneY();
                });

                // Saat mouse digeser, pindahkan window
                root.setOnMouseDragged(event -> {
                    if (dialogStage == null) {
                        dialogStage = (Stage) root.getScene().getWindow();
                    }
                    dialogStage.setX(event.getScreenX() - xOffset);
                    dialogStage.setY(event.getScreenY() - yOffset);
                });
            }
        });
    }

//    ini untuk mengatur dialog
    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

//    ini untuk mengatur pengguna
    public void setPengguna(Pengguna pengguna) {
        this.pengguna = pengguna;

        namaLengkapField.setText(pengguna.getNamaLengkap());
        emailField.setText(pengguna.getEmail());
        nimField.setText(pengguna.getNim());
    }

    public boolean isOkClicked() {
        return okClicked;
    }

//    ini untuk mengatur aksi simpan
    @FXML
    private void handleSimpanAction() {
        if (isInputValid()) {
            // Update data pengguna dengan nilai dari field
            pengguna.setNamaLengkap(namaLengkapField.getText());
            pengguna.setEmail(emailField.getText());
            pengguna.setNim(nimField.getText());

            okClicked = true;
            dialogStage.close();
        }
    }

//    ini untuk mengatur tombol batal
    @FXML
    private void handleBatalAction(ActionEvent event) {
        // Menutup dialog dengan aman
        if (dialogStage != null) {
            dialogStage.close();
        } else {
            ((Stage)((Node)event.getSource()).getScene().getWindow()).close();
        }
    }

//    ini logika untuk mengecek pada bagian input apakah valid atau tidak
    private boolean isInputValid() {
        StringBuilder errorMessage = new StringBuilder();

        if (namaLengkapField.getText() == null || namaLengkapField.getText().trim().isEmpty()) {
            errorMessage.append("• Nama Lengkap tidak boleh kosong.\n");
        }

        if (emailField.getText() == null || emailField.getText().trim().isEmpty()) {
            errorMessage.append("• Email tidak boleh kosong.\n");
        } else {
            // Validasi email sederhana
            if (!emailField.getText().contains("@") || !emailField.getText().contains(".")) {
                errorMessage.append("• Format email tidak valid (harus mengandung '@' dan '.').\n");
            }
        }

        if (nimField.getText() == null || nimField.getText().trim().isEmpty()) {
            errorMessage.append("• NIM tidak boleh kosong.\n");
        }

        if (errorMessage.length() == 0) {
            return true;
        } else {
            // Tampilkan alert error menggunakan AlertHelper
            AlertHelper.showAlert("Input Tidak Valid", errorMessage.toString());
            return false;
        }
    }
}
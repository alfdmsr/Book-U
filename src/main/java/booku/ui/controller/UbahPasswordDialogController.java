package booku.ui.controller;

import booku.model.Pengguna;
import booku.util.AlertHelper;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;
import org.mindrot.jbcrypt.BCrypt;

public class UbahPasswordDialogController {

    @FXML private PasswordField passwordLamaField;
    @FXML private PasswordField passwordBaruField;
    @FXML private PasswordField konfirmasiPasswordField;
    @FXML private Button simpanButton;
    @FXML private Button batalButton;

    private Stage dialogStage;
    private Pengguna pengguna;
    private boolean okClicked = false;

    // Variabel untuk fitur geser jendela (Draggable)
    private double xOffset = 0;
    private double yOffset = 0;

    @FXML
    private void initialize() {
        // --- LOGIKA AGAR WINDOW BISA DIGESER (DRAGGABLE) ---
        // Menunggu sampai scene terbentuk sempurna
        Platform.runLater(() -> {
            if (passwordLamaField.getScene() != null) {
                Node root = passwordLamaField.getScene().getRoot();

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

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setPengguna(Pengguna pengguna) {
        this.pengguna = pengguna;
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    @FXML
    private void handleSimpanAction() {
        if (isInputValid()) {
            // Hash password baru dengan BCrypt
            String hashedPassword = BCrypt.hashpw(passwordBaruField.getText(), BCrypt.gensalt());

            // Update password hash di objek pengguna
            pengguna.setPasswordHash(hashedPassword);

            okClicked = true;
            dialogStage.close();
        }
    }

    @FXML
    private void handleBatalAction(ActionEvent event) {
        // Menutup dialog
        if (dialogStage != null) {
            dialogStage.close();
        } else {
            // Fallback jika dialogStage null
            ((Stage)((Node)event.getSource()).getScene().getWindow()).close();
        }
    }

    private boolean isInputValid() {
        StringBuilder errorMessage = new StringBuilder();

        // 1. Cek Kekosongan
        if (passwordLamaField.getText() == null || passwordLamaField.getText().trim().isEmpty()) {
            errorMessage.append("• Password lama harus diisi.\n");
        }
        if (passwordBaruField.getText() == null || passwordBaruField.getText().trim().isEmpty()) {
            errorMessage.append("• Password baru harus diisi.\n");
        }
        if (konfirmasiPasswordField.getText() == null || konfirmasiPasswordField.getText().trim().isEmpty()) {
            errorMessage.append("• Konfirmasi password harus diisi.\n");
        }

        // 2. Cek Kesesuaian Password Baru
        if (!passwordBaruField.getText().equals(konfirmasiPasswordField.getText())) {
            errorMessage.append("• Password baru dan konfirmasi tidak cocok.\n");
        }

        // 3. Validasi Password Lama (Database Check)
        // Hanya cek jika password lama diisi (untuk menghindari error BCrypt pada string kosong)
        if (passwordLamaField.getText() != null && !passwordLamaField.getText().trim().isEmpty()) {
            if (!BCrypt.checkpw(passwordLamaField.getText(), pengguna.getPasswordHash())) {
                errorMessage.append("• Password lama yang Anda masukkan salah.\n");
            }
        }

        if (errorMessage.length() == 0) {
            return true;
        } else {
            // Gunakan AlertHelper agar tampilan konsisten
            AlertHelper.showAlert("Input Tidak Valid", errorMessage.toString());
            return false;
        }
    }
}
package booku.ui.controller;

import booku.util.AlertHelper; // Import Alert Helper Modern

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

public class SetujuiPinjamanController {

    @FXML
    private TextArea replyMessageTextArea;

    @FXML
    private Button cancelButton;

    @FXML
    private Button sendButton;

    private Stage dialogStage;
    private boolean sendClicked = false;
    private String message;

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public boolean isSendClicked() {
        return sendClicked;
    }

    public String getMessage() {
        return message;
    }

//    ini untuk menghandel tombol kirim
    @FXML
    private void handleSendAction(ActionEvent event) {
        if (isInputValid()) {
            sendClicked = true;
            message = replyMessageTextArea.getText();
            dialogStage.close();
        }
    }

//    ini untuk menghandel tombol batal
    @FXML
    private void handleCancelAction(ActionEvent event) {
        if (dialogStage != null) {
            dialogStage.close();
        }
    }

//    ini untuk validasi input
    private boolean isInputValid() {
        String input = replyMessageTextArea.getText();

        // Validasi: Pesan tidak boleh kosong
        if (input == null || input.trim().isEmpty()) {
            // Menggunakan AlertHelper agar tampilannya modern
            AlertHelper.showAlert("Input Kosong", "Mohon tulis pesan balasan untuk peminjam (misal: Lokasi pertemuan).");
            return false;
        }

        return true;
    }
}
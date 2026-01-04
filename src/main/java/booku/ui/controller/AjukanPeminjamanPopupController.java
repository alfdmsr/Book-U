package booku.ui.controller;

import booku.model.Buku;
import booku.model.Pengguna;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

public class AjukanPeminjamanPopupController {

    @FXML
    private Label bookTitleLabel;

    @FXML
    private Label pointsLabel;

    @FXML
    private TextArea messageTextArea;

    private Stage dialogStage;
    private Buku buku;
    private Pengguna user;
    private boolean sendClicked = false;

    @FXML
    private void initialize() {

    }

    public void setDialogData(Stage dialogStage, Buku buku, Pengguna user) {
        this.dialogStage = dialogStage;
        this.buku = buku;
        this.user = user;

        // Tampilkan informasi buku dan poin
        bookTitleLabel.setText(buku.getJudul());
        pointsLabel.setText(buku.getPoinPerHari() + " Poin");
    }

//    untuk tombol kirim jika ditekan
    @FXML
    private void handleSendAction(ActionEvent event) {
        if (isInputValid()) {
            sendClicked = true;
            dialogStage.close();
        }
    }

//    untuk saat tombol "Batal" ditekan atau popup ditutup
    @FXML
    private void handleCancelAction(ActionEvent event) {
        dialogStage.close();
    }

//    untuk memeriksa apakah input yang dimasukkan sudah valid
    private boolean isInputValid() {
        String errorMessage = "";
        if (messageTextArea.getText() == null || messageTextArea.getText().trim().isEmpty()) {
            errorMessage += "Pesan tidak boleh kosong!\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            // Tampilkan alert error
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Input Tidak Valid");
            alert.setHeaderText(null);
            alert.setContentText(errorMessage);
            alert.showAndWait();
            return false;
        }
    }

//    untuk mengembalikan true jika tombol "Kirim" ditekan.
    public boolean isSendClicked() {
        return sendClicked;
    }

//    untuk mengembalikan pesan yang ditulis pengguna
    public String getMessage() {
        return messageTextArea.getText();
    }
}

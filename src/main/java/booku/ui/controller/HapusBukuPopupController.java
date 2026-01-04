package booku.ui.controller;

import booku.model.BukuDenganStatusDTO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class HapusBukuPopupController {

    @FXML private Text pesanLabel;
    @FXML private Button batalButton;
    @FXML private Button hapusButton;

    private Stage dialogStage;
    private boolean isConfirmed = false;

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }


    public void setBukuData(BukuDenganStatusDTO buku) {
        // Menggunakan getter yang pasti ada di DTO
        pesanLabel.setText("Apakah Anda yakin ingin menghapus buku \"" + buku.getJudul() + "\"?\n\nTindakan ini tidak dapat dibatalkan.");
    }


    public boolean isConfirmed() {
        return isConfirmed;
    }

    @FXML
    private void handleHapus(ActionEvent event) {
        isConfirmed = true;
        dialogStage.close();
    }

    @FXML
    private void handleBatal(ActionEvent event) {
        isConfirmed = false;
        dialogStage.close();
    }
}
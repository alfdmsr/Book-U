package booku.ui.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class SuksesPopupController {

    @FXML private Text pesanText;
    @FXML private Button okButton;

    private Stage dialogStage;

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setPesan(String pesan) {
        pesanText.setText(pesan);
    }

    @FXML
    private void handleOk(ActionEvent event) {
        if (dialogStage != null) {
            dialogStage.close();
        }
    }
}
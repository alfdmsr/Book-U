package booku.ui.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class KonfirmasiDialogController {

    @FXML private Label titleLabel;
    @FXML private Label messageLabel;
    @FXML private Button confirmButton;

    private Stage dialogStage;
    private boolean confirmed = false;
    private double xOffset = 0;
    private double yOffset = 0;

    @FXML
    private void initialize() {
        Platform.runLater(() -> {
            Node root = titleLabel.getScene().getRoot();
            root.setOnMousePressed(event -> {
                xOffset = event.getSceneX();
                yOffset = event.getSceneY();
            });
            root.setOnMouseDragged(event -> {
                dialogStage.setX(event.getScreenX() - xOffset);
                dialogStage.setY(event.getScreenY() - yOffset);
            });
        });
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setContent(String title, String message, String confirmText, boolean isDanger) {
        titleLabel.setText(title);
        messageLabel.setText(message);
        confirmButton.setText(confirmText);

        if (!isDanger) {
            confirmButton.getStyleClass().remove("button-danger");
            confirmButton.getStyleClass().add("primary-button");
        }
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    @FXML
    private void handleConfirmAction() {
        confirmed = true;
        dialogStage.close();
    }

    @FXML
    private void handleBatalAction() {
        dialogStage.close();
    }
}
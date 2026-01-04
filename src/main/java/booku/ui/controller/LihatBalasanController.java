package booku.ui.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

public class LihatBalasanController {

    @FXML
    private TextArea messageArea;

    // Method untuk menerima pesan dari DashboardController
    public void setMessage(String message) {
        if (message == null || message.trim().isEmpty()) {
            messageArea.setText("(Tidak ada pesan tambahan dari pemilik)");
        } else {
            messageArea.setText(message);
        }
    }

    // Satu method untuk menangani tombol "X" dan tombol "Oke" sekaligus
    @FXML
    private void handleCloseAction(ActionEvent event) {
        // Cara universal mengambil Stage dari tombol yang diklik
        Node source = (Node) event.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }
}
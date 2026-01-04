package booku.util;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

public class NavigationHelper {

//    ini untuk mengatur agar jendela fullscreen
    public static void switchScene(ActionEvent event, String fxmlPath, String title) {
        try {
            // 1. Load FXML
            FXMLLoader loader = new FXMLLoader(NavigationHelper.class.getResource(fxmlPath));
            Parent root = loader.load();

            // 2. Ambil Stage yang sedang aktif (JANGAN buat stage baru)
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            // 3. Set Scene baru
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle(title);

            // 4. TRIK RAHASIA: Paksa Maximized ulang
            // Kita set false dulu, baru true, untuk memancing refresh layout
            stage.setMaximized(false);
            stage.setMaximized(true);

            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error Navigasi", "Gagal memuat halaman: " + fxmlPath + "\n" + e.getMessage());
        }
    }

    private static void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
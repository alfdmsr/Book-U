package booku.util; // Atau package utilitas Anda

import booku.ui.controller.AlertController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import java.io.IOException;

public class AlertHelper {

    public static void showAlert(String title, String message) {
        try {
            // Load FXML
            FXMLLoader loader = new FXMLLoader(AlertHelper.class.getResource("/booku/ui/views/alertBox.fxml")); // Sesuaikan path!
            VBox page = loader.load();

            // Setup Stage (Window)
            Stage dialogStage = new Stage();
            dialogStage.initModality(Modality.APPLICATION_MODAL); // Block window belakangnya
            dialogStage.initStyle(StageStyle.TRANSPARENT); // Hilangkan baris judul default OS (Transparent)

            // Setup Scene dengan background transparent agar rounded corners terlihat
            Scene scene = new Scene(page);
            scene.setFill(Color.TRANSPARENT);
            dialogStage.setScene(scene);

            // Set Data ke Controller
            AlertController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setAlertInfo(title, message);

            // Tampilkan
            dialogStage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
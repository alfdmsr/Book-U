package booku.ui.controller;

import booku.model.PeminjamanDetailDTO;
import booku.service.PeminjamanService;
import booku.util.AlertHelper;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

public class DetailPermintaanController {

    @FXML private Label judulBukuLabel;
    @FXML private Label namaPeminjamLabel;
    @FXML private Label tanggalAjuanLabel;
    @FXML private TextArea pesanPeminjamArea;
    @FXML private Button tolakButton;
    @FXML private Button setujuiButton;

    private PeminjamanDetailDTO data;
    private PeminjamanService peminjamanService;
    private Consumer<Void> refreshCallback;

    public void setData(PeminjamanDetailDTO data) {
        this.data = data;
        populateUI();
    }

    public void setService(PeminjamanService service) {
        this.peminjamanService = service;
    }

    public void setRefreshCallback(Consumer<Void> callback) {
        this.refreshCallback = callback;
    }

    private void populateUI() {
        if (data != null) {
            judulBukuLabel.setText(data.getJudulBuku());
            namaPeminjamLabel.setText(data.getNamaPeminjam());
            pesanPeminjamArea.setText(data.getPesanAjuan());

            // --- FORMAT TANGGAL CANTIK ---
            if (data.getTanggalAjuan() != null) {
                // Mengubah format 2026-01-02 menjadi 02 Jan 2026 (Opsional)
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
                    tanggalAjuanLabel.setText(data.getTanggalAjuan().format(formatter));
                } catch (Exception e) {
                    tanggalAjuanLabel.setText(data.getTanggalAjuan().toString());
                }
            } else {
                tanggalAjuanLabel.setText("-");
            }
        }
    }

//    ini untuk mengatur tombol menolak
    @FXML
    private void handleTolakAction(ActionEvent event) {
        boolean success = peminjamanService.tolakPeminjaman(data.getIdPinjaman());
        if (success) {
            AlertHelper.showAlert("Berhasil", "Permintaan peminjaman telah ditolak.");
            closeWindow();
        } else {
            AlertHelper.showAlert("Gagal", "Terjadi kesalahan saat menolak peminjaman.");
        }
    }

//    ini untuk mengatur tombol setuju
    @FXML
    private void handleSetujuiAction(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/booku/ui/views/setuju-pinjaman-view.fxml"));
            Parent root = loader.load();

            SetujuiPinjamanController controller = loader.getController();

            // Setup Stage untuk Pop-up Balasan
            Stage dialogStage = new Stage();
            controller.setDialogStage(dialogStage);

            // --- BIKIN POP-UP BALASAN TRANSPARAN JUGA ---
            dialogStage.initStyle(StageStyle.TRANSPARENT);
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(setujuiButton.getScene().getWindow());

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT); // Agar rounded corner terlihat
            dialogStage.setScene(scene);

            dialogStage.showAndWait(); // Tunggu user mengetik balasan

            // Cek apakah user menekan kirim di pop-up balasan
            if (controller.isSendClicked()) {
                String pesanBalasan = controller.getMessage();
                boolean success = peminjamanService.setujuiPeminjaman(data.getIdPinjaman(), pesanBalasan);

                if (success) {
                    AlertHelper.showAlert("Berhasil", "Peminjaman disetujui! Status buku berubah menjadi dipinjam.");
                    closeWindow();
                } else {
                    AlertHelper.showAlert("Gagal", "Terjadi kesalahan saat menyetujui.");
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.showAlert("Error", "Gagal memuat jendela persetujuan.");
        }
    }

//    ini untuk menghandle tombol close
    @FXML
    private void handleCloseAction(ActionEvent event) {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) tolakButton.getScene().getWindow();
        stage.close();

        if (refreshCallback != null) {
            refreshCallback.accept(null);
        }
    }
}
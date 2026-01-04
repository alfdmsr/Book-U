package booku.ui.controller;

import booku.dao.DompetDAO;
import booku.model.Buku;
import booku.model.Pengguna;
import booku.service.PeminjamanService;
import booku.util.AlertHelper;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.scene.paint.Color;

import java.io.IOException;

public class DetailBukuController {

    @FXML private ImageView detailBookCover;
    @FXML private Label detailBookTitle;
    @FXML private Label detailBookAuthor;
    @FXML private Label detailBookOwner;
    @FXML private Label detailBookStatus;
    @FXML private Label detailBookPoints;
    @FXML private Label detailBookDescription;
    @FXML private Button requestLoanButton;

    private Buku currentBuku;
    private Pengguna loggedInUser;
    private PeminjamanService peminjamanService;
    private boolean isGuestMode = false;
    private Stage dialogStage;

    @FXML
    public void initialize() {
        this.peminjamanService = new PeminjamanService();
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    @FXML
    private void handleCloseButtonAction(ActionEvent event) {
        if (dialogStage != null) {
            dialogStage.close();
        }
    }

    public void setGuestMode() {
        this.isGuestMode = true;
    }

//    ini untuk mengatur data buku
    public void setBukuData(Buku buku, Pengguna pengguna) {
        this.currentBuku = buku;
        this.loggedInUser = pengguna;

        detailBookTitle.setText(buku.getJudul());
        detailBookAuthor.setText(buku.getPenulis());
        detailBookOwner.setText("@" + buku.getNamaPemilik());
        detailBookPoints.setText(buku.getPoinPerHari() + " POIN / Minggu");
        detailBookDescription.setText(buku.getDeskripsiKondisi());

        try {
            String fileName = buku.getFotoCoverPath();
            Image bookImage = null;
            if (fileName != null && !fileName.isEmpty()) {
                String imagePath = "/booku/ui/images/covers/" + fileName;
                try {
                    bookImage = new Image(getClass().getResource(imagePath).toExternalForm());
                } catch (Exception e) {
                    imagePath = "/booku/ui/images/" + fileName;
                    bookImage = new Image(getClass().getResource(imagePath).toExternalForm());
                }
            }
            if (bookImage != null && !bookImage.isError()) {
                detailBookCover.setImage(bookImage);
            }
        } catch (Exception e) {
            // Ignore
        }

        if ("Tersedia".equalsIgnoreCase(buku.getStatusPenawaran()) && buku.getStok() > 0) {
            detailBookStatus.setText("Tersedia");
            detailBookStatus.setStyle("-fx-text-fill: #2E7D32;");
        } else {
            detailBookStatus.setText("Tidak Tersedia");
            detailBookStatus.setStyle("-fx-text-fill: #D32F2F;");
        }

        boolean isBookOwner = (pengguna != null) && (buku.getIdPemilik() == pengguna.getIdPengguna());
        boolean isAvailable = "Tersedia".equalsIgnoreCase(buku.getStatusPenawaran()) && buku.getStok() > 0;

        if (isGuestMode) {
            requestLoanButton.setDisable(true);
            requestLoanButton.setText("Login untuk Pinjam");
        } else if (isBookOwner) {
            requestLoanButton.setDisable(true);
            requestLoanButton.setText("Buku Milik Anda");
        } else if (!isAvailable) {
            requestLoanButton.setDisable(true);
            requestLoanButton.setText("Stok Habis");
        } else {
            requestLoanButton.setDisable(false);
            requestLoanButton.setText("Ajukan Peminjaman");
        }
    }

//    ini method untuk mengatur permintaan peminjaman
    @FXML
    protected void handleRequestLoanAction(ActionEvent event) {
        if (loggedInUser == null) {
            AlertHelper.showAlert("Akses Ditolak", "Anda harus login terlebih dahulu.");
            return;
        }

        // --- SISTEM EKONOMI POIN: Validasi Saldo ---
        DompetDAO dompetDAO = new DompetDAO();
        int saldoSaya = dompetDAO.getSaldo(loggedInUser.getIdPengguna());
        int biayaBuku = currentBuku.getPoinPerHari(); // Asumsi biaya per peminjaman

        if (saldoSaya < biayaBuku) {
            // Jika poin kurang, tampilkan edukasi cara dapat poin
            AlertHelper.showAlert("Poin Tidak Cukup",
                    "Biaya pinjam: " + biayaBuku + " Poin\n" +
                            "Saldo Anda: " + saldoSaya + " Poin\n\n" +
                            "Tips: Saldo Anda kurang! Unggah dan pinjamkan koleksi buku Anda ke mahasiswa lain untuk mendapatkan poin tambahan.");
            return; // STOP: Jangan buka popup ajukan
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/booku/ui/views/ajukan-peminjaman-popup-view.fxml"));
            Parent root = loader.load();

            Stage confirmStage = new Stage();
            confirmStage.initModality(Modality.WINDOW_MODAL);
            confirmStage.initOwner(requestLoanButton.getScene().getWindow());
            confirmStage.initStyle(StageStyle.TRANSPARENT);

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            confirmStage.setScene(scene);

            AjukanPeminjamanPopupController controller = loader.getController();
            controller.setDialogData(confirmStage, currentBuku, loggedInUser);
            confirmStage.showAndWait();

            if (controller.isSendClicked()) {
                String pesan = controller.getMessage();
                boolean success = peminjamanService.ajukanPeminjaman(currentBuku.getIdBuku(), loggedInUser.getIdPengguna(), pesan);

                if (success) {
                    AlertHelper.showAlert("Berhasil!", "Permintaan peminjaman dikirim. Poin akan dipotong saat pemilik menyetujui.");
                    if (dialogStage != null) {
                        dialogStage.close();
                    }
                } else {
                    AlertHelper.showAlert("Gagal", "Gagal mengajukan peminjaman. Coba lagi nanti.");
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.showAlert("System Error", "Gagal memuat jendela konfirmasi.");
        }
    }
}
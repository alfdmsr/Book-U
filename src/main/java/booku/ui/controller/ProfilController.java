package booku.ui.controller;

import booku.dao.PenggunaDAO;
import booku.model.Pengguna;
import booku.util.AlertHelper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class ProfilController {

    // --- Komponen UI dari FXML ---
    @FXML private Label avatarLabel;
    @FXML private Label namaLengkapLabel;
    @FXML private Label namaPenggunaLabel;
    @FXML private Label emailLabel;
    @FXML private Label nimLabel;
    @FXML private Button ubahProfilButton;
    @FXML private Button ubahPasswordButton;

    // --- Logika Backend ---
    private PenggunaDAO penggunaDAO;
    private Pengguna currentUser;

    public void setUserData(Pengguna pengguna) {
        if (pengguna == null) {
            System.err.println("ProfilController menerima data null.");
            return;
        }

        this.currentUser = pengguna;
        penggunaDAO = new PenggunaDAO();
        Pengguna fullUserData = penggunaDAO.findById(pengguna.getIdPengguna());

        if (fullUserData != null) {
            tampilkanDataProfil(fullUserData);
        } else {
            System.err.println("Gagal mengambil data lengkap pengguna dari DB.");
        }
    }

    private void tampilkanDataProfil(Pengguna pengguna) {
        namaLengkapLabel.setText(pengguna.getNamaLengkap());
        namaPenggunaLabel.setText("@" + pengguna.getUsername());
        emailLabel.setText(pengguna.getEmail());
        nimLabel.setText(pengguna.getNim());

        if (pengguna.getNamaLengkap() != null && !pengguna.getNamaLengkap().isEmpty()) {
            String inisial = pengguna.getNamaLengkap().substring(0, 1).toUpperCase();
            avatarLabel.setText(inisial);
        } else {
            avatarLabel.setText("?");
        }
    }

    // --- Event Handlers ---

    @FXML
    protected void handleUbahProfilAction() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/booku/ui/views/edit-profil-dialog.fxml"));

            // 1. Gunakan Parent
            Parent page = loader.load();

            Stage dialogStage = new Stage();

            // 2. AKTIFKAN TRANSPARAN (HILANGKAN BORDER WINDOWS)
            dialogStage.initStyle(javafx.stage.StageStyle.TRANSPARENT);

            dialogStage.setTitle("Ubah Profil");
            dialogStage.setResizable(false);
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(ubahProfilButton.getScene().getWindow());

            Scene scene = new Scene(page);

            // 3. SET FILL TRANSPARAN
            scene.setFill(javafx.scene.paint.Color.TRANSPARENT);

            dialogStage.setScene(scene);

            EditProfilDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);

            PenggunaDAO dao = new PenggunaDAO();
            Pengguna currentPengguna = dao.findById(this.currentUser.getIdPengguna());
            controller.setPengguna(currentPengguna);

            dialogStage.showAndWait();

            if (controller.isOkClicked()) {
                Pengguna updatedPengguna = currentPengguna;
                PenggunaDAO penggunaDAO = new PenggunaDAO();
                boolean success = penggunaDAO.updateProfile(updatedPengguna);

                if (success) {
                    AlertHelper.showAlert("Berhasil", "Profil Anda berhasil diperbarui.");
                    setUserData(updatedPengguna);
                } else {
                    AlertHelper.showAlert("Gagal", "Tidak dapat memperbarui profil. Coba lagi.");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.showAlert("Error", "Tidak dapat memuat dialog ubah profil.");
        }
    }

//    ini untuk mengatur ubah password
    @FXML
    protected void handleUbahPasswordAction() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/booku/ui/views/ubah-password-dialog.fxml"));

            // 1. Gunakan 'Parent' agar tidak Error ClassCastException (karena root FXML adalah VBox)
            Parent page = loader.load();

            Stage dialogStage = new Stage();

            // 2. AKTIFKAN Baris ini untuk menghilangkan Border/Tombol Close Bawaan
            dialogStage.initStyle(javafx.stage.StageStyle.TRANSPARENT);

            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(ubahPasswordButton.getScene().getWindow());

            Scene scene = new Scene(page);

            // 3. Set Fill Transparan agar sudut membulat terlihat rapi
            scene.setFill(javafx.scene.paint.Color.TRANSPARENT);

            dialogStage.setScene(scene);

            // Setup Controller Dialog
            UbahPasswordDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);

            PenggunaDAO dao = new PenggunaDAO();
            Pengguna currentPengguna = dao.findById(this.currentUser.getIdPengguna());
            controller.setPengguna(currentPengguna);

            dialogStage.showAndWait();

            // Logika setelah dialog ditutup (Simpan Password)
            if (controller.isOkClicked()) {
                Pengguna updatedPengguna = currentPengguna;
                PenggunaDAO penggunaDAO = new PenggunaDAO();
                boolean success = penggunaDAO.updatePassword(updatedPengguna.getIdPengguna(), updatedPengguna.getPasswordHash());

                if (success) {
                    AlertHelper.showAlert("Berhasil", "Password berhasil diubah. Silakan login kembali untuk keamanan.");
                } else {
                    AlertHelper.showAlert("Gagal", "Tidak dapat mengubah password. Coba lagi.");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.showAlert("Error", "Tidak dapat memuat dialog ubah password.");
        }
    }
}
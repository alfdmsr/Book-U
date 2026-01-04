package booku.ui.controller;

import booku.model.Buku;
import booku.model.Pengguna;
import booku.service.BukuService;
import booku.util.AlertHelper;

import javafx.application.Platform; // PENTING: Untuk thread UI
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ResourceBundle;

public class TambahBukuController implements Initializable {

    @FXML private TextField judulField;
    @FXML private TextField penulisField;
    @FXML private TextField isbnField;
    @FXML private TextField penerbitField;
    @FXML private TextField tahunField;
    @FXML private TextField poinField;
    @FXML private TextArea deskripsiArea;
    @FXML private ImageView coverImageView;
    @FXML private Label namaFileLabel;
    @FXML private Button batalButton;
    @FXML private Button simpanButton;
    @FXML private Button pilihGambarButton;

    private Pengguna loggedInUser;
    private BukuService bukuService;
    private File selectedCoverFile;
    private final String IMAGE_DIR_PATH = "src/main/resources/booku/ui/images/covers/";

    private boolean isEditMode = false;
    private int idBukuYangDiedit = 0;
    private String currentImagePath;

    // --- VARIABEL UNTUK GESER WINDOW (DRAGGABLE) ---
    private double xOffset = 0;
    private double yOffset = 0;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        bukuService = new BukuService();

        // --- LOGIKA AGAR WINDOW BISA DIGESER (DRAGGABLE) ---
        Platform.runLater(() -> {
            // Ambil Scene dari salah satu komponen (misal judulField)
            if (judulField.getScene() != null) {
                Node root = judulField.getScene().getRoot();

                // Saat mouse ditekan, simpan posisi kursor
                root.setOnMousePressed(event -> {
                    xOffset = event.getSceneX();
                    yOffset = event.getSceneY();
                });

                // Saat mouse digeser, pindahkan window
                root.setOnMouseDragged(event -> {
                    Stage stage = (Stage) root.getScene().getWindow();
                    stage.setX(event.getScreenX() - xOffset);
                    stage.setY(event.getScreenY() - yOffset);
                });
            }
        });
    }

//    ini untuk mengatur data pengguna
    public void setUserData(Pengguna user) {
        this.loggedInUser = user;
    }

//    ini untuk mengatur edit mode
    public void setEditMode(Buku buku) {
        this.isEditMode = true;
        this.idBukuYangDiedit = buku.getIdBuku();
        this.currentImagePath = buku.getFotoCoverPath();

        judulField.setText(buku.getJudul());
        penulisField.setText(buku.getPenulis());
        isbnField.setText(buku.getIsbn());
        penerbitField.setText(buku.getPenerbit());
        tahunField.setText(String.valueOf(buku.getTahunTerbit()));
        poinField.setText(String.valueOf(buku.getPoinPerHari()));
        deskripsiArea.setText(buku.getDeskripsiKondisi());

        simpanButton.setText("Simpan Perubahan");

        if (currentImagePath != null && !currentImagePath.isEmpty()) {
            try {
                String imagePath = "/booku/ui/images/covers/" + currentImagePath;
                URL imageUrl = getClass().getResource(imagePath);

                if (imageUrl == null) {
                    imagePath = "/booku/ui/images/" + currentImagePath;
                    imageUrl = getClass().getResource(imagePath);
                }

                if (imageUrl != null) {
                    Image image = new Image(imageUrl.toExternalForm());
                    coverImageView.setImage(image);
                    namaFileLabel.setText(currentImagePath);
                } else {
                    namaFileLabel.setText("Gambar tidak ditemukan");
                }
            } catch (Exception e) {
                System.err.println("Gagal memuat gambar lama: " + e.getMessage());
            }
        }
    }

//    ini untuk menghandle tombol pilih gambar nya
    @FXML
    private void handlePilihGambarAction(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih Cover Buku");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        selectedCoverFile = fileChooser.showOpenDialog(stage);

        if (selectedCoverFile != null) {
            try {
                Image image = new Image(selectedCoverFile.toURI().toString());
                coverImageView.setImage(image);
                namaFileLabel.setText(selectedCoverFile.getName());
            } catch (Exception e) {
                AlertHelper.showAlert("Error Gambar", "Tidak dapat memuat gambar: " + e.getMessage());
            }
        }
    }

//    ini untuk mengatur tombol simpan
    @FXML
    private void handleSimpanAction(ActionEvent event) {
        if (!validateInput()) {
            return;
        }

        try {
            // Default pakai gambar lama
            String coverPath = currentImagePath;

            // Jika ada upload baru, TIMPA coverPath dengan hasil return saveCoverImage
            if (selectedCoverFile != null) {
                try {
                    coverPath = saveCoverImage(selectedCoverFile);
                    System.out.println("Cover berhasil disimpan: " + coverPath);
                } catch (IOException e) {
                    AlertHelper.showAlert("Error", "Gagal menyimpan gambar cover.");
                    return; // Stop proses jika gagal save gambar
                }
            }

            Buku buku = new Buku();
            buku.setJudul(judulField.getText());
            buku.setPenulis(penulisField.getText());
            buku.setIsbn(isbnField.getText());
            buku.setPenerbit(penerbitField.getText());
            buku.setTahunTerbit(Integer.parseInt(tahunField.getText()));
            buku.setPoinPerHari(Integer.parseInt(poinField.getText()));
            buku.setDeskripsiKondisi(deskripsiArea.getText());

            // PENTING: Set path gambar yang sudah dipastikan sama
            buku.setFotoCoverPath(coverPath);

            buku.setIdPemilik(loggedInUser.getIdPengguna());

            boolean success;
            if (isEditMode) {
                buku.setIdBuku(idBukuYangDiedit);
                success = bukuService.updateBuku(buku);
            } else {
                buku.setStatusPenawaran("Tersedia");
                success = bukuService.tambahBuku(buku);
            }

            if (success) {
                String action = isEditMode ? "diperbarui" : "ditambahkan";

                // --- POPUP CUSTOM ---
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/booku/ui/views/sukses-popup-view.fxml"));
                    Parent root = loader.load();

                    SuksesPopupController controller = loader.getController();
                    controller.setPesan("Buku '" + buku.getJudul() + "' berhasil " + action + "!");

                    Stage popupStage = new Stage();
                    popupStage.initStyle(StageStyle.TRANSPARENT);
                    popupStage.initModality(Modality.APPLICATION_MODAL);
                    popupStage.initOwner(judulField.getScene().getWindow());

                    Scene scene = new Scene(root);
                    scene.setFill(Color.TRANSPARENT);
                    popupStage.setScene(scene);

                    controller.setDialogStage(popupStage);
                    popupStage.showAndWait();
                    closeWindow(event);

                } catch (IOException e) {
                    e.printStackTrace();
                    AlertHelper.showAlert("Berhasil", "Buku '" + buku.getJudul() + "' berhasil " + action + "!");
                    closeWindow(event);
                }

            } else {
                AlertHelper.showAlert("Gagal", "Terjadi kesalahan saat menyimpan buku ke database.");
            }

        } catch (NumberFormatException e) {
            AlertHelper.showAlert("Input Error", "Tahun dan Poin (Harga Sewa) harus berupa angka valid.");
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showAlert("Error", "Terjadi kesalahan sistem: " + e.getMessage());
        }
    }

//    ini untuk mengatur tombol batal
    @FXML
    private void handleBatalAction(ActionEvent event) {
        closeWindow(event);
    }

    private void closeWindow(ActionEvent event) {
        Node source = (Node) event.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }

//    ini method untuk validasi input
    private boolean validateInput() {
        StringBuilder errorMessage = new StringBuilder();

        if (judulField.getText() == null || judulField.getText().trim().isEmpty()) {
            errorMessage.append("• Judul buku wajib diisi.\n");
        }
        if (penulisField.getText() == null || penulisField.getText().trim().isEmpty()) {
            errorMessage.append("• Nama penulis wajib diisi.\n");
        }
        // KEMBALIKAN VALIDASI INI AGAR TIDAK ERROR DATABASE
        if (isbnField.getText() == null || isbnField.getText().trim().isEmpty()) {
            errorMessage.append("• ISBN wajib diisi.\n");
        }
        if (poinField.getText() == null || poinField.getText().trim().isEmpty()) {
            errorMessage.append("• Poin sewa wajib diisi.\n");
        }
        if (tahunField.getText() == null || tahunField.getText().trim().isEmpty()) {
            errorMessage.append("• Tahun terbit wajib diisi.\n");
        }

        if (errorMessage.length() > 0) {
            AlertHelper.showAlert("Data Belum Lengkap", errorMessage.toString());
            return false;
        }
        return true;
    }

//    ini method untuk mengatur penyimpanan cover buku
    private String saveCoverImage(File sourceFile) throws IOException {
        String projectPath = System.getProperty("user.dir");

        // 1. Path ke folder Source (Untuk penyimpanan permanen)
        String srcPath = projectPath + "/src/main/resources/booku/ui/images/covers/";
        File srcDir = new File(srcPath);
        if (!srcDir.exists()) srcDir.mkdirs();

        // 2. Buat Nama Unik SEKALI saja di sini
        String originalName = sourceFile.getName();
        String extension = "";
        int i = originalName.lastIndexOf('.');
        if (i > 0) {
            extension = originalName.substring(i); // misal: .jpg
        }

        // Nama final yang akan dipakai di database dan file fisik
        String uniqueFileName = "cover_" + System.currentTimeMillis() + extension;

        // 3. Simpan ke Folder Source
        File destinationFileSrc = new File(srcDir, uniqueFileName);
        Files.copy(sourceFile.toPath(), destinationFileSrc.toPath(), StandardCopyOption.REPLACE_EXISTING);

        // 4. Simpan JUGA ke Folder Target (Agar langsung tampil di UI saat ini juga)
        try {
            String targetPath = projectPath + "/target/classes/booku/ui/images/covers/";
            File targetDir = new File(targetPath);
            if (!targetDir.exists()) targetDir.mkdirs();

            File destinationFileTarget = new File(targetDir, uniqueFileName);
            Files.copy(sourceFile.toPath(), destinationFileTarget.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            System.out.println("Warning: Gagal copy ke target (Gambar mungkin baru muncul setelah restart).");
        }

        // Kembalikan nama file yang baru saja dibuat
        return uniqueFileName;
    }
}
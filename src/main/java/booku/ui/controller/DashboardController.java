package booku.ui.controller;

import booku.dao.PeminjamanDAO;
import booku.model.*;
import booku.dao.BukuDAO;
import booku.dao.DompetDAO;
import booku.service.PeminjamanService;
import booku.service.BukuService;
import booku.util.AlertHelper;
import booku.util.NavigationHelper;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.Callback;

import java.io.IOException;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class DashboardController {

    // --- FXML FIELDS ---
    @FXML private Label greetingLabel;
    @FXML private Label totalPointLabel;
    @FXML private Label bukuDipinjamLabel;
    @FXML private Label bukuDitawarkanLabel;
    @FXML private TilePane popularBooksTilePane;
    @FXML private Button logoutButton;
    @FXML private ScrollPane popularBooksScrollPane;
    @FXML private StackPane contentStackPane;

    // View Containers
    @FXML private VBox berandaView;
    @FXML private VBox cariBukuView;
    @FXML private VBox aktivitasBukuView;
    @FXML private VBox profilView;

    // Navigation & Search
    @FXML private ToggleGroup navigationToggleGroup;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterComboBox;
    @FXML private Button searchButton;
    @FXML private ScrollPane searchResultsScrollPane;
    @FXML private TilePane searchResultsTilePane;

    // Aktivitas Buku
    @FXML private HBox hboxBukuPinjam;
    @FXML private HBox hboxBukuTawarkan;

    @FXML private Label labelNavPinjam;
    @FXML private Label labelNavTawar;

    @FXML private TableView<PeminjamanDetailDTO> tableBuku;
    @FXML private TableColumn<PeminjamanDetailDTO, String> colJudul;
    @FXML private TableColumn<PeminjamanDetailDTO, String> colPenulis;
    @FXML private TableColumn<PeminjamanDetailDTO, String> colStatus;
    @FXML private TableColumn<PeminjamanDetailDTO, Void> colAksi;
    @FXML private TableColumn<PeminjamanDetailDTO, Void> colAksiPeminjam;
    @FXML private Button tambahBukuButton;
    @FXML private VBox kolomMenunggu;
    @FXML private VBox kolomDipinjam;
    @FXML private VBox kolomTersedia;
    @FXML private VBox containerMenunggu;
    @FXML private VBox containerDipinjam;
    @FXML private VBox containerTersedia;
    @FXML private AnchorPane pinjamView;
    @FXML private AnchorPane tawarkanView;

    // Services & Data
    private Pengguna loggedInUser;
    private final BukuDAO bukuDAO = new BukuDAO();
    private final DompetDAO dompetDAO = new DompetDAO();
    private boolean isGuestMode = false;
    private PeminjamanService peminjamanService;
    private BukuService bukuService;
    private Stage primaryStage;
    private ObservableList<PeminjamanDetailDTO> dataPeminjaman = FXCollections.observableArrayList();
    private String currentView = "pinjam";

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

//    ini untuk mengatur pengguna yang masuk apakah admin atau mahasiswa
    public void setUserData(Pengguna pengguna) {
        this.loggedInUser = pengguna;
        if (pengguna.isAdmin()) {
            showAdminDashboard();
        } else {
            showUserDashboard();
        }
    }

//    ini untuk menampilkan dashboard admin
    private void showAdminDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/booku/ui/views/admin-dashboard-view.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Book-U - Dashboard Admin");
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.showAlert("Error", "Tidak dapat memuat dashboard admin.");
        }
    }

//    ini method untuk menampilkan dashboard pengguna
    private void showUserDashboard() {
        greetingLabel.setText("Halo, " + loggedInUser.getNamaLengkap());
        loadDashboardData(loggedInUser.getIdPengguna());

        if (!navigationToggleGroup.getToggles().isEmpty()) {
            navigationToggleGroup.selectToggle(navigationToggleGroup.getToggles().get(0));
        }
    }

//    ini method untuk memuat data pada dashboard mahasiswa
    private void loadDashboardData(int idPengguna) {
        PeminjamanDAO pinjamanDAO = new PeminjamanDAO();
        Dompet dompet = dompetDAO.findByIdPengguna(idPengguna);

        if (dompet != null) {
            totalPointLabel.setText(dompet.getTotalPoin() + " POIN");
        } else {
            totalPointLabel.setText("0 POIN");
        }

        if (isGuestMode) {
            bukuDitawarkanLabel.setText("0");
            bukuDipinjamLabel.setText("0");
        } else {
            int jumlahDitawarkan = bukuDAO.countOfferedBookByUserId(idPengguna);
            int jumlahDipinjam = pinjamanDAO.countActiveBorrowedBookByUserId(idPengguna);
            bukuDitawarkanLabel.setText(String.valueOf(jumlahDitawarkan));
            bukuDipinjamLabel.setText(String.valueOf(jumlahDipinjam));
        }
        loadPopularBooks();
    }

//    ini untuk mengatur mode tamu
    public void setGuestMode() {
        this.isGuestMode = true;
        loadDashboardData(0);
    }

//    ini method untuk memuat buku populer
    private void loadPopularBooks() {
        List<Buku> listBuku = bukuDAO.findPopularBooks(10);
        popularBooksTilePane.getChildren().clear();

        if (listBuku != null && !listBuku.isEmpty()) {
            for (Buku buku : listBuku) {
                VBox bookCard = createBookCard(buku);
                popularBooksTilePane.getChildren().add(bookCard);
            }
        }
    }

//    ini method untuk membuat card buku
    private VBox createBookCard(Buku buku) {
        VBox bookCard = new VBox();
        bookCard.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.1), 10, 0, 0, 2); -fx-cursor: hand;");
        bookCard.setAlignment(Pos.CENTER);
        bookCard.setSpacing(10);
        bookCard.setPadding(new javafx.geometry.Insets(15));
        bookCard.setPrefWidth(200);
        bookCard.setPrefHeight(300);

        StackPane imageContainer = new StackPane();
        imageContainer.setPrefSize(160, 220);

        ImageView bookCover = new ImageView();
        bookCover.setFitHeight(180);
        bookCover.setFitWidth(120);
        bookCover.setPreserveRatio(true);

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
                bookCover.setImage(bookImage);
            }
        } catch (Exception e) {
            // Ignore
        }

        imageContainer.getChildren().add(bookCover);

        Label bookTitle = new Label(buku.getJudul());
        bookTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #333;");
        bookTitle.setWrapText(true);
        bookTitle.setTextAlignment(TextAlignment.CENTER);
        bookTitle.setMaxHeight(40);

        Label bookPoints = new Label(buku.getPoinPerHari() + " POIN / Minggu");
        bookPoints.setStyle("-fx-text-fill: #2541B2; -fx-font-weight: 600; -fx-font-size: 13px;");

        Button detailsButton = new Button("Selengkapnya");
        detailsButton.getStyleClass().add("primary-button");
        detailsButton.setStyle("-fx-font-size: 12px; -fx-padding: 8 20;");
        detailsButton.setOnAction(event -> openBookDetailDialog(buku));

        bookCard.getChildren().addAll(imageContainer, bookTitle, bookPoints, detailsButton);
        return bookCard;
    }

//    ini method untuk membuka detail buku
    private void openBookDetailDialog(Buku buku) {
        try {
            int idBuku = buku.getIdBuku();
            Buku bukuLengkap = bukuDAO.getBukuDetailsById(idBuku);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/booku/ui/views/detail-buku-view.fxml"));
            Parent root = loader.load();

            Stage detailStage = new Stage();
            detailStage.initModality(Modality.APPLICATION_MODAL);
            detailStage.initStyle(StageStyle.TRANSPARENT);

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            detailStage.setScene(scene);

            DetailBukuController detailController = loader.getController();
            detailController.setDialogStage(detailStage);

            if (isGuestMode) {
                detailController.setGuestMode();
                detailController.setBukuData(bukuLengkap, null);
            } else {
                detailController.setBukuData(bukuLengkap, loggedInUser);
            }

            detailStage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.showAlert("Error", "Tidak dapat membuka detail buku.");
        }
    }

//    ini method untuk menghandle tombol logout
    @FXML
    protected void handleLogoutButtonAction(ActionEvent event) {
        NavigationHelper.switchScene(event, "/booku/ui/views/welcome-view.fxml", "Book-U - Selamat Datang");
    }

//    ini untuk mengatur bagian inisialisasi awal
    @FXML
    public void initialize() {
        VBox.setVgrow(popularBooksScrollPane, Priority.ALWAYS);
        peminjamanService = new PeminjamanService();
        bukuService = new BukuService();

        setupTableColumns();

        hboxBukuPinjam.setOnMouseClicked(event -> switchView("pinjam"));
        hboxBukuTawarkan.setOnMouseClicked(event -> switchView("tawarkan"));

        navigationToggleGroup.selectedToggleProperty().addListener(((observable, oldToggle, newToggle) -> {
            if (newToggle == null) return;
            String viewId = (String) newToggle.getUserData();

            if (isGuestMode && !"berandaView".equals(viewId) && !"cariBukuView".equals(viewId)) {
                AlertHelper.showAlert("Fitur Terbatas", "Silakan login untuk mengakses fitur ini.");
                navigationToggleGroup.getToggles().get(0).setSelected(true);
            } else {
                switchToView(viewId);
            }
        }));

        filterComboBox.getItems().addAll("Judul", "Penulis");
        filterComboBox.getSelectionModel().selectFirst();
    }

//    ini method untuk menghandle tombol pencarian
    @FXML
    protected void handleSearchAction() {
        String query = searchField.getText();
        String filterBy = filterComboBox.getValue();

        if (query == null || query.trim().isEmpty()) {
            AlertHelper.showAlert("Peringatan", "Kolom pencarian tidak boleh kosong!");
            return;
        }

        List<Buku> searchResults = bukuDAO.searchBooks(query, filterBy);
        displaySearchResults(searchResults);
    }

//    ini method untuk menampilkan hasil pencarian buku
    private void displaySearchResults(List<Buku> books) {
        searchResultsTilePane.getChildren().clear();
        if (books == null || books.isEmpty()) {
            Label noResultLabel = new Label("Tidak ada buku ditemukan.");
            noResultLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #777;");
            searchResultsTilePane.getChildren().add(noResultLabel);
            return;
        }
        for (Buku buku : books ) {
            VBox bookCard = createBookCard(buku);
            searchResultsTilePane.getChildren().add(bookCard);
        }
    }

//    ini method untuk memuat semua buku
    private void loadAllBooksToSearchTab() {
        try {
            List<Buku> allBooks = bukuDAO.getAllAvailableBooks();
            displaySearchResults(allBooks);
        } catch (Exception e) {
            AlertHelper.showAlert("Error", "Gagal memuat data buku.");
        }
    }

//    ini untuk mengatur perpindahan ke halaman welcome
    private void switchToWelcomeView(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/booku/ui/views/welcome-view.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Book-U - Selamat Datang");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

//    ini method untuk mengatur perpindahan tampilan pada tab nya
    public void switchToView(String viewId) {
        // Matikan semua view dulu
        berandaView.setVisible(false);
        cariBukuView.setVisible(false);
        aktivitasBukuView.setVisible(false);
        profilView.setVisible(false);

        if (loggedInUser != null) {
            loadDashboardData(loggedInUser.getIdPengguna());
        }

        switch (viewId) {
            case "berandaView":
                berandaView.setVisible(true);
                break;
            case "cariBukuView":
                cariBukuView.setVisible(true);
                loadAllBooksToSearchTab();
                break;
            case "aktivitasBukuView":
                if (currentView == null || currentView.isEmpty()) currentView = "pinjam";
                switchView(currentView);
                aktivitasBukuView.setVisible(true);
                break;
            case "profilView":
                profilView.setVisible(true);
                loadProfilView();
                break;
        }
    }

    // --- SETUP KOLOM TABEL (DIPERBARUI DENGAN BADGE STATUS) ---
    private void setupTableColumns() {
        colJudul.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getJudulBuku()));
        colPenulis.setCellValueFactory(cellData -> {
            if ("tawarkan".equals(currentView)) return new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNamaPeminjam());
            else return new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNamaPemilik());
        });

        // ini untuk update kolom Status Menggunakan Badge
        colStatus.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatusPinjaman()));
        colStatus.setCellFactory(new Callback<TableColumn<PeminjamanDetailDTO, String>, TableCell<PeminjamanDetailDTO, String>>() {
            @Override
            public TableCell<PeminjamanDetailDTO, String> call(TableColumn<PeminjamanDetailDTO, String> param) {
                return new TableCell<PeminjamanDetailDTO, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setGraphic(null);
                            setText(null);
                        } else {
                            // Membuat Label Badge
                            Label badge = new Label(item);
                            badge.getStyleClass().add("status-badge"); // Class dasar

                            // Memilih warna berdasarkan status
                            switch (item) {
                                case "Selesai":
                                case "Tersedia":
                                    badge.getStyleClass().add("status-success"); // Hijau
                                    break;
                                case "Disetujui":
                                case "Dipinjam":
                                    badge.getStyleClass().add("status-info"); // Biru
                                    break;
                                case "Menunggu Pengembalian":
                                case "Diajukan":
                                    badge.getStyleClass().add("status-warning"); // Oranye
                                    break;
                                case "Ditolak":
                                    badge.getStyleClass().add("status-danger"); // Merah
                                    break;
                                default:
                                    badge.setStyle("-fx-background-color: #eee; -fx-text-fill: #333; -fx-background-radius: 15; -fx-padding: 5 10;");
                                    break;
                            }
                            setGraphic(badge);
                            setText(null); // Kosongkan teks agar hanya badge yang tampil
                        }
                    }
                };
            }
        });

//        ini untuk mengatur kolom aksi pemilik
        colAksi.setCellFactory(param -> new TableCell<PeminjamanDetailDTO, Void>() {
            private final Button setujuiButton = new Button("Setujui");
            private final Button tolakButton = new Button("Tolak");
            private final HBox buttons = new HBox(5, setujuiButton, tolakButton);

            {
                setujuiButton.getStyleClass().add("button-approve");
                tolakButton.getStyleClass().add("button-reject");
                setujuiButton.setOnAction(event -> handleSetujui(getTableView().getItems().get(getIndex())));
                tolakButton.setOnAction(event -> handleTolak(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || !"tawarkan".equals(currentView)) setGraphic(null);
                else setGraphic(buttons);
            }
        });

//        ini untuk mengatur kolom peminnjam
        colAksiPeminjam.setCellFactory(new Callback<TableColumn<PeminjamanDetailDTO, Void>, TableCell<PeminjamanDetailDTO, Void>>() {
            @Override
            public TableCell<PeminjamanDetailDTO, Void> call(TableColumn<PeminjamanDetailDTO, Void> param) {
                return new TableCell<PeminjamanDetailDTO, Void>() {
                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || getTableView().getItems().get(getIndex()) == null) {
                            setGraphic(null);
                            return;
                        }

                        PeminjamanDetailDTO data = getTableView().getItems().get(getIndex());
                        HBox actionBox = new HBox(10); // Jarak antar tombol
                        actionBox.setAlignment(Pos.CENTER);

                        if ("pinjam".equals(currentView)) {
                            // Status Disetujui: Tombol Pesan & Kembalikan
                            if ("Disetujui".equals(data.getStatusPinjaman())) {

                                // 1. Tombol Pesan (Kapsul Oranye)
                                Button btnPesan = new Button("📩 Pesan");
                                btnPesan.setPrefHeight(30); // Tinggi sedikit lebih ramping
                                btnPesan.setPrefWidth(95);  // Lebar
                                // Radius 30 membuat sudutnya bulat sempurna seperti kapsul
                                btnPesan.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11px; -fx-background-radius: 30; -fx-cursor: hand; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 3, 0, 0, 1);");
                                btnPesan.setOnAction(e -> handleLihatBalasan(data));

                                // 2. Tombol Kembalikan (Kapsul Biru)
                                Button btnKembalikan = new Button("Kembalikan");
                                // Kita override style class primary-button dengan style manual agar jadi kapsul
                                btnKembalikan.setPrefHeight(30);
                                btnKembalikan.setPrefWidth(95);
                                btnKembalikan.setStyle("-fx-background-color: #1565C0; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11px; -fx-background-radius: 30; -fx-cursor: hand; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 3, 0, 0, 1);");
                                btnKembalikan.setOnAction(e -> handleAjukanPengembalian(data));

                                actionBox.getChildren().addAll(btnPesan, btnKembalikan);
                                setGraphic(actionBox);
                            }
                            else if ("Menunggu Pengembalian".equals(data.getStatusPinjaman())) {
                                Label lbl = new Label("Menunggu Konfirmasi");
                                lbl.setStyle("-fx-text-fill: orange; -fx-font-size: 11px; -fx-font-weight: bold;");
                                setGraphic(lbl);
                            }
                            else if ("Selesai".equals(data.getStatusPinjaman())) {
                                Label lbl = new Label("Selesai");
                                lbl.setStyle("-fx-text-fill: green; -fx-font-weight: bold; -fx-font-size: 11px;");
                                setGraphic(lbl);
                            }
                            else {
                                Label lbl = new Label(data.getStatusPinjaman());
                                setGraphic(lbl);
                            }
                        } else {
                            setGraphic(null);
                        }
                    }
                };
            }
        });

        colAksi.setVisible(false);
        colAksiPeminjam.setVisible(true);
    }

    private void switchView(String view) {
        this.currentView = view;

        // Style untuk teks Aktif (Biru & Tebal)
        String activeTextStyle = "-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #1565C0;";

        // Style untuk teks Tidak Aktif (Abu & Normal)
        String inactiveTextStyle = "-fx-font-family: 'Poppins'; -fx-font-weight: normal; -fx-font-size: 13px; -fx-text-fill: #666;";

        if ("pinjam".equals(view)) {
            // Aktifkan Pinjam
            hboxBukuPinjam.setStyle("-fx-background-color: #E3F2FD; -fx-background-radius: 10;");
            labelNavPinjam.setStyle(activeTextStyle); // Ubah teks jadi biru tebal

            // Matikan Tawarkan
            hboxBukuTawarkan.setStyle("-fx-background-color: transparent;");
            labelNavTawar.setStyle(inactiveTextStyle); // Ubah teks jadi abu biasa

            loadPinjamView();
            colAksi.setVisible(false);
            colAksiPeminjam.setVisible(true);
        } else {
            // Matikan Pinjam
            hboxBukuPinjam.setStyle("-fx-background-color: transparent;");
            labelNavPinjam.setStyle(inactiveTextStyle); // Ubah teks jadi abu biasa

            // Aktifkan Tawarkan
            hboxBukuTawarkan.setStyle("-fx-background-color: #E3F2FD; -fx-background-radius: 10;");
            labelNavTawar.setStyle(activeTextStyle); // Ubah teks jadi biru tebal

            loadTawarkanView();
            colAksi.setVisible(true);
            colAksiPeminjam.setVisible(false);
        }
    }

//    ini method unutk memuat data peminjaman
    private void loadData() {
        dataPeminjaman.clear();
        if (loggedInUser == null) return;

        if ("pinjam".equals(currentView)) {
            dataPeminjaman.addAll(peminjamanService.getDao().getPeminjamanDetailByPeminjam(loggedInUser.getIdPengguna()));
        } else {
            dataPeminjaman.addAll(peminjamanService.getDao().getPeminjamanDetailByPemilik(loggedInUser.getIdPengguna()));
        }
        tableBuku.setItems(dataPeminjaman);
    }

//    ini method untuk memuat tampilan peminjaman
    private void loadPinjamView() {
        pinjamView.setVisible(true);
        tawarkanView.setVisible(false);
        loadData();
    }

//    ini method untuk memuat tampilan penawaran
    private void loadTawarkanView() {
        pinjamView.setVisible(false);
        tawarkanView.setVisible(true);

        // Bersihkan tampilan
        containerMenunggu.getChildren().clear();
        containerDipinjam.getChildren().clear();
        containerTersedia.getChildren().clear();

        // 1. ISI KOLOM "MENUNGGU RESPON" (Filter: Hanya Diajukan & Menunggu Pengembalian)
        List<PeminjamanDetailDTO> semuaRiwayat = peminjamanService.getSemuaPeminjamanMemerlukanAksi(loggedInUser.getIdPengguna());
        for (PeminjamanDetailDTO data : semuaRiwayat) {
            String status = data.getStatusPinjaman();
            if ("Diajukan".equalsIgnoreCase(status) || "Menunggu Pengembalian".equalsIgnoreCase(status)) {
                containerMenunggu.getChildren().add(createActionCardForPemilik(data));
            }
        }

        // 2. ISI KOLOM "SEDANG DIPINJAM" & "TERSEDIA (ETALASE)"
        List<BukuDenganStatusDTO> daftarBuku = bukuDAO.getAllBukuWithStatusByPemilik(loggedInUser.getIdPengguna());

        // Gunakan SET untuk mencegah Duplikasi Buku
        Set<Integer> bukuSedangDipinjamIds = new HashSet<>();
        Set<Integer> bukuTersediaIds = new HashSet<>();

        // PASS 1: Cari Buku yang SEDANG AKTIF DIPINJAM (Prioritas Utama)
        for (BukuDenganStatusDTO buku : daftarBuku) {
            String status = buku.getStatusPinjaman();
            if ("Disetujui".equalsIgnoreCase(status) ||
                    "Dipinjam".equalsIgnoreCase(status) ||
                    "Menunggu Pengembalian".equalsIgnoreCase(status)) {

                // Masukkan ke kolom Sedang Dipinjam
                containerDipinjam.getChildren().add(createBukuCardForAktivitas(buku));

                // Tandai ID buku ini agar tidak masuk ke Etalase nanti
                bukuSedangDipinjamIds.add(buku.getIdBuku());
            }
        }

        // PASS 2: Sisanya Masuk ke ETALASE (Tersedia)
        for (BukuDenganStatusDTO buku : daftarBuku) {
            int idBuku = buku.getIdBuku();

            // Syarat masuk Etalase:
            // 1. Buku ini TIDAK sedang dipinjam (Cek ID di Set pertama)
            // 2. Buku ini BELUM ditampilkan di etalase (Cek ID di Set kedua - untuk cegah duplikat)
            if (!bukuSedangDipinjamIds.contains(idBuku) && !bukuTersediaIds.contains(idBuku)) {

                // TRIK PENTING:
                // Baris data ini mungkin membawa status masa lalu (misal: "Selesai" atau "Ditolak").
                // Untuk Etalase, kita ingin buku terlihat "Baru/Bersih" agar tombol Edit/Hapus muncul.
                // Jadi kita set statusnya menjadi NULL secara paksa untuk tampilan ini.
                buku.setStatusPinjaman(null);

                containerTersedia.getChildren().add(createBukuCardForAktivitas(buku));

                // Tandai ID agar duplikatnya (jika ada baris history lain) tidak ikut masuk
                bukuTersediaIds.add(idBuku);
            }
        }
    }

//    ini method untuk mengatur menyetujui/menolak permintaan
    private void handleSetujui(PeminjamanDetailDTO data) { openDetailPermintaanPopup(data); }
    private void handleTolak(PeminjamanDetailDTO data) { openDetailPermintaanPopup(data); }


//    ini method untuk membuat kolom menunggu respon
    private VBox createActionCardForPemilik(PeminjamanDetailDTO data) {
        VBox card = new VBox();
        card.getStyleClass().add("activity-card"); // Pakai CSS baru
        card.setPrefWidth(220);

        // Header: Judul Buku
        Label title = new Label(data.getJudulBuku());
        title.getStyleClass().add("card-title");
        title.setWrapText(true);

        // Info Peminjam
        Label peminjam = new Label("Peminjam: " + data.getNamaPeminjam());
        peminjam.getStyleClass().add("card-subtitle");

        // Info Tanggal (Opsional, jika ada di DTO)
        Label dateLabel = new Label("Diajukan: " + (data.getTanggalAjuan() != null ? data.getTanggalAjuan().toString() : "-"));
        dateLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #aaa;");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Tombol Aksi Utama
        Button aksiBtn = new Button();
        aksiBtn.setMaxWidth(Double.MAX_VALUE); // Tombol lebar penuh
        aksiBtn.getStyleClass().add("primary-button");
        aksiBtn.setStyle("-fx-font-size: 11px; -fx-padding: 8;");

        if ("Diajukan".equals(data.getStatusPinjaman())) {
            aksiBtn.setText("Tinjau Permintaan");
            aksiBtn.setOnAction(e -> openDetailPermintaanPopup(data));
        } else if ("Menunggu Pengembalian".equals(data.getStatusPinjaman())) {
            aksiBtn.setText("Konfirmasi Kembali");
            aksiBtn.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11px;");
            aksiBtn.setOnAction(e -> handleKonfirmasiPengembalian(data));
        }

        card.getChildren().addAll(title, peminjam, dateLabel, spacer, aksiBtn);
        return card;
    }

    // ini method Kartu untuk Kolom "Dipinjam" dan "Tersedia"
    private VBox createBukuCardForAktivitas(BukuDenganStatusDTO buku) {
        VBox card = new VBox();
        card.getStyleClass().add("activity-card"); // Pakai CSS baru
        card.setPrefWidth(220);

        // Judul
        Label title = new Label(buku.getJudul());
        title.getStyleClass().add("card-title");
        title.setWrapText(true);

        // Penulis
        Label author = new Label(buku.getPenulis());
        author.getStyleClass().add("card-subtitle");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // --- LOGIKA TAMPILAN BERDASARKAN STATUS ---

        // KASUS 1: BUKU TERSEDIA (Bisa Edit/Hapus)
        if (buku.getStatusPinjaman() == null) {
            HBox buttonBox = new HBox(8);
            buttonBox.setAlignment(Pos.CENTER_RIGHT);

            Button editButton = new Button("Edit");
            editButton.getStyleClass().addAll("card-action-button", "card-btn-edit");
            editButton.setOnAction(e -> handleEditBuku(buku));

            Button deleteButton = new Button("Hapus");
            deleteButton.getStyleClass().addAll("card-action-button", "card-btn-delete");
            deleteButton.setOnAction(e -> handleHapusBuku(buku));

            buttonBox.getChildren().addAll(editButton, deleteButton);
            card.getChildren().addAll(title, author, spacer, buttonBox);
        }

        // KASUS 2: SEDANG DIPINJAM (Tampilkan Badge Status)
        else {
            Label statusBadge = new Label(buku.getStatusPinjaman());
            statusBadge.getStyleClass().add("status-badge");

            // Set warna badge sesuai CSS yang sudah kita buat
            if ("Disetujui".equals(buku.getStatusPinjaman()) || "Dipinjam".equals(buku.getStatusPinjaman())) {
                statusBadge.getStyleClass().add("status-info"); // Biru
            } else if ("Selesai".equals(buku.getStatusPinjaman())) {
                statusBadge.getStyleClass().add("status-success"); // Hijau
            } else {
                statusBadge.getStyleClass().add("status-warning"); // Oranye
            }

            // Container untuk badge (biar di kanan bawah)
            HBox badgeContainer = new HBox(statusBadge);
            badgeContainer.setAlignment(Pos.BOTTOM_RIGHT);

            card.getChildren().addAll(title, author, spacer, badgeContainer);
        }

        return card;
    }

//    method untuk mengatur edit buku
    private void handleEditBuku(BukuDenganStatusDTO bukuDto) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/booku/ui/views/tambah-buku-view.fxml"));
            Parent root = loader.load();
            TambahBukuController controller = loader.getController();
            Buku bukuLengkap = bukuDAO.getBukuDetailsById(bukuDto.getIdBuku());
            controller.setEditMode(bukuLengkap);
            controller.setUserData(loggedInUser);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);

            // --- BAGIAN PENTING: MENGHILANGKAN BORDER BAWAAN ---
            stage.initStyle(StageStyle.TRANSPARENT);

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT); // Agar sudut membulat terlihat
            stage.setScene(scene);
            // ---------------------------------------------------

            stage.showAndWait();

            if ("tawarkan".equals(currentView)) loadTawarkanView();
        } catch (IOException e) {
            AlertHelper.showAlert("Error", "Gagal membuka form edit.");
        }
    }

//    method untuk mengatur hapus buku
    private void handleHapusBuku(BukuDenganStatusDTO buku) {
        try {
            // 1. Load FXML Popup Custom
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/booku/ui/views/hapus-buku-popup-view.fxml"));
            Parent root = loader.load();

            // 2. Setup Stage Transparan (Agar sudut membulat terlihat bagus)
            Stage popupStage = new Stage();
            popupStage.initModality(Modality.APPLICATION_MODAL); // Blokir window belakang
            popupStage.initStyle(StageStyle.TRANSPARENT); // Hilangkan border window OS

            // Set parent agar popup muncul di tengah aplikasi utama
            popupStage.initOwner(primaryStage);

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            popupStage.setScene(scene);

            // 3. Kirim Data ke Controller Popup
            HapusBukuPopupController controller = loader.getController();
            controller.setDialogStage(popupStage);
            controller.setBukuData(buku); // Kirim data buku untuk ditampilkan judulnya

            // 4. Tampilkan dan Tunggu User Memilih
            popupStage.showAndWait();

            // 5. Cek Hasil Pilihan User
            if (controller.isConfirmed()) {
                // User klik "Ya, Hapus"
                if (bukuService.deleteBuku(buku.getIdBuku())) {
                    AlertHelper.showAlert("Sukses", "Buku berhasil dihapus dari etalase.");
                    loadTawarkanView(); // Refresh tampilan
                    loadDashboardData(loggedInUser.getIdPengguna()); // Refresh statistik
                } else {
                    AlertHelper.showAlert("Gagal", "Buku tidak bisa dihapus karena sedang dipinjam atau ada riwayat aktif.");
                }
            }
            // Jika user klik "Batal", tidak terjadi apa-apa.

        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.showAlert("Error", "Gagal memuat popup konfirmasi.");
        }
    }

//    ini method untuk popup detail permintaan
    private void openDetailPermintaanPopup(PeminjamanDetailDTO data) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/booku/ui/views/detail-permintaan-view.fxml"));
            Parent root = loader.load();
            DetailPermintaanController controller = loader.getController();
            controller.setData(data);
            controller.setService(peminjamanService);

            // --- PERBAIKAN DISINI ---
            // Sebelumnya hanya: e -> loadTawarkanView()
            // Sekarang kita tambah: loadDashboardData(...) agar poin langsung update
            controller.setRefreshCallback(e -> {
                loadTawarkanView(); // Refresh tabel
                loadDashboardData(loggedInUser.getIdPengguna()); // Refresh Poin di Header
            });
            // ------------------------

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initStyle(StageStyle.TRANSPARENT);
            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            stage.setScene(scene);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

//    ini method untuk mengatur pengajuan pengembalian
    private void handleAjukanPengembalian(PeminjamanDetailDTO data) {
        if(peminjamanService.ajukanPengembalian(data.getIdPinjaman())) {
            AlertHelper.showAlert("Berhasil", "Pengajuan pengembalian dikirim.");
            loadPinjamView();
        } else {
            AlertHelper.showAlert("Gagal", "Terjadi kesalahan.");
        }
    }

//    ini method untuk mengatur konfirmasi pengembalian
    private void handleKonfirmasiPengembalian(PeminjamanDetailDTO data) {
        if(peminjamanService.konfirmasiPengembalian(data.getIdPinjaman())) {
            AlertHelper.showAlert("Berhasil", "Buku telah kembali.");
            loadTawarkanView();
        } else {
            AlertHelper.showAlert("Gagal", "Terjadi kesalahan.");
        }
    }

//    ini untuk mengatur lihat balasan
    private void handleLihatBalasan(PeminjamanDetailDTO data) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/booku/ui/views/lihat-balasan-view.fxml"));
            Parent root = loader.load();

            LihatBalasanController controller = loader.getController();
            controller.setMessage(data.getPesanPersetujuan());

            Stage stage = new Stage();
            stage.initStyle(StageStyle.TRANSPARENT);
            stage.initModality(Modality.APPLICATION_MODAL);

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            stage.setScene(scene);

            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.showAlert("Error", "Gagal membuka pesan balasan.");
        }
    }

//    ini method untuk mengatur tambah buku
    @FXML
    protected void handleTambahBukuAction(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/booku/ui/views/tambah-buku-view.fxml"));
            Parent root = loader.load();
            TambahBukuController controller = loader.getController();
            controller.setUserData(loggedInUser);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);

            // --- BAGIAN PENTING: MENGHILANGKAN BORDER BAWAAN ---
            stage.initStyle(StageStyle.TRANSPARENT);

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT); // Agar sudut membulat terlihat
            stage.setScene(scene);
            // ---------------------------------------------------

            stage.showAndWait();

            if ("tawarkan".equals(currentView)) loadTawarkanView();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

//    ini method untuk memuat halaman profil
    public void loadProfilView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/booku/ui/views/profil-view.fxml"));
            VBox profilVBox = loader.load();
            ProfilController controller = loader.getController();
            if (controller != null && loggedInUser != null) {
                controller.setUserData(loggedInUser);
            }
            profilView.getChildren().setAll(profilVBox.getChildren());
        } catch (IOException e) {
            AlertHelper.showAlert("Error", "Gagal memuat profil.");
        }
    }
}
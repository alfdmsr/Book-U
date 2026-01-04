package booku.ui.controller;

import booku.dao.BukuDAO;
import booku.model.Buku;
import booku.util.AlertHelper;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Callback;

import java.io.IOException;

public class KelolaBukuController {

    @FXML private TextField searchField;
    @FXML private TableView<Buku> bookTable;
    @FXML private TableColumn<Buku, String> colNo; // ID diubah menjadi No
    @FXML private TableColumn<Buku, String> colJudul;
    @FXML private TableColumn<Buku, String> colPenulis;
    @FXML private TableColumn<Buku, String> colPenerbit;
    @FXML private TableColumn<Buku, String> colPemilik;
    @FXML private TableColumn<Buku, String> colStatus;
    @FXML private TableColumn<Buku, Void> colAksi;

    @FXML private Label prevPageLabel;
    @FXML private Label currentPageLabel;
    @FXML private Label nextPageLabel;

    private final BukuDAO bukuDAO = new BukuDAO();
    private final int ITEMS_PER_PAGE = 10;
    private int currentPage = 0;
    private int totalPageCount = 0;
    private String currentSearchKeyword = "";

    @FXML
    public void initialize() {
        setupTableColumns();
        setupPagination();
        loadInitialData();
    }

    private void loadInitialData() {
        currentPage = 0;
        currentSearchKeyword = "";
        refreshTableAndPagination();
    }

//    ini untuk mengatur kolom tabel
    private void setupTableColumns() {
        // --- LOGIKA NOMOR URUT DINAMIS ---
        colNo.setCellFactory(column -> new TableCell<Buku, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() < 0) {
                    setText(null);
                } else {
                    int nomorUrut = (currentPage * ITEMS_PER_PAGE) + getIndex() + 1;
                    setText(String.valueOf(nomorUrut));
                }
            }
        });

        colJudul.setCellValueFactory(new PropertyValueFactory<>("judul"));
        colPenulis.setCellValueFactory(new PropertyValueFactory<>("penulis"));
        colPenerbit.setCellValueFactory(new PropertyValueFactory<>("penerbit"));
        colPemilik.setCellValueFactory(new PropertyValueFactory<>("namaPemilik"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("statusPenawaran"));

        colAksi.setCellFactory(createActionButtonCellFactory());
        bookTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

//    ini untuk mengatur tombol pada kolom tabel
    private Callback<TableColumn<Buku, Void>, TableCell<Buku, Void>> createActionButtonCellFactory() {
        return param -> new TableCell<Buku, Void>() {
            private final Button actionButton = new Button();

            {
                actionButton.setStyle("-fx-cursor: hand;");
                actionButton.setOnAction(event -> {
                    Buku buku = getTableView().getItems().get(getIndex());
                    handleToggleBookStatus(buku);
                });
            }

            @Override
            public void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Buku buku = getTableView().getItems().get(getIndex());
                    actionButton.getStyleClass().removeAll("button-danger", "primary-button-table");

                    if ("Diblokir Admin".equals(buku.getStatusPenawaran())) {
                        actionButton.setText("Aktifkan");
                        actionButton.getStyleClass().add("primary-button-table");
                    } else {
                        actionButton.setText("Blokir");
                        actionButton.getStyleClass().add("button-danger");
                    }
                    setGraphic(actionButton);
                }
            }
        };
    }

//    ini untuk mengatur bagian status buku
    private void handleToggleBookStatus(Buku buku) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/booku/ui/views/konfirmasi-dialog.fxml"));
            Parent root = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.initStyle(StageStyle.TRANSPARENT);
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(bookTable.getScene().getWindow());

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            dialogStage.setScene(scene);

            KonfirmasiDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);

            boolean isBlocked = "Diblokir Admin".equals(buku.getStatusPenawaran());
            String actionTitle = isBlocked ? "Aktifkan Buku" : "Blokir Buku";
            String message = isBlocked ?
                    "Apakah Anda yakin ingin mengaktifkan kembali buku '" + buku.getJudul() + "'?" :
                    "Apakah Anda yakin ingin memblokir buku '" + buku.getJudul() + "'? Pengguna tidak akan bisa melihat buku ini.";
            String btnText = isBlocked ? "Ya, Aktifkan" : "Ya, Blokir";

            controller.setContent(actionTitle, message, btnText, !isBlocked);
            dialogStage.showAndWait();

            if (controller.isConfirmed()) {
                String newStatus = isBlocked ? "Tersedia" : "Diblokir Admin";
                if (bukuDAO.updateBookStatus(buku.getIdBuku(), newStatus)) {
                    AlertHelper.showAlert("Berhasil", "Status buku berhasil diperbarui.");
                    refreshTableAndPagination();
                } else {
                    AlertHelper.showAlert("Gagal", "Terjadi kesalahan saat memperbarui database.");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

//    ini untuk mengatur bagian tombol perpindahan halaman
    private void setupPagination() {
        prevPageLabel.setOnMouseClicked(event -> goToPreviousPage());
        nextPageLabel.setOnMouseClicked(event -> goToNextPage());
    }

//    ini juga
    private void goToPreviousPage() {
        if (currentPage > 0) {
            currentPage--;
            refreshTableAndPagination();
        }
    }

// ini juga
    private void goToNextPage() {
        if (currentPage < totalPageCount - 1) {
            currentPage++;
            refreshTableAndPagination();
        }
    }

//    ini untuk mengatur refresh page
    private void refreshTableAndPagination() {
        int totalCount = currentSearchKeyword.isEmpty() ? bukuDAO.countAllBooks() : bukuDAO.countSearchResults(currentSearchKeyword);
        totalPageCount = (int) Math.ceil((double) totalCount / ITEMS_PER_PAGE);
        if (totalPageCount == 0) totalPageCount = 1;
        updatePaginationLabels();
        loadBookTableData(currentPage);
    }

    private void updatePaginationLabels() {
        currentPageLabel.setText("Page " + (currentPage + 1) + " of " + totalPageCount);

        // Update styling links
        updateLinkStyle(prevPageLabel, currentPage > 0);
        updateLinkStyle(nextPageLabel, currentPage < totalPageCount - 1);
    }

    private void updateLinkStyle(Label label, boolean active) {
        label.getStyleClass().removeAll("pagination-link", "pagination-link-disabled");
        label.getStyleClass().add(active ? "pagination-link" : "pagination-link-disabled");
    }

    private void loadBookTableData(int pageIndex) {
        ObservableList<Buku> bookList = currentSearchKeyword.isEmpty() ?
                bukuDAO.getAllBooksPaginated(pageIndex, ITEMS_PER_PAGE) :
                bukuDAO.searchBooks(currentSearchKeyword, pageIndex, ITEMS_PER_PAGE);
        bookTable.setItems(bookList);
    }

//    ini untuk mengatur kunci pencarian
    @FXML
    private void handleSearchKeyReleased() {
        currentSearchKeyword = searchField.getText();
        currentPage = 0;
        refreshTableAndPagination();
    }
}
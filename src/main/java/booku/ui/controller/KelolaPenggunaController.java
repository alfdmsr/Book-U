package booku.ui.controller;

import booku.dao.PenggunaDAO;
import booku.model.Pengguna;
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

public class KelolaPenggunaController {
    @FXML private TextField searchField;
    @FXML private TableView<Pengguna> userTable;

    @FXML private TableColumn<Pengguna, String> colId;
    @FXML private TableColumn<Pengguna, String> colUsername;
    @FXML private TableColumn<Pengguna, String> colEmail;
    @FXML private TableColumn<Pengguna, String> colRole;
    @FXML private TableColumn<Pengguna, String> colTanggalDaftar;
    @FXML private TableColumn<Pengguna, Void> colAksi;

    @FXML private Label prevPageLabel;
    @FXML private Label currentPageLabel;
    @FXML private Label nextPageLabel;

    private final PenggunaDAO penggunaDAO = new PenggunaDAO();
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

    private void setupTableColumns() {
        // Kolom Nomor Urut (Fix Java 8)
        colId.setCellFactory(column -> new TableCell<Pengguna, String>() {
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

        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("peran"));
        colTanggalDaftar.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getTanggalDaftar().toString()));

        colAksi.setCellFactory(createActionButtonCellFactory());
        userTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

//    ini method untuk membuat button pada kolom tabel
    private Callback<TableColumn<Pengguna, Void>, TableCell<Pengguna, Void>> createActionButtonCellFactory() {
        return new Callback<TableColumn<Pengguna, Void>, TableCell<Pengguna, Void>>() {
            @Override
            public TableCell<Pengguna, Void> call(final TableColumn<Pengguna, Void> param) {
                return new TableCell<Pengguna, Void>() {
                    private final Button actionButton = new Button();

                    {
                        actionButton.setStyle("-fx-cursor: hand;");
                        actionButton.setOnAction(event -> {
                            Pengguna pengguna = getTableView().getItems().get(getIndex());
                            handleToggleUserStatus(pengguna);
                        });
                    }

                    @Override
                    public void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            Pengguna pengguna = getTableView().getItems().get(getIndex());

                            // Bersihkan semua class style lama agar tidak bentrok
                            actionButton.getStyleClass().removeAll("primary-button", "button-danger", "primary-button-table");

                            if (pengguna.isActive()) {
                                actionButton.setText("Blokir");
                                actionButton.getStyleClass().add("button-danger");
                            } else {
                                actionButton.setText("Aktifkan");
                                // Gunakan class primary-button-table untuk tombol biru yang lebih kecil di tabel
                                actionButton.getStyleClass().add("primary-button-table");
                            }
                            setGraphic(actionButton);
                        }
                    }
                };
            }
        };
    }

//    ini untuk setup page
    private void setupPagination() {
        prevPageLabel.setOnMouseClicked(event -> goToPreviousPage());
        nextPageLabel.setOnMouseClicked(event -> goToNextPage());
    }

//    ini method untuk perpindahan halaman
    private void goToPreviousPage() {
        if (currentPage > 0) {
            currentPage--;
            refreshTableAndPagination();
        }
    }

//    ini juga
    private void goToNextPage() {
        if (currentPage < totalPageCount - 1) {
            currentPage++;
            refreshTableAndPagination();
        }
    }

//    ini untuk refresh tabel supaya tetap update
    private void refreshTableAndPagination() {
        int totalCount = currentSearchKeyword.isEmpty() ? penggunaDAO.countAllUsers() : penggunaDAO.countSearchResults(currentSearchKeyword);
        totalPageCount = (int) Math.ceil((double) totalCount / ITEMS_PER_PAGE);
        if (totalPageCount == 0) totalPageCount = 1;

        updatePaginationLabels();
        loadUserTableData(currentPage);
    }

    private void updatePaginationLabels() {
        currentPageLabel.setText("Page " + (currentPage + 1) + " of " + totalPageCount);

        if (currentPage == 0) {
            prevPageLabel.getStyleClass().remove("pagination-link");
            prevPageLabel.getStyleClass().add("pagination-link-disabled");
        } else {
            prevPageLabel.getStyleClass().remove("pagination-link-disabled");
            prevPageLabel.getStyleClass().add("pagination-link");
        }

        if (currentPage >= totalPageCount - 1) {
            nextPageLabel.getStyleClass().remove("pagination-link");
            nextPageLabel.getStyleClass().add("pagination-link-disabled");
        } else {
            nextPageLabel.getStyleClass().remove("pagination-link-disabled");
            nextPageLabel.getStyleClass().add("pagination-link");
        }
    }

    private void loadUserTableData(int pageIndex) {
        ObservableList<Pengguna> userList;
        if (currentSearchKeyword.isEmpty()) {
            userList = penggunaDAO.getAllUsersPaginated(pageIndex, ITEMS_PER_PAGE);
        } else {
            userList = penggunaDAO.searchUsersPaginated(currentSearchKeyword, pageIndex, ITEMS_PER_PAGE);
        }
        userTable.setItems(userList);
    }

    @FXML
    public void handleSearchKeyReleased() {
        currentSearchKeyword = searchField.getText();
        currentPage = 0;
        refreshTableAndPagination();
    }

//    ini untuk mengatur status pengguna
    private void handleToggleUserStatus(Pengguna pengguna) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/booku/ui/views/konfirmasi-dialog.fxml"));
            Parent root = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.initStyle(StageStyle.TRANSPARENT);
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(userTable.getScene().getWindow());

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            dialogStage.setScene(scene);

            KonfirmasiDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);

            boolean newStatus = !pengguna.isActive();
            String actionTitle = newStatus ? "Aktifkan Pengguna" : "Blokir Pengguna";
            String message = "Apakah Anda yakin ingin " + (newStatus ? "mengaktifkan kembali " : "memblokir akses ") +
                    "pengguna '" + pengguna.getNamaLengkap() + "'?";
            String btnText = newStatus ? "Ya, Aktifkan" : "Ya, Blokir";

            controller.setContent(actionTitle, message, btnText, !newStatus);

            dialogStage.showAndWait();

            if (controller.isConfirmed()) {
                boolean success = penggunaDAO.updateUserStatus(pengguna.getIdPengguna(), newStatus);
                if (success) {
                    AlertHelper.showAlert("Berhasil", "Status pengguna " + pengguna.getNamaLengkap() + " diperbarui.");
                    refreshTableAndPagination();
                } else {
                    AlertHelper.showAlert("Gagal", "Terjadi kesalahan pada database.");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
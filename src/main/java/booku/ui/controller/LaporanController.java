package booku.ui.controller;

import booku.dao.LaporanDAO;
import booku.util.AlertHelper; // Import helper yang konsisten
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class LaporanController {

    @FXML private Label totalUsersLabel;
    @FXML private Label totalBooksLabel;
    @FXML private Label activeTransactionsLabel;
    @FXML private Label availableBooksLabel;
    @FXML private Label newUsersLabel;

    private final LaporanDAO laporanDAO = new LaporanDAO();

    @FXML
    public void initialize() {
        loadReportData();
    }

//    ini method untuk memuat data statistik dan ditampilkan di ui
    private void loadReportData() {
        try {
            // Mengambil data dari DAO secara berurutan
            totalUsersLabel.setText(String.valueOf(laporanDAO.getTotalUsers()));
            totalBooksLabel.setText(String.valueOf(laporanDAO.getTotalBooks()));
            activeTransactionsLabel.setText(String.valueOf(laporanDAO.getActiveTransactions()));
            availableBooksLabel.setText(String.valueOf(laporanDAO.getAvailableBooks()));
            newUsersLabel.setText(String.valueOf(laporanDAO.getNewUsersThisMonth()));
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showAlert("Error Database", "Gagal menyinkronkan data statistik terbaru.");
        }
    }

//    ini untuk mengatur tombol refresh saat diklik
    @FXML
    protected void handleRefreshAction() {
        loadReportData();
        // Memberikan umpan balik visual bahwa data telah diperbarui
        AlertHelper.showAlert("Update Berhasil", "Seluruh metrik sistem telah diperbarui berdasarkan data terbaru.");
    }
}
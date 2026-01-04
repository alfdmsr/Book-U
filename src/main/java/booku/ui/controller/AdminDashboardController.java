package booku.ui.controller;

import booku.util.AlertHelper;
import booku.util.NavigationHelper;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.util.Objects;

public class AdminDashboardController {

    @FXML private StackPane contentArea;
    @FXML private Label pageTitle; // Tambahan untuk judul header

    @FXML private Button navUserManagement;
    @FXML private Button navBookManagement;
    @FXML private Button navLaporan;

    private Parent userManagementView;
    private Parent bookManagementView;
    private Parent laporanView;

//    ini untuk inisialisasi awal
    @FXML
    public void initialize() {
        try {
            // 1. Muat View Default (Kelola Pengguna)
            System.out.println("Memuat view pengguna...");
            userManagementView = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/booku/ui/views/kelola-pengguna-view.fxml")));

            // 2. Set Default Tampilan
            contentArea.getChildren().setAll(userManagementView);
            pageTitle.setText("Kelola Pengguna");
            updateActiveButton(navUserManagement);

        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.showAlert("Error Init", "Gagal memuat komponen dashboard: " + e.getMessage());
        } catch (NullPointerException e) {
            e.printStackTrace();
            AlertHelper.showAlert("Error Resource", "File FXML tidak ditemukan. Cek path '/booku/ui/views/'.");
        }
    }

//    ini untuk menghandle manajemen pengguna yang akan ditampilkan ke dashboard admin
    @FXML
    protected void handleShowUserManagement(ActionEvent event) {
        if (userManagementView == null) {
            try {
                userManagementView = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/booku/ui/views/kelola-pengguna-view.fxml")));
            } catch (IOException e) {
                e.printStackTrace();
                return;
            }
        }

        contentArea.getChildren().setAll(userManagementView);
        pageTitle.setText("Kelola Pengguna");
        updateActiveButton(navUserManagement);
    }

//    ini method untuk mengatur manajemen buku yang akan ditampilkan ke dashboard admin
    @FXML
    protected void handleShowBookManagement(ActionEvent event) {
        if (bookManagementView == null) {
            try {
                System.out.println("Memuat view buku...");
                bookManagementView = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/booku/ui/views/kelola-buku-view.fxml")));
            } catch (IOException e) {
                e.printStackTrace();
                AlertHelper.showAlert("Error", "Gagal memuat view buku.");
                return;
            }
        }

        contentArea.getChildren().setAll(bookManagementView);
        pageTitle.setText("Kelola Buku");
        updateActiveButton(navBookManagement);
    }

//    ini method menghandle tampilan laporan
    @FXML
    protected void handleShowLaporan(ActionEvent event) {
        if (laporanView == null) {
            try {
                laporanView = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/booku/ui/views/laporan-view.fxml")));
            } catch (IOException e) {
                e.printStackTrace();
                AlertHelper.showAlert("Error", "Tidak dapat memuat tampilan laporan.");
                return;
            }
        }
        contentArea.getChildren().setAll(laporanView);
        pageTitle.setText("Laporan & Statistik");
        updateActiveButton(navLaporan);
    }

//    ini untuk mengatur tombol logout
    @FXML
    protected void handleLogoutAction(ActionEvent event) {
        NavigationHelper.switchScene(event, "/booku/ui/views/welcome-view.fxml", "Book-U - Selamat Datang");
    }

//    ini untuk mengatur tombol navigasi
    private void updateActiveButton(Button activeButton) {
        // Style untuk tombol TIDAK AKTIF (Default CSS class .admin-nav-button sudah menangani hover)
        String inactiveStyle = "-fx-background-color: transparent; -fx-text-fill: white; -fx-font-weight: normal;";

        // Style untuk tombol AKTIF (Override CSS)
        String activeStyle = "-fx-background-color: white; -fx-text-fill: #1565C0; -fx-font-weight: bold; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 1);";

        // Reset semua tombol
        navUserManagement.setStyle(inactiveStyle);
        navBookManagement.setStyle(inactiveStyle);
        navLaporan.setStyle(inactiveStyle);

        // Set tombol yang dipilih
        activeButton.setStyle(activeStyle);
    }
}
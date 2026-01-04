package booku.dao;

import booku.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LaporanDAO {

//    method untuk mendapatkan jumlah semua pengguna
    public int getTotalUsers() {
        String sql = "SELECT COUNT(*) FROM pengguna";
        return executeCountQuery(sql);
    }

//    method untuk mendapatkan jumlah semua buku
    public int getTotalBooks() {
        String sql = "SELECT COUNT(*) FROM buku";
        return executeCountQuery(sql);
    }

//    method untuk mendapatkan transaksi dengan status disetujui
    public int getActiveTransactions() {
        String sql = "SELECT COUNT(*) FROM pinjaman WHERE status_pinjaman = 'Disetujui'";
        return executeCountQuery(sql);
    }

//    method untuk mendapatkan buku dengan status tersedia
    public int getAvailableBooks() {
        String sql = "SELECT COUNT(*) FROM buku WHERE status_penawaran = 'Tersedia'";
        return executeCountQuery(sql);
    }

//    method untuk mendapatakan pengguna terbaru
    public int getNewUsersThisMonth() {
        String sql = "SELECT COUNT(*) FROM pengguna WHERE tanggal_daftar >= DATE_SUB(CURDATE(), INTERVAL 1 MONTH)";
        // Untuk H2 Database, gunakan: "SELECT COUNT(*) FROM pengguna WHERE tanggal_daftar >= DATEADD('MONTH', -1, CURRENT_DATE)"
        return executeCountQuery(sql);
    }

    // Method helper untuk menghindari pengulangan kode
    private int executeCountQuery(String sql) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error menjalankan query laporan: " + sql);
            e.printStackTrace();
        }
        return 0;
    }
}
package booku.dao;

import booku.model.Dompet;
import booku.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DompetDAO {

//    ini method untuk mencari jumlah poin pada dompet berdasarkan id pengguna
    public Dompet findByIdPengguna(int idPengguna) {
        String sql = "SELECT id_dompet, id_pengguna, total_poin FROM dompet WHERE id_pengguna = ?";
        Dompet dompet = null;

        System.out.println("DEBUG: Mencari dompet untuk idPengguna: " + idPengguna);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idPengguna);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    dompet = new Dompet();
                    dompet.setIdDompet(rs.getInt("id_dompet"));
                    dompet.setIdPengguna(rs.getInt("id_pengguna"));
                    dompet.setTotalPoin(rs.getInt("total_poin"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error saat mencari data dompet: " + e.getMessage());
            e.printStackTrace();
        }
        return dompet;
    }

//    method untuk mengecek saldo pengguna
    public int getSaldo(int idPengguna) {
        String sql = "SELECT total_poin FROM dompet WHERE id_pengguna = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idPengguna);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total_poin");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0; // Default jika error/tidak ditemukan
    }

//    method untuk mentransfer poin untuk (Transaksi antar pengguna)
    public boolean transferPoin(int idPeminjam, int idPemilik, int jumlahPoin) {
        String sqlPotong = "UPDATE dompet SET total_poin = total_poin - ? WHERE id_pengguna = ?";
        String sqlTambah = "UPDATE dompet SET total_poin = total_poin + ? WHERE id_pengguna = ?";

        Connection conn = null;
        PreparedStatement stmtPotong = null;
        PreparedStatement stmtTambah = null;

        try {
            conn = DatabaseConnection.getConnection();

            // 1. Matikan AutoCommit untuk memulai Transaksi
            conn.setAutoCommit(false);

            // 2. Potong Poin Peminjam
            stmtPotong = conn.prepareStatement(sqlPotong);
            stmtPotong.setInt(1, jumlahPoin);
            stmtPotong.setInt(2, idPeminjam);
            int rowsCut = stmtPotong.executeUpdate();

            // 3. Tambah Poin Pemilik
            stmtTambah = conn.prepareStatement(sqlTambah);
            stmtTambah.setInt(1, jumlahPoin);
            stmtTambah.setInt(2, idPemilik);
            int rowsAdd = stmtTambah.executeUpdate();

            // 4. Cek apakah kedua proses berhasil
            if (rowsCut > 0 && rowsAdd > 0) {
                conn.commit(); // Simpan perubahan permanen
                System.out.println("Transaksi Sukses: " + jumlahPoin + " poin dipindahkan.");
                return true;
            } else {
                conn.rollback(); // Batalkan jika salah satu gagal
                System.err.println("Transaksi Gagal: Salah satu update tidak berpengaruh.");
                return false;
            }

        } catch (SQLException e) {
            // Error SQL, lakukan Rollback
            if (conn != null) {
                try {
                    System.err.println("Error SQL, melakukan Rollback...");
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (stmtPotong != null) stmtPotong.close();
                if (stmtTambah != null) stmtTambah.close();
                if (conn != null) {
                    conn.setAutoCommit(true); // Kembalikan ke default
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

//    ini method untuk update dompetnya
    public boolean updateDompet(Dompet dompet) {
        String sql = "UPDATE dompet SET total_poin = ? WHERE id_pengguna = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, dompet.getTotalPoin());
            pstmt.setInt(2, dompet.getIdPengguna());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            return false;
        }
    }
}
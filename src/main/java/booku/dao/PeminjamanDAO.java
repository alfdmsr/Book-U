package booku.dao;

import booku.model.Pinjaman;
import booku.model.PeminjamanDetailDTO;
import booku.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PeminjamanDAO {

//    method untuk mengecek ketersediaan buku sebelum menambahkan data pinjaman baru
    public boolean tambahPeminjaman(Pinjaman pinjaman) {
        String sqlCheck = "SELECT status_penawaran FROM buku WHERE id_buku = ?";
        String sqlInsert = "INSERT INTO pinjaman (id_buku, id_peminjam, id_pemilik, tanggal_ajuan, status_pinjaman, pesan_ajuan) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            // 1. Cek dulu apakah buku statusnya 'Tersedia'
            try (PreparedStatement checkStmt = conn.prepareStatement(sqlCheck)) {
                checkStmt.setInt(1, pinjaman.getIdBuku());
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        String statusBuku = rs.getString("status_penawaran");
                        // Jika buku sedang dipinjam/diblokir, tolak insert
                        if (!"Tersedia".equalsIgnoreCase(statusBuku)) {
                            System.out.println("Gagal: Buku sedang tidak tersedia.");
                            return false;
                        }
                    } else {
                        return false; // Buku tidak ditemukan
                    }
                }
            }

            // 2. Jika aman, lakukan Insert
            try (PreparedStatement pstmt = conn.prepareStatement(sqlInsert)) {
                pstmt.setInt(1, pinjaman.getIdBuku());
                pstmt.setInt(2, pinjaman.getIdPeminjam());
                pstmt.setInt(3, pinjaman.getIdPemilik());
                pstmt.setDate(4, Date.valueOf(pinjaman.getTanggalAjuan()));
                pstmt.setString(5, pinjaman.getStatusPinjaman());
                pstmt.setString(6, pinjaman.getPesanAjuan());
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Helper method untuk mapping ResultSet ke DTO
    private PeminjamanDetailDTO mapToDTO(ResultSet rs) throws SQLException {
        PeminjamanDetailDTO dto = new PeminjamanDetailDTO();
        dto.setIdPinjaman(rs.getInt("id_pinjaman"));
        dto.setIdBuku(rs.getInt("id_buku"));
        dto.setJudulBuku(rs.getString("judul_buku"));
        dto.setIdPeminjam(rs.getInt("id_peminjam"));
        dto.setNamaPeminjam(rs.getString("nama_peminjam"));
        dto.setIdPemilik(rs.getInt("id_pemilik"));
        dto.setNamaPemilik(rs.getString("nama_pemilik"));

        if (rs.getDate("tanggal_ajuan") != null) dto.setTanggalAjuan(rs.getDate("tanggal_ajuan").toLocalDate());
        if (rs.getDate("tanggal_mulai_pinjam") != null) dto.setTanggalMulaiPinjam(rs.getDate("tanggal_mulai_pinjam").toLocalDate());
        if (rs.getDate("tenggat_pengembalian") != null) dto.setTenggatPengembalian(rs.getDate("tenggat_pengembalian").toLocalDate());
        if (rs.getDate("tanggal_pengembalian") != null) dto.setTanggalPengembalian(rs.getDate("tanggal_pengembalian").toLocalDate());

        dto.setStatusPinjaman(rs.getString("status_pinjaman"));
        dto.setPesanAjuan(rs.getString("pesan_ajuan"));
        dto.setPesanPersetujuan(rs.getString("pesan_persetujuan"));
        return dto;
    }

//    ini method untuk mendapatkan detail peminjaman berdasarkan idPinjaman
    public PeminjamanDetailDTO getPeminjamanDetailById(int idPinjaman) {
        String sql = "SELECT p.*, b.judul AS judul_buku, " +
                "up.nama_lengkap AS nama_peminjam, " +
                "um.nama_lengkap AS nama_pemilik " +
                "FROM pinjaman p " +
                "JOIN buku b ON p.id_buku = b.id_buku " +
                "JOIN pengguna up ON p.id_peminjam = up.id_pengguna " +
                "JOIN pengguna um ON p.id_pemilik = um.id_pengguna " +
                "WHERE p.id_pinjaman = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idPinjaman);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapToDTO(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

//    ini method untuk mendapatkan detail peminjaman dari sisi peminjamnya
    public List<PeminjamanDetailDTO> getPeminjamanDetailByPeminjam(int idPeminjam) {
        List<PeminjamanDetailDTO> list = new ArrayList<>();
        String sql = "SELECT p.*, b.judul AS judul_buku, " +
                "up.nama_lengkap AS nama_peminjam, " +
                "um.nama_lengkap AS nama_pemilik " +
                "FROM pinjaman p " +
                "JOIN buku b ON p.id_buku = b.id_buku " +
                "JOIN pengguna up ON p.id_peminjam = up.id_pengguna " +
                "JOIN pengguna um ON p.id_pemilik = um.id_pengguna " +
                "WHERE p.id_peminjam = ? ORDER BY p.id_pinjaman DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idPeminjam);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapToDTO(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

//    methode untuk mendapatkan detail peminjam dari sisi pemilik nya
    public List<PeminjamanDetailDTO> getPeminjamanDetailByPemilik(int idPemilik) {
        List<PeminjamanDetailDTO> list = new ArrayList<>();
        String sql = "SELECT p.*, b.judul AS judul_buku, " +
                "up.nama_lengkap AS nama_peminjam, " +
                "um.nama_lengkap AS nama_pemilik " +
                "FROM pinjaman p " +
                "JOIN buku b ON p.id_buku = b.id_buku " +
                "JOIN pengguna up ON p.id_peminjam = up.id_pengguna " +
                "JOIN pengguna um ON p.id_pemilik = um.id_pengguna " +
                "WHERE p.id_pemilik = ? ORDER BY p.id_pinjaman DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idPemilik);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapToDTO(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // --- FIX BUG DOUBLE BOOKING ---
    // Menggunakan Transaksi Database agar aman
    public boolean setujuiPeminjaman(int idPinjaman, String pesanPersetujuan) {
        LocalDate today = LocalDate.now();
        LocalDate tenggat = today.plusDays(7);

        // SQL 1: Update Pinjaman yang disetujui
        String sqlUpdatePinjaman = "UPDATE pinjaman SET status_pinjaman = 'Disetujui', pesan_persetujuan = ?, tanggal_mulai_pinjam = ?, tenggat_pengembalian = ? WHERE id_pinjaman = ?";

        // SQL 2: Update status Buku jadi 'Sedang Dipinjam' (Agar hilang dari etalase)
        String sqlUpdateBuku = "UPDATE buku SET status_penawaran = 'Sedang Dipinjam' WHERE id_buku = (SELECT id_buku FROM pinjaman WHERE id_pinjaman = ?)";

        // SQL 3: Tolak otomatis request lain untuk buku yang sama
        String sqlTolakLainnya = "UPDATE pinjaman SET status_pinjaman = 'Ditolak', pesan_persetujuan = 'Buku telah dipinjam orang lain' " +
                "WHERE id_buku = (SELECT id_buku FROM pinjaman WHERE id_pinjaman = ?) " +
                "AND status_pinjaman = 'Diajukan' AND id_pinjaman != ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // MULAI TRANSAKSI

            // 1. Update Status Buku Terlebih Dahulu (Locking)
            try (PreparedStatement stmtBuku = conn.prepareStatement(sqlUpdateBuku)) {
                stmtBuku.setInt(1, idPinjaman);
                int updatedRows = stmtBuku.executeUpdate();
                if (updatedRows == 0) {
                    conn.rollback(); // Rollback jika buku tidak ditemukan
                    return false;
                }
            }

            // 2. Setujui Pinjaman Target
            try (PreparedStatement stmtPinjam = conn.prepareStatement(sqlUpdatePinjaman)) {
                stmtPinjam.setString(1, pesanPersetujuan);
                stmtPinjam.setDate(2, Date.valueOf(today));
                stmtPinjam.setDate(3, Date.valueOf(tenggat));
                stmtPinjam.setInt(4, idPinjaman);
                stmtPinjam.executeUpdate();
            }

            // 3. Tolak Permintaan Lain (Auto-Reject)
            try (PreparedStatement stmtTolak = conn.prepareStatement(sqlTolakLainnya)) {
                stmtTolak.setInt(1, idPinjaman); // id_pinjaman untuk subquery cari buku
                stmtTolak.setInt(2, idPinjaman); // id_pinjaman yang sedang disetujui (jangan ditolak)
                stmtTolak.executeUpdate();
            }

            conn.commit(); // SIMPAN SEMUA PERUBAHAN
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

//    ini untuk menolak peminjaman
    public boolean tolakPeminjaman(int idPinjaman) {
        String sql = "UPDATE pinjaman SET status_pinjaman = 'Ditolak' WHERE id_pinjaman = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idPinjaman);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

//    ini untuk memperbarui status peminjaman
    public boolean updateStatusPinjaman(int idPinjaman, String statusBaru) throws SQLException {
        String sql = "UPDATE pinjaman SET status_pinjaman = ? WHERE id_pinjaman = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, statusBaru);
            pstmt.setInt(2, idPinjaman);
            return pstmt.executeUpdate() > 0;
        }
    }

//    ini method untuk konfirmasi pengembalian buku
    public void konfirmasiPengembalian(int idPinjaman, int idBuku) throws SQLException {
        String sqlUpdatePinjaman = "UPDATE pinjaman SET status_pinjaman = 'Selesai', tanggal_pengembalian = ? WHERE id_pinjaman = ?";
        String sqlUpdateBuku = "UPDATE buku SET status_penawaran = 'Tersedia' WHERE id_buku = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement stmtPinjam = conn.prepareStatement(sqlUpdatePinjaman);
                 PreparedStatement stmtBuku = conn.prepareStatement(sqlUpdateBuku)) {

                stmtPinjam.setDate(1, Date.valueOf(java.time.LocalDate.now()));
                stmtPinjam.setInt(2, idPinjaman);
                stmtPinjam.executeUpdate();

                stmtBuku.setInt(1, idBuku);
                stmtBuku.executeUpdate();

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

//    ini method untuk mencari buku yang belum dikembalikan
    public List<PeminjamanDetailDTO> findMenungguPengembalianByPemilik(int idPemilik) throws SQLException {
        List<PeminjamanDetailDTO> list = new ArrayList<>();
        String sql = "SELECT p.*, b.judul AS judul_buku, " +
                "up.nama_lengkap AS nama_peminjam, " +
                "um.nama_lengkap AS nama_pemilik " +
                "FROM pinjaman p " +
                "JOIN buku b ON p.id_buku = b.id_buku " +
                "JOIN pengguna up ON p.id_peminjam = up.id_pengguna " +
                "JOIN pengguna um ON p.id_pemilik = um.id_pengguna " +
                "WHERE p.id_pemilik = ? AND p.status_pinjaman = 'Menunggu Pengembalian' " +
                "ORDER BY p.id_pinjaman DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idPemilik);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapToDTO(rs));
                }
            }
        }
        return list;
    }

//    ini method untuk menghitung buku ayang aktif yang sedang dipinjam
    public int countActiveBorrowedBookByUserId(int idPengguna) {
        String sql = "SELECT COUNT(*) FROM pinjaman WHERE id_peminjam = ? AND status_pinjaman IN ('Disetujui', 'Dipinjam', 'Menunggu Pengembalian')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idPengguna);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
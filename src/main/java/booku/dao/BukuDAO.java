package booku.dao;

import booku.model.Buku;
import booku.model.BukuDenganStatusDTO;
import booku.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BukuDAO {

//    ini method untuk mencari buku populer
    public List<Buku> findPopularBooks(int limit) {
        List<Buku> listBuku = new ArrayList<>();

        String sql = "SELECT id_buku, judul, poin_per_hari, foto_cover_path FROM buku WHERE status_penawaran = 'tersedia' ORDER BY tanggal_ditawarkan DESC LIMIT ?";

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, limit);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Buku buku = new Buku();
                    buku.setIdBuku(rs.getInt("id_buku"));
                    buku.setJudul(rs.getString("judul"));
                    buku.setPoinPerHari(rs.getInt("poin_per_hari"));
                    buku.setFotoCoverPath(rs.getString("foto_cover_path"));
                    listBuku.add(buku);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error saat mengambil data buku populer.");
            e.printStackTrace();
        }

        return listBuku;
    }

// ini method untuk mendapatkan semua buku dengan status tersedia
    public List<Buku> getAllAvailableBooks() {
        List<Buku> bukuList = new ArrayList<>();
        String sql = "SELECT id_buku, judul, penulis, penerbit, foto_cover_path, poin_per_hari FROM buku WHERE status_penawaran = 'tersedia'";

        System.out.println("DEBUG DAO: Menjalankan query untuk mengambil semua buku yang tersedia.");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Buku buku = new Buku();
                    buku.setIdBuku(rs.getInt("id_buku"));
                    buku.setJudul(rs.getString("judul"));
                    buku.setPenulis(rs.getString("penulis"));
                    buku.setPenerbit(rs.getString("penerbit"));
                    buku.setFotoCoverPath(rs.getString("foto_cover_path"));
                    buku.setPoinPerHari(rs.getInt("poin_per_hari"));
                    bukuList.add(buku);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error saat mengambil semua data buku yang tersedia.");
            e.printStackTrace();
        }

        System.out.println("DEBUG DAO: Ditemukan " + bukuList.size() + " buku yang tersedia.");
        return bukuList;
    }

// ini method untuk mencari buku
    public List<Buku> searchBooks(String query, String filterBy) {
        List<Buku> bukuList = new ArrayList<>();
        String sql = "SELECT id_buku, judul, penulis, penerbit, foto_cover_path, poin_per_hari FROM buku WHERE ";

        if ("Judul".equals(filterBy)) {
            sql += "judul LIKE ?";
        } else {
            sql += "penulis LIKE ?";
        }

        System.out.println("DEBUG DAO: Menjalankan query: " + sql);
        System.out.println("DEBUG DAO: Dengan parameter: '%" + query + "%'");

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + query + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Buku buku = new Buku();
                    buku.setIdBuku(rs.getInt("id_buku"));
                    buku.setJudul(rs.getString("judul"));
                    buku.setPenulis(rs.getString("penulis"));
                    buku.setPenerbit(rs.getString("penerbit"));
                    buku.setFotoCoverPath(rs.getString("foto_cover_path"));
                    buku.setPoinPerHari(rs.getInt("poin_per_hari"));
                    bukuList.add(buku);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        System.out.println("DEBUG DAO: Ditemukan " + bukuList.size() + " buku di database.");
        return bukuList;
    }

//    method untuk menghitung buku yang ditawarkan
    public int countOfferedBookByUserId(int idPengguna) {
        String sql = "SELECT COUNT(*) FROM buku WHERE id_pemilik = ?";
        int totalBuku = 0;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idPengguna);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    totalBuku = rs.getInt(1); // Mengambil nilai dari kolom pertama (COUNT(*))
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal menghitung jumlah buku yang ditawarkan untuk user ID: " + idPengguna);
            e.printStackTrace();
        }

        return totalBuku;
    }


//    ini method untuk mendapatkan detail buku berdasarkan id buku
    public Buku getBukuDetailsById(int idBuku) {
        String sql = "SELECT b.id_buku, b.judul, b.penulis, b.penerbit, b.deskripsi_kondisi, b.status_penawaran, b.poin_per_hari, b.foto_cover_path, b.id_pemilik, p.nama_lengkap AS nama_pemilik " +
                "FROM buku b " +
                "LEFT JOIN pengguna p ON b.id_pemilik = p.id_pengguna " +
                "WHERE b.id_buku = ?";

        System.out.println("DEBUG DAO: Menjalankan query getBukuDetailsById untuk ID: " + idBuku);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idBuku);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Buku buku = new Buku();
                    buku.setIdBuku(rs.getInt("id_buku"));
                    buku.setJudul(rs.getString("judul"));
                    buku.setPenulis(rs.getString("penulis"));
                    buku.setPenerbit(rs.getString("penerbit"));
                    buku.setDeskripsiKondisi(rs.getString("deskripsi_kondisi"));
                    buku.setStatusPenawaran(rs.getString("status_penawaran"));
                    buku.setPoinPerHari(rs.getInt("poin_per_hari"));
                    buku.setFotoCoverPath(rs.getString("foto_cover_path"));
                    buku.setNamaPemilik(rs.getString("nama_pemilik"));

                    // Bagian terpenting: mengambil dan menyetel ID pemilik
                    int idPemilik = rs.getInt("id_pemilik");
                    buku.setIdPemilik(idPemilik);
                    System.out.println("DEBUG DAO: id_pemilik dari DB untuk buku ID " + idBuku + " adalah: " + idPemilik);

                    return buku;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error saat mengambil detail buku dengan ID: " + idBuku);
            e.printStackTrace();
        }
        return null;
    }

//    ini method untuk memperbarui buku yang sudah ada
    public boolean updateBuku(Buku buku) {
        String sql = "UPDATE buku SET judul = ?, penulis = ?, isbn = ?, penerbit = ?, tahun_terbit = ?, deskripsi_kondisi = ?, poin_per_hari = ?, foto_cover_path = ? WHERE id_buku = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, buku.getJudul());
            pstmt.setString(2, buku.getPenulis());
            pstmt.setString(3, buku.getIsbn());
            pstmt.setString(4, buku.getPenerbit());
            pstmt.setInt(5, buku.getTahunTerbit());
            pstmt.setString(6, buku.getDeskripsiKondisi());
            pstmt.setInt(7, buku.getPoinPerHari());
            pstmt.setString(8, buku.getFotoCoverPath());
            pstmt.setInt(9, buku.getIdBuku());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error mengupdate buku: " + ex.getMessage());
            return false;
        }
    }

//    ini method untuk menghapus buku yang sudah ada
    public boolean deleteBuku(int idBuku) {
        String checkSql = "SELECT status_penawaran FROM buku WHERE id_buku = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setInt(1, idBuku);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    String status = rs.getString("status_penawaran");
                    if (!"Tersedia".equalsIgnoreCase(status)) {
                        System.err.println("Gagal menghapus: Buku dengan ID " + idBuku + " sedang tidak dalam status 'Tersedia'.");
                        return false; // Jangan hapus jika statusnya bukan 'Tersedia'
                    }
                } else {
                    System.err.println("Gagal menghapus: Buku dengan ID " + idBuku + " tidak ditemukan.");
                    return false;
                }
            }

            // Jika status aman, lanjutkan penghapusan
            String deleteSql = "DELETE FROM buku WHERE id_buku = ?";
            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                deleteStmt.setInt(1, idBuku);
                int affectedRows = deleteStmt.executeUpdate();
                return affectedRows > 0;
            }
        } catch (SQLException ex) {
            System.err.println("Error menghapus buku: " + ex.getMessage());
            return false;
        }
    }


//    ini method buat mendapatkan semua buku dengan status menggunakan id pemilik
    public List<BukuDenganStatusDTO> getAllBukuWithStatusByPemilik(int idPemilik) {
        List<BukuDenganStatusDTO> listBuku = new ArrayList<>();
        String sql = "SELECT b.id_buku, b.judul, b.penulis, b.poin_per_hari, p.status_pinjaman " +
                "FROM buku b " +
                "LEFT JOIN pinjaman p ON b.id_buku = p.id_buku " +
                "WHERE b.id_pemilik = ? " +
                "ORDER BY b.judul";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idPemilik);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                listBuku.add(new BukuDenganStatusDTO(
                        rs.getInt("id_buku"),
                        rs.getString("judul"),
                        rs.getString("penulis"),
                        rs.getInt("poin_per_hari"),
                        rs.getString("status_pinjaman") // Akan null jika tidak ada pinjaman
                ));
            }
        } catch (SQLException ex) {
            System.err.println("Error mengambil data buku dengan status: " + ex.getMessage());
        }
        return listBuku;
    }

//    ini method untuk menambahkan buku
    public boolean tambahBuku(Buku buku) {
        String sql = "INSERT INTO buku (judul, penulis, isbn, penerbit, tahun_terbit, id_pemilik, deskripsi_kondisi, poin_per_hari, status_penawaran, foto_cover_path, tanggal_ditawarkan) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, buku.getJudul());
            pstmt.setString(2, buku.getPenulis());
            pstmt.setString(3, buku.getIsbn());
            pstmt.setString(4, buku.getPenerbit());
            pstmt.setInt(5, buku.getTahunTerbit());
            pstmt.setInt(6, buku.getIdPemilik());
            pstmt.setString(7, buku.getDeskripsiKondisi());
            pstmt.setInt(8, buku.getPoinPerHari());
            pstmt.setString(9, buku.getStatusPenawaran());
            pstmt.setString(10, buku.getFotoCoverPath());
            pstmt.setDate(11, java.sql.Date.valueOf(java.time.LocalDate.now())); // Tanggal ditawarkan adalah hari ini

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    buku.setIdBuku(generatedKeys.getInt(1));
                }
            }

            return affectedRows > 0;
        } catch (SQLException ex) {
            System.err.println("Error menambah buku: " + ex.getMessage());
            return false;
        }
    }

    // --- METHOD UNTUK ADMIN ---
//    ini method untuk mendapatkan semua buku yang ada dalam database
    public int countAllBooks() {
        String sql = "SELECT COUNT(*) FROM buku";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error menghitung total buku: " + e.getMessage());
        }
        return 0;
    }


//    ini method untuk mengambil semua buku beserta nama pemilik dan nama peminjam untuk ditampilkan di halaman admin
    public javafx.collections.ObservableList<Buku> getAllBooksPaginated(int page, int pageSize) {
        javafx.collections.ObservableList<Buku> bookList = javafx.collections.FXCollections.observableArrayList();
        // Query untuk mengambil semua buku beserta nama pemilik dan peminjamnya
        String sql = "SELECT b.id_buku, b.judul, b.penulis, b.penerbit, b.poin_per_hari, b.status_penawaran, b.foto_cover_path, " +
                "p.nama_lengkap AS nama_pemilik " + // Tidak perlu subquery untuk peminjam
                "FROM buku b " +
                "LEFT JOIN pengguna p ON b.id_pemilik = p.id_pengguna " +
                "ORDER BY b.judul ASC " +
                "LIMIT ? OFFSET ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, pageSize);
            pstmt.setInt(2, page * pageSize);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Buku buku = new Buku();
                    buku.setIdBuku(rs.getInt("id_buku"));
                    buku.setJudul(rs.getString("judul"));
                    buku.setPenulis(rs.getString("penulis"));
                    buku.setPenerbit(rs.getString("penerbit"));
                    buku.setPoinPerHari(rs.getInt("poin_per_hari"));
                    buku.setStatusPenawaran(rs.getString("status_penawaran"));
                    buku.setFotoCoverPath(rs.getString("foto_cover_path"));
                    buku.setNamaPemilik(rs.getString("nama_pemilik"));

                    bookList.add(buku);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error mengambil data buku terpaginasi untuk admin: " + e.getMessage());
        }
        return bookList;
    }

//    ini method untuk mencari buku
    public javafx.collections.ObservableList<Buku> searchBooks(String keyword, int page, int pageSize) {
        javafx.collections.ObservableList<Buku> bookList = javafx.collections.FXCollections.observableArrayList();
        String sql = "SELECT b.id_buku, b.judul, b.penulis, b.penerbit, b.poin_per_hari, b.status_penawaran, b.foto_cover_path, " +
                "p.nama_lengkap AS nama_pemilik " + // Tidak perlu subquery untuk peminjam
                "FROM buku b " +
                "LEFT JOIN pengguna p ON b.id_pemilik = p.id_pengguna " +
                "WHERE b.judul LIKE ? " +
                "ORDER BY b.judul ASC " +
                "LIMIT ? OFFSET ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + keyword + "%");
            pstmt.setInt(2, pageSize);
            pstmt.setInt(3, page * pageSize);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Buku buku = new Buku();
                    buku.setIdBuku(rs.getInt("id_buku"));
                    buku.setJudul(rs.getString("judul"));
                    buku.setPenulis(rs.getString("penulis"));
                    buku.setPenerbit(rs.getString("penerbit"));
                    buku.setPoinPerHari(rs.getInt("poin_per_hari"));
                    buku.setStatusPenawaran(rs.getString("status_penawaran"));
                    buku.setFotoCoverPath(rs.getString("foto_cover_path"));
                    buku.setNamaPemilik(rs.getString("nama_pemilik"));

                    bookList.add(buku);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error mencari buku untuk admin: " + e.getMessage());
        }
        return bookList;
    }

//    ini method untuk menghotung total hasi pencarian buku
    public int countSearchResults(String keyword) {
        String sql = "SELECT COUNT(*) FROM buku WHERE judul LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + keyword + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error menghitung hasil pencarian buku: " + e.getMessage());
        }
        return 0;
    }

//    ini method untuk memperbarui status penawaran pada buku (diblokir/ tidak)
    public boolean updateBookStatus(int idBuku, String newStatus) {
        String sql = "UPDATE buku SET status_penawaran = ? WHERE id_buku = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newStatus);
            pstmt.setInt(2, idBuku);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Gagal memperbarui status buku dengan ID: " + idBuku);
            e.printStackTrace();
            return false;
        }
    }

}

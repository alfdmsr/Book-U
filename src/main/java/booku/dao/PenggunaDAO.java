package booku.dao;

import booku.model.Pengguna;
import booku.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PenggunaDAO {

//    ini method untuk mencari pengguna berdasarkan usernamenya
    public Pengguna findByUsername(String username) {
        String sql = "SELECT id_pengguna, username, nama_lengkap, password_hash, email, nim, peran, tanggal_daftar, is_active FROM pengguna WHERE username= ?";
        Pengguna pengguna = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    pengguna = mapResultSetToPengguna(rs); // Method ini aman karena query-nya mengambil password_hash
                }
            }
        } catch (SQLException e) {
            System.err.println(" Error saat mencari pengguna dengan username: " + username);
            e.printStackTrace();
        }
        return pengguna;
    }

//    ini methode untuk menyimpan pengguna
    public boolean save(Pengguna pengguna) {
        String sqlPengguna = "INSERT INTO pengguna (username, password_hash, nama_lengkap, email, nim, peran, is_active) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlDompet = "INSERT INTO dompet (id_pengguna, total_poin) VALUES (?,?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstmtPengguna = conn.prepareStatement(sqlPengguna, PreparedStatement.RETURN_GENERATED_KEYS)) {
                pstmtPengguna.setString(1, pengguna.getUsername());
                pstmtPengguna.setString(2, pengguna.getPasswordHash());
                pstmtPengguna.setString(3, pengguna.getNamaLengkap());
                pstmtPengguna.setString(4, pengguna.getEmail());
                pstmtPengguna.setString(5, pengguna.getNim());
                pstmtPengguna.setString(6, pengguna.getPeran());
                pstmtPengguna.setBoolean(7, true);

                int affectedRows = pstmtPengguna.executeUpdate();

                if (affectedRows == 0) {
                    throw new SQLException("Gagal menyimpan pengguna, tidak ada baris yang terpengaruh!");
                }

                try (ResultSet generatedKeys = pstmtPengguna.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int idPenggunaBaru = generatedKeys.getInt(1);

                        try (PreparedStatement pstmtDompet = conn.prepareStatement(sqlDompet)) {
                            pstmtDompet.setInt(1, idPenggunaBaru);
                            pstmtDompet.setInt(2, 100);
                            pstmtDompet.executeUpdate();
                        }

                        conn.commit();
                        System.out.println("Registrasi berhasil untuk pengguna: " + pengguna.getUsername());
                        return true;
                    } else {
                        throw new SQLException("Gagal menyimpan pengguna, tidak ada ID yang diperoleh!");
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error saat registrasi pengguna.");
            e.printStackTrace();
            return false;
        }
    }

//    ini method untuk mencari pengguna berdasarkan idnya
    public Pengguna findById(int idPengguna) {
        String sql = "SELECT id_pengguna, username, nama_lengkap, password_hash, email, nim, peran, tanggal_daftar, is_active FROM pengguna WHERE id_pengguna = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idPengguna);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPengguna(rs); // Method ini aman karena query-nya mengambil password_hash
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error mencari pengguna berdasarkan ID: " + ex.getMessage());
        }
        return null;
    }

//    ini untuk memperbarui profil pengguna nya
    public boolean updateProfile(Pengguna pengguna) {
        String sql = "UPDATE pengguna SET nama_lengkap = ?, email = ?, nim = ? WHERE id_pengguna = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, pengguna.getNamaLengkap());
            pstmt.setString(2, pengguna.getEmail());
            pstmt.setString(3, pengguna.getNim());
            pstmt.setInt(4, pengguna.getIdPengguna());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error saat memperbarui profil pengguna: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

//    ini method untuk memperbarui password pengguna
    public boolean updatePassword(int idPengguna, String passwordHashBaru) {
        String sql = "UPDATE pengguna SET password_hash = ? WHERE id_pengguna = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, passwordHashBaru);
            pstmt.setInt(2, idPengguna);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error saat memperbarui password pengguna: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // --- Method Helper Umum (Aman untuk query yang mengambil password_hash) ---
    private Pengguna mapResultSetToPengguna(ResultSet rs) throws SQLException {
        Pengguna pengguna = new Pengguna();
        pengguna.setIdPengguna(rs.getInt("id_pengguna"));
        pengguna.setUsername(rs.getString("username"));
        pengguna.setPasswordHash(rs.getString("password_hash")); // Baris ini aman di sini
        pengguna.setNamaLengkap(rs.getString("nama_lengkap"));
        pengguna.setEmail(rs.getString("email"));
        pengguna.setNim(rs.getString("nim"));
        pengguna.setPeran(rs.getString("peran"));

        java.sql.Date sqlDate = rs.getDate("tanggal_daftar");
        if (sqlDate != null) {
            pengguna.setTanggalDaftar(sqlDate.toLocalDate());
        }
        pengguna.setActive(rs.getBoolean("is_active"));
        return pengguna;
    }

    // --- PERBAIKAN: Method Helper Khusus untuk Admin (TIDAK mengambil password_hash) ---
    private Pengguna mapResultSetToPenggunaForAdmin(ResultSet rs) throws SQLException {
        Pengguna pengguna = new Pengguna();
        pengguna.setIdPengguna(rs.getInt("id_pengguna"));
        pengguna.setUsername(rs.getString("username"));
        // --- PERBAIKAN: TAMBAHKAN BARIS INI KEMBALI ---
        pengguna.setNim(rs.getString("nim"));
        pengguna.setNamaLengkap(rs.getString("nama_lengkap"));
        pengguna.setEmail(rs.getString("email"));
        pengguna.setPeran(rs.getString("peran"));

        java.sql.Date sqlDate = rs.getDate("tanggal_daftar");
        if (sqlDate != null) {
            pengguna.setTanggalDaftar(sqlDate.toLocalDate());
        }
        pengguna.setActive(rs.getBoolean("is_active"));
        return pengguna;
    }


//    ini method untuk mendapatkan semua pengguna untuk ditampilkan pada halaman
    public javafx.collections.ObservableList<Pengguna> getAllUsersPaginated(int page, int pageSize) {
        javafx.collections.ObservableList<Pengguna> userList = javafx.collections.FXCollections.observableArrayList();
        // --- PERBAIKAN: TAMBAHKAN 'nim' KEMBALI KE QUERY ---
        String sql = "SELECT id_pengguna, username, nama_lengkap, email, nim, peran, tanggal_daftar, is_active FROM pengguna ORDER BY tanggal_daftar DESC LIMIT ? OFFSET ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, pageSize);
            pstmt.setInt(2, page * pageSize);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    // --- PERBAIKAN: KEMBALI MENGGUNAKAN HELPER YANG SUDAH DIPERBAIKI ---
                    Pengguna pengguna = mapResultSetToPenggunaForAdmin(rs);
                    userList.add(pengguna);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error mengambil data pengguna terpaginasi: " + e.getMessage());
        }
        return userList;
    }

//    ini method untuk menghitung semua pengguna yang ada
    public int countAllUsers() {
        String sql = "SELECT COUNT(*) FROM pengguna";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error menghitung total pengguna: " + e.getMessage());
        }
        return 0;
    }

//    ini method untuk mencari pengguna pada untuk ditampilkan pada halaman admin
    public javafx.collections.ObservableList<Pengguna> searchUsersPaginated(String keyword, int page, int pageSize) {
        javafx.collections.ObservableList<Pengguna> userList = javafx.collections.FXCollections.observableArrayList();
        // --- PERBAIKAN: TAMBAHKAN 'nim' KEMBALI KE QUERY ---
        String sql = "SELECT id_pengguna, username, nama_lengkap, email, nim, peran, tanggal_daftar, is_active FROM pengguna WHERE username LIKE ? OR nama_lengkap LIKE ? OR email LIKE ? ORDER BY tanggal_daftar DESC LIMIT ? OFFSET ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            pstmt.setInt(4, pageSize);
            pstmt.setInt(5, page * pageSize);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    // --- PERBAIKAN: KEMBALI MENGGUNAKAN HELPER YANG SUDAH DIPERBAIKI ---
                    Pengguna pengguna = mapResultSetToPenggunaForAdmin(rs);
                    userList.add(pengguna);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error mencari pengguna: " + e.getMessage());
        }
        return userList;
    }

//    ini method untuk menghitung hasil pencarian
    public int countSearchResults(String keyword) {
        String sql = "SELECT COUNT(*) FROM pengguna WHERE username LIKE ? OR nama_lengkap LIKE ? OR email LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) { // Blok catch untuk Connection dan PreparedStatement
            System.err.println("Error menghitung hasil pencarian: " + e.getMessage());
        }
        return 0;
    }

//    ini method untuk memperbarui status pengguna
    public boolean updateUserStatus(int userId, boolean isActive) {
        String sql = "UPDATE pengguna SET is_active = ? WHERE id_pengguna = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setBoolean(1, isActive);
            pstmt.setInt(2, userId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error memperbarui status pengguna: " + e.getMessage());
            return false;
        }
    }

}
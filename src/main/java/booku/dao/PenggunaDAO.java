package booku.dao;

import booku.model.Pengguna;
import booku.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class PenggunaDAO {
    public Pengguna findByUsername(String username) {
        String sql = "SELECT id_pengguna, username, nama_lengkap, password_hash, email, nim, peran, tanggal_daftar FROM pengguna WHERE username= ?";
        Pengguna pengguna = null;

        try (Connection conn = DatabaseConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    pengguna = new Pengguna();
                    pengguna.setIdPengguna(rs.getInt("id_pengguna"));
                    pengguna.setUsername(rs.getString("username"));
                    pengguna.setPasswordHash(rs.getString("password_hash"));
                    pengguna.setNamaLengkap(rs.getString("nama_lengkap"));
                    pengguna.setEmail(rs.getString("email"));
                    pengguna.setNim(rs.getString("nim"));
                    pengguna.setPeran(rs.getString("peran"));


                    java.sql.Date sqlDate = rs.getDate("tanggal_daftar");
                    if (sqlDate != null) {
                        pengguna.setTanggalDaftar(sqlDate.toLocalDate());
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println(" Error saat mencari pengguna dengan username: " + username);
            e.printStackTrace();
        }
        return pengguna;
    }

    public boolean save(Pengguna pengguna) {
        String sqlPengguna = "INSERT INTO pengguna (username, password_hash, nama_lengkap, email, nim, peran) VALUES (?, ?, ?, ?, ?, ?)";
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
}

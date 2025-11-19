package org.booku.dao.impl;

import org.booku.config.DatabaseConnection;
import org.booku.model.Pengguna;
import org.booku.dao.PenggunaDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PenggunaDAOImpl implements PenggunaDAO {


    // ini untuk mencari berdasarkan username
    @Override
    public Pengguna findByUsername(String username) {
        // Query SQL dengan placeholder '?' untuk mencegah SQL Injection
        String sql = "SELECT id_pengguna, username, password_hash, peran FROM Pengguna WHERE username = ?";

        // Gunakan try-with-resources untuk menutup koneksi secara otomatis
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Set parameter ke placeholder
            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // Jika data ditemukan, buat objek Pengguna
                    Pengguna pengguna = new Pengguna();
                    pengguna.setId(rs.getInt("id_pengguna"));
                    pengguna.setUsername(rs.getString("username"));
                    pengguna.setPassword(rs.getString("password_hash")); // Ingat, ini hanya contoh
                    pengguna.setRole(rs.getString("peran"));       // Akan kita bahas enkripsi nanti

                    System.out.println("DAO: Berhasil menemukan pengguns " + username);
                    return pengguna;
                }
            }
        } catch (SQLException e) {
            System.err.println("DAO : Error saat mencari pengguna dengan username: " + username);
            e.printStackTrace();
        }

        // Jika tidak ditemukan atau terjadi error, kembalikan null
        System.out.println("DAO: Pengguna dengan username " + username + " tidak ditemukan.");
        return null;
    }

    // ... implementasi metode lainnya seperti save(), update(), delete() akan menyusul

}
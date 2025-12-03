package booku.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/booku_db";
    private static final String USER = "root";
    private static final String PASS = "";

    private static Connection connection;

    private DatabaseConnection() {}

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                connection = DriverManager.getConnection(URL, USER, PASS);
                System.out.println("Koneksi ke database berhasil!");

            } catch (SQLException e) {
                System.err.println("Koneksi ke database gagal.");
                e.printStackTrace();
                throw e;
            }
        }
        return connection;
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    System.out.println("Koneksi ke database telah ditutup!");
                }
            } catch (SQLException e) {
                System.err.println("Gagal menutup koneksi.");
                e.printStackTrace();
            }
        }
    }

    // Tambahkan method ini di dalam kelas DatabaseConnection untuk pengujian
    public static void main(String[] args) {
        try {
            // Coba mendapatkan koneksi
            Connection conn = DatabaseConnection.getConnection();

            if (conn != null && !conn.isClosed()) {
                System.out.println("Pengujian koneksi: BERHASIL");
            }

            // Jangan lupa tutup koneksi setelah selesai
            DatabaseConnection.closeConnection();

        } catch (SQLException e) {
            System.err.println("Pengujian koneksi: GAGAL");
            e.printStackTrace();
        }
    }

}

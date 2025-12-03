package booku.service;

import booku.dao.PenggunaDAO;
import booku.model.Pengguna;
import org.mindrot.jbcrypt.BCrypt;

public class PenggunaService {
    private final PenggunaDAO penggunaDAO;

    public PenggunaService() {
        this.penggunaDAO = new PenggunaDAO();
    }

    public Pengguna login(String username, String plainTextPassword) {
        if (username == null || username.isEmpty() || plainTextPassword == null || plainTextPassword.isEmpty()) {
            System.err.println("Username atau password tidak boleh kosong!");
            return null;
        }

//        method untuk mencari pengguna berdasarkan username
        Pengguna pengguna = penggunaDAO.findByUsername(username);
        if (pengguna != null) {
            boolean passwordMatch = BCrypt.checkpw(plainTextPassword, pengguna.getPasswordHash());

            if (passwordMatch) {
                System.out.println("Login Berhasil untuk User: " + username);
                return pengguna;
            } else {
                System.err.println("Login Gagal: Password salah User: " + username);
            }

        } else {
            System.err.println("Login Gagal: Pengguna dengaan username '" + username + "' tidak ditemukan.");
        }
        return null;
    }

    public boolean register(Pengguna pengguna, String plainTextPassword) {
        if (pengguna.getUsername() == null || pengguna.getUsername().isEmpty() || plainTextPassword == null || plainTextPassword.isEmpty() || pengguna.getNamaLengkap() == null || pengguna.getNamaLengkap().isEmpty()) {
            System.err.println("Data registrasi tidak lengkap (username, nama, password harus diisi).");
            return false;
        }

//        untuk memeriksa apakah username sudah ada di database
        if (penggunaDAO.findByUsername(pengguna.getUsername()) != null) {
            System.err.println("Registrasi gagal: Username '" + pengguna.getUsername() + "' sudah digunakan!");
            return false;
        }

//        hash password pengguna sebelum disimpan
        String hashedPassword = BCrypt.hashpw(plainTextPassword, BCrypt.gensalt());
        pengguna.setPasswordHash(hashedPassword);

//       set peraan default ke mahasiswa jika tidak diisi
        if (pengguna.getPeran() == null || pengguna.getPeran().isEmpty()) {
            pengguna.setPeran("mahasiswa");
        }

        boolean isSaved = penggunaDAO.save(pengguna);

        if (isSaved) {
            System.out.println("Registrasi User baru berhasil: " + pengguna.getUsername());
        } else {
            System.err.println("Registrasi User bar Gagal!");
        }

        return isSaved;
    }

}

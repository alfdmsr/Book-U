package booku.model;

import java.time.LocalDate;

public class Pengguna {

    private int idPengguna;
    private String username;
    private String passwordHash;
    private String namaLengkap;
    private String email;
    private String nim;
    private String peran;
    private boolean isActive;
    private LocalDate tanggalDaftar;

    public Pengguna() {}

    public Pengguna(int idPengguna, String username, String email, String passwordHash, String namaLengkap, String nim, String peran, LocalDate tanggalDaftar, boolean isActive) {
        this.idPengguna = idPengguna;
        this.username = username;
        this.passwordHash = passwordHash;
        this.namaLengkap = namaLengkap;
        this.email = email;
        this.nim = nim;
        this.peran = peran;
        this.isActive = isActive;
        this.tanggalDaftar = tanggalDaftar;
    }

    // Getter

    public int getIdPengguna() {
        return idPengguna;
    }

    public String getUsername() {
        return username;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public String getNim() {
        return nim;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getPeran() {
        return peran;
    }

    public LocalDate getTanggalDaftar() {
        return tanggalDaftar;
    }

    public boolean isActive() { return isActive; }

    // Setter
    public void setIdPengguna(int idPengguna) {
        this.idPengguna = idPengguna;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }

    public void setTanggalDaftar(LocalDate tanggalDaftar) {
        this.tanggalDaftar = tanggalDaftar;
    }

    public void setPeran(String peran) {
        this.peran = peran;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    // method untuk mengecek apakah penggguna adalah admin atau bukan
    public boolean isAdmin() {
        return "admin".equals(this.peran);
    }

    @Override
    public String toString() {
        return "Pengguna{" +
                "idPengguna=" + idPengguna +
                ", username='" + username + '\'' +
                ", namaLengkap='" + namaLengkap + '\'' +
                ", peran='" + peran + '\'' +
                '}';
    }
}

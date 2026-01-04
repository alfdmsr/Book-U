package booku.model;

import java.time.LocalDate;

public class Buku {

    private int idBuku;
    private int idPemilik;
    private String judul;
    private String penulis;
    private String isbn;
    private String penerbit;
    private int tahunTerbit;
    private String deskripsiKondisi;
    private int poinPerHari;
    private String statusPenawaran;
    private String fotoCoverPath;
    private LocalDate tanggalDitawarkan;
    private String namaPemilik;
    private String namaPeminjam;

    // buku diberi default 1 agar buku dianggap tersedia (bukan 0/habis)
    private int stok = 1;

    public Buku() {}

    public Buku(int idBuku, int idPemilik, String judul, String penulis, String isbn, String penerbit, int tahunTerbit, String deskripsiKondisi, int poinPerHari, String statusPenawaran, String fotoCoverPath, LocalDate tanggalDitawarkan) {
        this.idBuku = idBuku;
        this.idPemilik = idPemilik;
        this.judul = judul;
        this.penulis = penulis;
        this.isbn = isbn;
        this.penerbit = penerbit;
        this.tahunTerbit = tahunTerbit;
        this.deskripsiKondisi = deskripsiKondisi;
        this.poinPerHari = poinPerHari;
        this.statusPenawaran = statusPenawaran;
        this.fotoCoverPath = fotoCoverPath;
        this.tanggalDitawarkan = tanggalDitawarkan;
    }

    // --- GETTER & SETTER ---
    public int getIdBuku() { return idBuku; }
    public void setIdBuku(int idBuku) { this.idBuku = idBuku; }

    public int getIdPemilik() { return idPemilik; }
    public void setIdPemilik(int idPemilik) { this.idPemilik = idPemilik; }

    public String getJudul() { return judul; }
    public void setJudul(String judul) { this.judul = judul; }

    public String getPenulis() { return penulis; }
    public void setPenulis(String penulis) { this.penulis = penulis; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getPenerbit() { return penerbit; }
    public void setPenerbit(String penerbit) { this.penerbit = penerbit; }

    public int getTahunTerbit() { return tahunTerbit; }
    public void setTahunTerbit(int tahunTerbit) { this.tahunTerbit = tahunTerbit; }

    public String getDeskripsiKondisi() { return deskripsiKondisi; }
    public void setDeskripsiKondisi(String deskripsiKondisi) { this.deskripsiKondisi = deskripsiKondisi; }

    public int getPoinPerHari() { return poinPerHari; }
    public void setPoinPerHari(int poinPerHari) { this.poinPerHari = poinPerHari; }

    public String getStatusPenawaran() { return statusPenawaran; }
    public void setStatusPenawaran(String statusPenawaran) { this.statusPenawaran = statusPenawaran; }

    public String getFotoCoverPath() { return fotoCoverPath; }
    public void setFotoCoverPath(String fotoCoverPath) { this.fotoCoverPath = fotoCoverPath; }

    public String getNamaPemilik() { return namaPemilik; }
    public void setNamaPemilik(String namaPemilik) { this.namaPemilik = namaPemilik; }

    public String getNamaPeminjam() { return namaPeminjam; }
    public void setNamaPeminjam(String namaPeminjam) { this.namaPeminjam = namaPeminjam; }

    public LocalDate getTanggalDitawarkan() { return tanggalDitawarkan; }
    public void setTanggalDitawarkan(LocalDate tanggalDitawarkan) { this.tanggalDitawarkan = tanggalDitawarkan; }

    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }
}
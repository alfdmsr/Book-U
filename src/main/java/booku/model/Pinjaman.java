package booku.model;

import java.time.LocalDate;

public class Pinjaman {

    private int idPinjaman;

    private int idBuku;
    private int idPeminjam;
    private int idPemilik;

    private String statusPinjaman;
    private String pesanAjuan;
    private String pesanPersetujuan;

    private LocalDate tanggalAjuan;
    private LocalDate tanggalMulaiPinjam;
    private LocalDate tenggatPengembalian;
    private LocalDate tanggalPengembalian;

//    Konstruktor
    public Pinjaman() {}

//    Konstruktor untuk mengajukan peminjaman
    public Pinjaman(int idBuku, int idPeminjam, int idPemilik, String pesanAjuan) {
        this.idBuku = idBuku;
        this.idPeminjam = idPeminjam;
        this.idPemilik = idPemilik;
        this.pesanAjuan = pesanAjuan;
        this.statusPinjaman = "Diajukan"; // Default saat awal pengajuan
        this.tanggalAjuan = LocalDate.now();
    }

//    Setter dan Getter
    public int getIdPinjaman() { return idPinjaman; }
    public void setIdPinjaman(int idPinjaman) { this.idPinjaman = idPinjaman; }

    public int getIdBuku() { return idBuku; }
    public void setIdBuku(int idBuku) { this.idBuku = idBuku; }

    public int getIdPeminjam() { return idPeminjam; }
    public void setIdPeminjam(int idPeminjam) { this.idPeminjam = idPeminjam; }

    public int getIdPemilik() { return idPemilik; }
    public void setIdPemilik(int idPemilik) { this.idPemilik = idPemilik; }

    public String getStatusPinjaman() { return statusPinjaman; }
    public void setStatusPinjaman(String statusPinjaman) { this.statusPinjaman = statusPinjaman; }

    public String getPesanAjuan() { return pesanAjuan; }
    public void setPesanAjuan(String pesanAjuan) { this.pesanAjuan = pesanAjuan; }

    public String getPesanPersetujuan() { return pesanPersetujuan; }
    public void setPesanPersetujuan(String pesanPersetujuan) { this.pesanPersetujuan = pesanPersetujuan; }

    public LocalDate getTanggalAjuan() { return tanggalAjuan; }
    public void setTanggalAjuan(LocalDate tanggalAjuan) { this.tanggalAjuan = tanggalAjuan; }

    public LocalDate getTanggalMulaiPinjam() { return tanggalMulaiPinjam; }
    public void setTanggalMulaiPinjam(LocalDate tanggalMulaiPinjam) { this.tanggalMulaiPinjam = tanggalMulaiPinjam; }

    public LocalDate getTenggatPengembalian() { return tenggatPengembalian; }
    public void setTenggatPengembalian(LocalDate tenggatPengembalian) { this.tenggatPengembalian = tenggatPengembalian; }

    public LocalDate getTanggalPengembalian() { return tanggalPengembalian; }
    public void setTanggalPengembalian(LocalDate tanggalPengembalian) { this.tanggalPengembalian = tanggalPengembalian; }
}

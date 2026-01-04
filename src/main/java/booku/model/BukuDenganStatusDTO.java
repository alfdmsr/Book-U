package booku.model;

public class BukuDenganStatusDTO {
    private int idBuku;
    private String judul;
    private String penulis;
    private int poinPerHari;
    private String statusPinjaman;
    private String namaPeminjam;


    public BukuDenganStatusDTO() {
        super();
    }

    public BukuDenganStatusDTO(int idBuku, String judul, String penulis, int poinPerHari, String statusPinjaman) {
        super();
        this.idBuku = idBuku;
        this.judul = judul;
        this.penulis = penulis;
        this.poinPerHari = poinPerHari;
        this.statusPinjaman = statusPinjaman;
    }

//    setter getter
    public int getIdBuku() { return idBuku; }
    public String getJudul() { return judul; }
    public String getPenulis() { return penulis; }
    public int getPoinPerHari() { return poinPerHari; }
    public String getStatusPinjaman() { return statusPinjaman; }
    public String getNamaPeminjam() { return namaPeminjam; }


    public void setStatusPinjaman(String statusPinjaman) {
        this.statusPinjaman = statusPinjaman;
    }

    public void setNamaPeminjam(String namaPeminjam) {
        this.namaPeminjam = namaPeminjam;
    }


}

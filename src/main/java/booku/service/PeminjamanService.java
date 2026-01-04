package booku.service;

import booku.dao.BukuDAO;
import booku.dao.DompetDAO;
import booku.dao.PeminjamanDAO;
import booku.model.Buku;
import booku.model.Pinjaman;
import booku.model.PeminjamanDetailDTO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class PeminjamanService {
    private final PeminjamanDAO peminjamanDAO;
    private final BukuDAO bukuDAO;
    private final DompetDAO dompetDAO;

    public PeminjamanService() {
        this.peminjamanDAO = new PeminjamanDAO();
        this.bukuDAO = new BukuDAO();
        this.dompetDAO = new DompetDAO();
    }

//    ini method untuk mengajukan peminjaman (poin belum dipotong)
    public boolean ajukanPeminjaman(int idBuku, int idPeminjam, String pesanAjuan) {
        try {
            Buku buku = bukuDAO.getBukuDetailsById(idBuku);

            if (buku == null) {
                System.err.println("ajukanPeminjaman: Buku tidak ditemukan.");
                return false;
            }
            if (!"Tersedia".equalsIgnoreCase(buku.getStatusPenawaran())) {
                System.err.println("ajukanPeminjaman: Buku tidak tersedia untuk dipinjam.");
                return false;
            }

            // Buat objek peminjaman dengan status 'Diajukan'
            Pinjaman peminjaman = new Pinjaman();
            peminjaman.setIdBuku(idBuku);
            peminjaman.setIdPeminjam(idPeminjam);
            peminjaman.setIdPemilik(buku.getIdPemilik());
            peminjaman.setPesanAjuan(pesanAjuan);
            peminjaman.setStatusPinjaman("Diajukan");
            peminjaman.setTanggalAjuan(LocalDate.now());

            // 1. Tambahkan data peminjaman
            if (!peminjamanDAO.tambahPeminjaman(peminjaman)) {
                System.err.println("ajukanPeminjaman: Gagal menyimpan data peminjaman.");
                return false;
            }

            // 2. Ubah status buku menjadi 'Diminta'
            buku.setStatusPenawaran("Diminta");
            if (!bukuDAO.updateBuku(buku)) {
                System.err.println("ajukanPeminjaman: Gagal mengupdate status buku.");
                return false;
            }

            System.out.println("INFO: Peminjaman berhasil diajukan. Menunggu persetujuan pemilik.");
            return true;
        } catch (Exception e) {
            System.err.println("Error saat mengajukan peminjaman: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

//    ini method buat menyetujui peminjaman (poin baru dipotong disini)
    public boolean setujuiPeminjaman(int idPinjaman, String pesanPersetujuan) {
        try {
            // 1. Ambil detail data peminjaman
            PeminjamanDetailDTO detail = peminjamanDAO.getPeminjamanDetailById(idPinjaman);
            if (detail == null) {
                System.err.println("setujuiPeminjaman: Data peminjaman tidak ditemukan.");
                return false;
            }

            // 2. Ambil data buku untuk tahu biayanya
            Buku buku = bukuDAO.getBukuDetailsById(detail.getIdBuku());
            if (buku == null) {
                System.err.println("setujuiPeminjaman: Data buku tidak ditemukan.");
                return false;
            }

            // biaya pinjam adalah Poin Per Hari * 1 minggu
            // Untuk saat ini kita pakai nilai dasar 'Poin Per Hari' sebagai biaya flat per peminjaman
            int biayaPoin = buku.getPoinPerHari();

            // 3. CEK SALDO PEMINJAM
            int saldoPeminjam = dompetDAO.getSaldo(detail.getIdPeminjam());
            if (saldoPeminjam < biayaPoin) {
                System.err.println("Gagal: Saldo peminjam (" + saldoPeminjam + ") kurang dari biaya (" + biayaPoin + ")");
                return false;
            }

            // 4. LAKUKAN TRANSFER POIN (Transaksi Atomik)
            // Dari Peminjam -> Ke Pemilik
            boolean transferSukses = dompetDAO.transferPoin(detail.getIdPeminjam(), detail.getIdPemilik(), biayaPoin);

            if (!transferSukses) {
                System.err.println("Gagal melakukan transfer poin.");
                return false;
            }

            // 5. Jika transfer berhasil, Update Status Peminjaman
            if (!peminjamanDAO.setujuiPeminjaman(idPinjaman, pesanPersetujuan)) {
                // Warning: Poin sudah pindah tapi status gagal update. (Idealnya ini satu transaksi DB besar)
                System.err.println("Critical Error: Poin tertransfer tapi status gagal update!");
                return false;
            }

            // 6. Update Status Buku
            buku.setStatusPenawaran("Dipinjam");
            if (!bukuDAO.updateBuku(buku)) {
                System.err.println("Critical Error: Poin tertransfer tapi status buku gagal update!");
                return false;
            }

            System.out.println("INFO: Peminjaman ID " + idPinjaman + " disetujui. " + biayaPoin + " poin dipindahkan.");
            return true;
        } catch (Exception e) {
            System.err.println("Error saat menyetujui peminjaman: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

//    ini method untuk menolak peminnjaman
    public boolean tolakPeminjaman(int idPinjaman) {
        try {
            PeminjamanDetailDTO detail = peminjamanDAO.getPeminjamanDetailById(idPinjaman);
            if (detail == null) return false;

            if (!peminjamanDAO.tolakPeminjaman(idPinjaman)) return false;

            Buku buku = bukuDAO.getBukuDetailsById(detail.getIdBuku());
            if (buku != null) {
                buku.setStatusPenawaran("Tersedia");
                bukuDAO.updateBuku(buku);
            }

            System.out.println("INFO: Peminjaman ID " + idPinjaman + " telah ditolak.");
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public PeminjamanDAO getDao() {
        return this.peminjamanDAO;
    }

//    ini method untuk mengajukan pengembalian
    public boolean ajukanPengembalian(int idPinjaman) {
        try {
            peminjamanDAO.updateStatusPinjaman(idPinjaman, "Menunggu Pengembalian");
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

//    ini method untuk konfirmasi pengembalian
    public boolean konfirmasiPengembalian(int idPinjaman) {
        try {
            PeminjamanDetailDTO detail = peminjamanDAO.getPeminjamanDetailById(idPinjaman);
            if (detail == null) return false;

            peminjamanDAO.konfirmasiPengembalian(idPinjaman, detail.getIdBuku());
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

//    ini untuk mendapatkan semua peminjaman yang memerlukan aksi oleh pemilik
    public List<PeminjamanDetailDTO> getSemuaPeminjamanMemerlukanAksi(int idPemilik) {
        return peminjamanDAO.getPeminjamanDetailByPemilik(idPemilik);
    }
}
package booku.service;

import booku.dao.BukuDAO;
import booku.model.Buku;

public class BukuService {
    private BukuDAO bukuDAO;

    public BukuService() {
            this.bukuDAO = new BukuDAO();
    }

//    method untuk menambahkanbuku di BukuDAO
    public boolean tambahBuku(Buku buku) {
        return bukuDAO.tambahBuku(buku);
    }

//    method untuk mendapatkan buku di BukuDAO
    public BukuDAO getBukuDAO() {
        return this.bukuDAO;
    }

//    method untuk updateBuku di BukuDAO
    public boolean updateBuku(Buku buku) {
        return bukuDAO.updateBuku(buku);
    }

//    method untuk deleteBuku di BukuDAO
    public  boolean deleteBuku(int idBuku) {
        return bukuDAO.deleteBuku(idBuku);
    }
}

package booku.model;

public class Dompet {

    private int idDompet;
    private int idPengguna;
    private int totalPoin;

    public Dompet() {}

    public Dompet(int idDompet, int idPengguna, int totalPoin) {
        this.idDompet = idDompet;
        this.idPengguna = idPengguna;
        this.totalPoin = totalPoin;
    }

    // Getter dan Setter

    public int getIdDompet() {
        return idDompet;
    }

    public void setIdDompet(int idDompet) {
        this.idDompet = idDompet;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        this.idPengguna = idPengguna;
    }

    public int getTotalPoin() {
        return totalPoin;
    }

    public void setTotalPoin(int totalPoin) {
        this.totalPoin = totalPoin;
    }
}

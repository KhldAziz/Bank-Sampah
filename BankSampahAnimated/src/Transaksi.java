public class Transaksi {

    private int idStok;
    private String idGudang;
    private String jenisSampah;
    private double berat;
    private String username;

    public Transaksi(
            int idStok,
            String idGudang,
            String jenisSampah,
            double berat,
            String username) {

        this.idStok = idStok;
        this.idGudang = idGudang;
        this.jenisSampah = jenisSampah;
        this.berat = berat;
        this.username = username;
    }

    public int getIdStok() {

        return idStok;
    }

    public String getIdGudang() {

        return idGudang;
    }

    public String getJenisSampah() {

        return jenisSampah;
    }

    public double getBerat() {

        return berat;
    }

    public String getUsername() {

        return username;
    }
}
import java.time.LocalDateTime;

/**
 * Model untuk riwayat pergerakan stok di tb_log_gudang.
 * Dipakai untuk audit trail: TAMBAH_STOK, KURANGI_STOK, PENYUSUTAN.
 */
public class LogGudang {

    private int idLog;
    private String idGudang;
    private String jenisAktivitas;
    private double beratSebelum;
    private double perubahanBerat;
    private double beratSesudah;
    private String keterangan;
    private LocalDateTime waktuLog;

    public LogGudang(
            int idLog,
            String idGudang,
            String jenisAktivitas,
            double beratSebelum,
            double perubahanBerat,
            double beratSesudah,
            String keterangan,
            LocalDateTime waktuLog) {

        this.idLog = idLog;
        this.idGudang = idGudang;
        this.jenisAktivitas = jenisAktivitas;
        this.beratSebelum = beratSebelum;
        this.perubahanBerat = perubahanBerat;
        this.beratSesudah = beratSesudah;
        this.keterangan = keterangan;
        this.waktuLog = waktuLog;
    }

    public int getIdLog()              { return idLog; }
    public String getIdGudang()        { return idGudang; }
    public String getJenisAktivitas()  { return jenisAktivitas; }
    public double getBeratSebelum()    { return beratSebelum; }
    public double getPerubahanBerat()  { return perubahanBerat; }
    public double getBeratSesudah()    { return beratSesudah; }
    public String getKeterangan()      { return keterangan; }
    public LocalDateTime getWaktuLog() { return waktuLog; }

    @Override
    public String toString() {
        return String.format("[%s] %s | Sebelum: %.2f KG | Perubahan: %+.2f KG | Sesudah: %.2f KG | %s",
                waktuLog, jenisAktivitas, beratSebelum, perubahanBerat, beratSesudah, keterangan);
    }
}

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Gudang — penyusutan dihitung berdasarkan selisih waktu (offline calculation).
 *
 * Cara kerja:
 * - Setiap loadDariDB(), hitung berapa menit sudah berlalu sejak updated_at.
 * - Kurangi 10 KG per menit dari berat, lalu UPDATE ke DB sekaligus.
 * - Ini berarti penyusutan tetap "terjadi" meskipun app dimatikan —
 *   karena dihitung mundur saat app dibuka kembali.
 */
public class Gudang {

    private String idGudang;
    private String namaGudang;
    private double kapasitasMaksimal;
    private double beratSekarang;

    private static final double SUSUT_PER_MENIT = 10.0;

    public Gudang(String idGudang, String namaGudang, double kapasitasMaks) {
        this.idGudang          = idGudang;
        this.namaGudang        = namaGudang;
        this.kapasitasMaksimal = kapasitasMaks;
        this.beratSekarang     = 0;
        loadDariDB();
    }

    // ─────────────────────────────────────────────
    //  Load dari DB + hitung penyusutan offline
    // ─────────────────────────────────────────────
    public void loadDariDB() {
        try {
            Connection conn = KoneksiDB.getKoneksi();
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT berat_sekarang, kapasitas_maks, updated_at " +
                            "FROM tb_kapasitas_gudang WHERE id_gudang = ?");
            ps.setString(1, idGudang);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                double beratDB         = rs.getDouble("berat_sekarang");
                this.kapasitasMaksimal = rs.getDouble("kapasitas_maks");

                // Hitung selisih menit sejak terakhir update
                LocalDateTime updatedAt  = rs.getTimestamp("updated_at")
                        .toLocalDateTime();
                LocalDateTime sekarang   = LocalDateTime.now();
                long menitBerlalu        = ChronoUnit.MINUTES.between(updatedAt, sekarang);

                if (menitBerlalu > 0 && beratDB > 0) {
                    double totalSusut = menitBerlalu * SUSUT_PER_MENIT;
                    double beratBaru  = Math.max(0, beratDB - totalSusut);

                    // Catat log penyusutan offline ke tb_log_gudang
                    if (beratDB != beratBaru) {
                        simpanLogPenyusutan(beratDB, -(beratDB - beratBaru), beratBaru,
                                String.format("Penyusutan offline %d menit (%.1f KG)",
                                        menitBerlalu, beratDB - beratBaru));
                    }

                    // Update DB dengan berat terbaru
                    updateBeratDB(beratBaru);
                    this.beratSekarang = beratBaru;
                } else {
                    this.beratSekarang = beratDB;
                }
            }

        } catch (Exception e) {
            System.out.println("Gagal load gudang: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    //  Tambah sampah
    // ─────────────────────────────────────────────
    public void tambahSampah(double berat) throws WarehouseFullException {

        if (berat <= 0)
            throw new IllegalArgumentException("Berat harus lebih dari 0 KG");

        loadDariDB(); // refresh + hitung penyusutan terbaru dulu

        if (beratSekarang + berat > kapasitasMaksimal)
            throw new WarehouseFullException("Gudang penuh!");

        double sebelum = beratSekarang;
        double baru    = beratSekarang + berat;

        updateBeratDB(baru);
        this.beratSekarang = baru;

        simpanLog("TAMBAH_STOK", sebelum, berat, baru, "Penambahan stok sampah");
    }

    // ─────────────────────────────────────────────
    //  Kurangi stok manual
    // ─────────────────────────────────────────────
    public void kurangiSampah(double berat, String ket) {

        if (berat <= 0)
            throw new IllegalArgumentException("Berat harus lebih dari 0 KG");

        loadDariDB();

        if (berat > beratSekarang)
            throw new IllegalArgumentException("Pengurangan melebihi stok!");

        double sebelum = beratSekarang;
        double baru    = beratSekarang - berat;

        updateBeratDB(baru);
        this.beratSekarang = baru;

        simpanLog("KURANGI_STOK", sebelum, -berat, baru,
                ket != null ? ket : "Pengurangan stok manual");
    }

    // ─────────────────────────────────────────────
    //  Update berat + timestamp di DB
    // ─────────────────────────────────────────────
    private void updateBeratDB(double beratBaru) {
        try {
            Connection conn = KoneksiDB.getKoneksi();
            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE tb_kapasitas_gudang " +
                            "SET berat_sekarang = ?, updated_at = NOW() " +
                            "WHERE id_gudang = ?");
            ps.setDouble(1, beratBaru);
            ps.setString(2, idGudang);
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Gagal update DB: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    //  Log helpers
    // ─────────────────────────────────────────────
    private void simpanLogPenyusutan(double sebelum, double perubahan,
                                     double sesudah, String ket) {
        simpanLog("PENYUSUTAN", sebelum, perubahan, sesudah, ket);
    }

    private void simpanLog(String jenis, double sebelum,
                           double perubahan, double sesudah, String ket) {
        try {
            Connection conn = KoneksiDB.getKoneksi();
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO tb_log_gudang " +
                            "(id_gudang, jenis_aktivitas, berat_sebelum, perubahan_berat, " +
                            "berat_sesudah, keterangan, waktu_log) VALUES (?,?,?,?,?,?,?)");
            ps.setString(1, idGudang);
            ps.setString(2, jenis);
            ps.setDouble(3, sebelum);
            ps.setDouble(4, perubahan);
            ps.setDouble(5, sesudah);
            ps.setString(6, ket);
            ps.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Gagal simpan log: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    //  Status kapasitas
    // ─────────────────────────────────────────────
    public enum StatusKapasitas { NORMAL, WARNING, DANGER, PENUH }

    public StatusKapasitas getStatusKapasitas() {
        double persen = (beratSekarang / kapasitasMaksimal) * 100;
        if (persen >= 100) return StatusKapasitas.PENUH;
        if (persen >= 90)  return StatusKapasitas.DANGER;
        if (persen >= 80)  return StatusKapasitas.WARNING;
        return StatusKapasitas.NORMAL;
    }

    public double getBeratSekarang()     { return beratSekarang; }
    public double getKapasitasMaksimal() { return kapasitasMaksimal; }
    public String getIdGudang()          { return idGudang; }
}

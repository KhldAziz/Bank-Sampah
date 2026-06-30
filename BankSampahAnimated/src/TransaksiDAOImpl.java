import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransaksiDAOImpl implements TransaksiDAO {

    @Override
    public List<Transaksi> getAllData() {

        List<Transaksi> list = new ArrayList<>();

        try {

            Connection conn = KoneksiDB.getKoneksi();

            String sql = "SELECT * FROM tb_stok_sampah";

            PreparedStatement ps = conn.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Transaksi transaksi = new Transaksi(
                        rs.getInt("id_stok"),
                        rs.getString("id_gudang"),
                        rs.getString("jenis_sampah"),
                        rs.getDouble("berat_sekarang"),
                        rs.getString("username")
                );

                list.add(transaksi);
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return list;
    }

    // ─────────────────────────────────────────────
    //  3. RIWAYAT PERGERAKAN STOK
    //     Ambil semua log dari tb_log_gudang
    //     untuk gudang tertentu (audit trail).
    // ─────────────────────────────────────────────
    @Override
    public List<LogGudang> getRiwayatPergerakan(String idGudang) {

        return getRiwayatPergerakan(idGudang, null);
    }

    @Override
    public List<LogGudang> getRiwayatPergerakan(
            String idGudang,
            String jenisAktivitas) {

        List<LogGudang> list = new ArrayList<>();

        try {

            Connection conn = KoneksiDB.getKoneksi();

            String sql;

            if (jenisAktivitas != null && !jenisAktivitas.isBlank()) {

                sql = "SELECT * FROM tb_log_gudang " +
                        "WHERE id_gudang = ? AND jenis_aktivitas = ? " +
                        "ORDER BY waktu_log DESC";

            } else {

                sql = "SELECT * FROM tb_log_gudang " +
                        "WHERE id_gudang = ? " +
                        "ORDER BY waktu_log DESC";
            }

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idGudang);

            if (jenisAktivitas != null && !jenisAktivitas.isBlank()) {
                ps.setString(2, jenisAktivitas);
            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                LogGudang log = new LogGudang(
                        rs.getInt("id_log"),
                        rs.getString("id_gudang"),
                        rs.getString("jenis_aktivitas"),
                        rs.getDouble("berat_sebelum"),
                        rs.getDouble("perubahan_berat"),
                        rs.getDouble("berat_sesudah"),
                        rs.getString("keterangan"),
                        rs.getTimestamp("waktu_log").toLocalDateTime()
                );

                list.add(log);
            }

        } catch (Exception e) {
            System.out.println("Gagal ambil riwayat: " + e.getMessage());
        }

        return list;
    }
}

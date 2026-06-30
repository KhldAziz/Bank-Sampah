import java.util.List;

public interface TransaksiDAO {

    List<Transaksi> getAllData();

    // ─────────────────────────────────────────────
    //  3. RIWAYAT PERGERAKAN STOK
    //     Audit trail: tambah, kurang, penyusutan
    // ─────────────────────────────────────────────
    List<LogGudang> getRiwayatPergerakan(String idGudang);

    List<LogGudang> getRiwayatPergerakan(String idGudang, String jenisAktivitas);
}

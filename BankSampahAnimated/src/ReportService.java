import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.List;

public class ReportService {

    private TransaksiDAO dao = new TransaksiDAOImpl();

    // FIXED: Menggunakan List<Transaksi> yang benar
    public List<Transaksi> getAllData() {
        return dao.getAllData();
    }

    public void exportCSV(File file) throws Exception {
        // FIXED: Menggunakan List<Transaksi> yang benar
        List<Transaksi> list = dao.getAllData();

        FileWriter fw = new FileWriter(file);
        BufferedWriter bw = new BufferedWriter(fw);

        bw.write("ID Stok;ID Gudang;Jenis Sampah;Berat;Username");
        bw.newLine();

        for (Transaksi t : list) {
            String row = t.getIdStok() + ";"
                    + t.getIdGudang() + ";"
                    + t.getJenisSampah() + ";"
                    + t.getBerat() + ";"
                    + t.getUsername();

            bw.write(row);
            bw.newLine();

            Thread.sleep(50);
        }

        bw.close();
        fw.close();
    }
}
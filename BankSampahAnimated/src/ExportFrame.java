import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.List;

public class ExportFrame extends JFrame {

    private JButton btnExport;
    private JProgressBar progressBar;
    private JLabel lblStatus;

    public ExportFrame() {
        setTitle("Export CSV - Versi SwingWorker");
        setSize(450, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new FlowLayout(FlowLayout.CENTER, 20, 15));

        btnExport = new JButton("Export Laporan");
        btnExport.setPreferredSize(new Dimension(200, 40));
        add(btnExport);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(380, 25));
        progressBar.setVisible(false);
        add(progressBar);

        lblStatus = new JLabel("Siap export...");
        lblStatus.setPreferredSize(new Dimension(380, 25));
        lblStatus.setHorizontalAlignment(SwingConstants.CENTER);
        add(lblStatus);

        btnExport.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("Laporan_Bank_Sampah.csv"));
            int result = chooser.showSaveDialog(this);

            if (result == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                startExportWorker(file);
            }
        });
    }

    private void startExportWorker(File fileTarget) {
        btnExport.setEnabled(false);
        progressBar.setVisible(true);
        progressBar.setValue(0);
        lblStatus.setText("Sedang memproses laporan di latar belakang...");

        SwingWorker<Void, Integer> worker = new SwingWorker<Void, Integer>() {
            @Override
            protected Void doInBackground() throws Exception {
                ReportService service = new ReportService();

                // FIXED: Menggunakan List<Transaksi> yang benar
                List<Transaksi> data = service.getAllData();
                int total = data.size();

                if (total > 0) {
                    for (int i = 1; i <= total; i++) {
                        Thread.sleep(100);
                        int progress = (int) ((i / (double) total) * 100);
                        publish(progress);
                    }
                } else {
                    for (int i = 0; i <= 100; i += 20) {
                        Thread.sleep(150);
                        publish(i);
                    }
                }

                service.exportCSV(fileTarget);
                return null;
            }

            @Override
            protected void process(List<Integer> chunks) {
                for (Integer progress : chunks) {
                    progressBar.setValue(progress);
                }
            }

            @Override
            protected void done() {
                try {
                    get();
                    progressBar.setValue(100);
                    lblStatus.setText("Laporan selesai diunduh!");
                    JOptionPane.showMessageDialog(
                            ExportFrame.this,
                            "Sukses Ekspor!",
                            "Berhasil",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                } catch (Exception ex) {
                    lblStatus.setText("Gagal: " + ex.getMessage());
                    JOptionPane.showMessageDialog(
                            ExportFrame.this,
                            "Error: " + ex.getMessage(),
                            "Gagal",
                            JOptionPane.ERROR_MESSAGE
                    );
                } finally {
                    btnExport.setEnabled(true);
                    progressBar.setVisible(false);
                }
            }
        };

        worker.execute();
    }
}
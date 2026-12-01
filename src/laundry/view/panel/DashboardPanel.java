package laundry.view.panel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

import laundry.dao.DashboardDao;
import laundry.util.FormatUtil;
import laundry.view.UIStyle;

public class DashboardPanel extends JPanel implements PanelMuatUlang {

    private static final long serialVersionUID = 1L;

    private final JLabel nilaiPesananHariIni = labelNilaiAwal();
    private final JLabel nilaiAntrean = labelNilaiAwal();
    private final JLabel nilaiSiapDiambil = labelNilaiAwal();
    private final JLabel nilaiPendapatan = labelNilaiAwal();
    private final JLabel keteranganStatistik = UIStyle.buatLabelRedup(
            "Memuat statistik...");
    private final JLabel keteranganPesanan = UIStyle.buatLabelRedup("Memuat pesanan...");
    private final DefaultTableModel modelPesanan = new DefaultTableModel(
            new String[] {"Kode Nota", "Pelanggan", "Layanan", "Status", "Total"}, 0) {
        private static final long serialVersionUID = 1L;
        @Override public boolean isCellEditable(int baris, int kolom) { return false; }
    };
    private final JTable tabelPesanan = new JTable(modelPesanan);

    public DashboardPanel() {
        super(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(
                UIStyle.JARAK, UIStyle.JARAK, UIStyle.JARAK, UIStyle.JARAK));

        JPanel konten = new JPanel(new BorderLayout(0, UIStyle.JARAK));
        konten.setOpaque(false);
        konten.add(buatBagianAtas(), BorderLayout.NORTH);
        konten.add(buatTabelRingkasan(), BorderLayout.CENTER);
        add(konten, BorderLayout.CENTER);

    }

    private JPanel buatBagianAtas() {
        JPanel bagianAtas = new JPanel(new BorderLayout(0, UIStyle.JARAK));
        bagianAtas.setOpaque(false);

        JPanel identitas = new JPanel(new GridLayout(0, 1, 0, 4));
        identitas.setOpaque(false);
        identitas.add(UIStyle.buatJudul("Dashboard"));
        identitas.add(UIStyle.buatLabelRedup(
                "Ringkasan aktivitas dan pesanan laundry hari ini."));

        JPanel kartuStatistik = new JPanel(new GridLayout(1, 4, UIStyle.JARAK, 0));
        kartuStatistik.setOpaque(false);
        kartuStatistik.add(buatKartuStatistik("Pesanan Hari Ini", nilaiPesananHariIni,
                UIStyle.SOFT_BLUE));
        kartuStatistik.add(buatKartuStatistik("Antrean", nilaiAntrean,
                UIStyle.LAVENDER));
        kartuStatistik.add(buatKartuStatistik("Siap Diambil", nilaiSiapDiambil,
                UIStyle.MINT));
        kartuStatistik.add(buatKartuStatistik("Pendapatan Hari Ini", nilaiPendapatan,
                UIStyle.SURFACE));

        JPanel grup = new JPanel(new BorderLayout(0, 6));
        grup.setOpaque(false);
        grup.add(kartuStatistik, BorderLayout.CENTER);
        grup.add(keteranganStatistik, BorderLayout.SOUTH);

        bagianAtas.add(identitas, BorderLayout.NORTH);
        bagianAtas.add(grup, BorderLayout.CENTER);
        return bagianAtas;
    }

    private JPanel buatKartuStatistik(String judul, JLabel nilai, Color warna) {
        JPanel kartu = UIStyle.buatKartu(new BorderLayout(0, 8), warna);
        kartu.add(UIStyle.buatLabelRedup(judul), BorderLayout.NORTH);
        nilai.setHorizontalAlignment(SwingConstants.LEFT);
        kartu.add(nilai, BorderLayout.CENTER);
        kartu.setPreferredSize(new Dimension(0, 94));
        return kartu;
    }

    private JPanel buatTabelRingkasan() {
        JPanel kartu = UIStyle.buatKartu(new BorderLayout(0, 10));
        kartu.add(UIStyle.buatSubjudul("Pesanan Terbaru"), BorderLayout.NORTH);

        JScrollPane scroll = UIStyle.buatScrollTabel(tabelPesanan);
        scroll.setPreferredSize(new Dimension(0, 220));

        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.setOpaque(false);
        isi.add(keteranganPesanan, BorderLayout.NORTH);
        isi.add(scroll, BorderLayout.CENTER);
        kartu.add(isi, BorderLayout.CENTER);
        return kartu;
    }

    @Override
    public void muatUlang() {
        new SwingWorker<DataDashboard, Void>() {
            @Override
            protected DataDashboard doInBackground() throws SQLException {
                DashboardDao dao = new DashboardDao();
                LocalDate hariIni = LocalDate.now();
                Ringkasan statistik = new Ringkasan(
                        dao.hitungPesananHariIni(hariIni),
                        dao.hitungAntrean(),
                        dao.hitungPesananSiapDiambil(),
                        dao.hitungPendapatanHariIni(hariIni));
                return new DataDashboard(statistik, dao.ambilPesananTerbaru());
            }

            @Override
            protected void done() {
                try {
                    DataDashboard data = get();
                    Ringkasan ringkasan = data.statistik;
                    nilaiPesananHariIni.setText(String.valueOf(ringkasan.pesananHariIni));
                    nilaiAntrean.setText(String.valueOf(ringkasan.antrean));
                    nilaiSiapDiambil.setText(String.valueOf(ringkasan.siapDiambil));
                    nilaiPendapatan.setText(FormatUtil.formatRupiah(ringkasan.pendapatan));
                    keteranganStatistik.setText("Diperbarui dari data dashboard hari ini.");
                    modelPesanan.setRowCount(0);
                    for (Map<String, Object> item : data.pesananTerbaru) {
                        BigDecimal total = (BigDecimal) item.get("total");
                        modelPesanan.addRow(new Object[] {
                            item.get("kode_nota"), item.get("nama_pelanggan"),
                            item.get("daftar_layanan"), item.get("status"),
                            FormatUtil.formatRupiah(total)
                        });
                    }
                    keteranganPesanan.setText(data.pesananTerbaru.isEmpty()
                            ? "Belum ada pesanan di database."
                            : "Pesanan terbaru dari database.");
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    tandaiTidakTersedia("Pemuatan dashboard dibatalkan.");
                } catch (ExecutionException exception) {
                    Throwable sebab = exception.getCause();
                    tandaiTidakTersedia(sebab == null
                            ? exception.getMessage() : sebab.getMessage());
                }
            }
        }.execute();
    }

    private void tandaiTidakTersedia(String sebab) {
        String pesan = sebab == null || sebab.isBlank()
                ? "Kesalahan database tidak diketahui."
                : sebab;
        nilaiPesananHariIni.setText("—");
        nilaiAntrean.setText("—");
        nilaiSiapDiambil.setText("—");
        nilaiPendapatan.setText("—");
        keteranganStatistik.setText("Dashboard gagal dimuat: " + pesan);
        modelPesanan.setRowCount(0);
        keteranganPesanan.setText("Dashboard gagal dimuat: " + pesan);
    }

    private static JLabel labelNilaiAwal() {
        JLabel label = UIStyle.buatSubjudul("...");
        return label;
    }

    private static final class Ringkasan {
        private final int pesananHariIni;
        private final int antrean;
        private final int siapDiambil;
        private final BigDecimal pendapatan;

        private Ringkasan(int pesananHariIni, int antrean, int siapDiambil,
                BigDecimal pendapatan) {
            this.pesananHariIni = pesananHariIni;
            this.antrean = antrean;
            this.siapDiambil = siapDiambil;
            this.pendapatan = pendapatan;
        }
    }

    private static final class DataDashboard {
        private final Ringkasan statistik;
        private final List<Map<String, Object>> pesananTerbaru;

        private DataDashboard(Ringkasan statistik,
                List<Map<String, Object>> pesananTerbaru) {
            this.statistik = statistik;
            this.pesananTerbaru = pesananTerbaru;
        }
    }
}

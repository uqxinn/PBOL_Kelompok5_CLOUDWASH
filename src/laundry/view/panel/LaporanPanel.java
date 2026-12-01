package laundry.view.panel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

import laundry.exception.ValidasiException;
import laundry.model.KategoriLayanan;
import laundry.model.StatusPesanan;
import laundry.service.KategoriLayananService;
import laundry.service.LaporanService;
import laundry.util.FormatUtil;
import laundry.util.PdfExporter;
import laundry.view.UIStyle;

public class LaporanPanel extends JPanel implements PanelMuatUlang {
    private static final long serialVersionUID = 1L;
    private static final String SEMUA = "Semua";
    private static final String[] KOLOM_RIWAYAT = {"Kode Nota", "Tanggal Masuk", "Estimasi", "Pelanggan", "Petugas", "Layanan", "Status", "Pembayaran", "Subtotal", "Diskon", "Total"};
    private static final String[] KOLOM_BELUM_DIAMBIL = {"Kode Nota", "Tanggal Masuk", "Estimasi", "Pelanggan", "No. HP", "Total"};
    private static final String[] KOLOM_OMZET = {"Tanggal Bayar", "Jumlah Transaksi", "Total Omzet"};

    private final LaporanService laporanService;
    private final KategoriLayananService kategoriService;
    private final List<Map<String, Object>> riwayat = new ArrayList<>();
    private final List<Map<String, Object>> belumDiambil = new ArrayList<>();
    private final List<Map<String, Object>> omzet = new ArrayList<>();

    private final JSpinner riwayatDari = buatPemilihTanggal(LocalDate.now().withDayOfMonth(1));
    private final JSpinner riwayatSampai = buatPemilihTanggal(LocalDate.now());
    private final JComboBox<Object> status = buatPilihanStatus();
    private final JComboBox<Object> kategori = new JComboBox<>();
    private final DefaultTableModel modelRiwayat = modelTabel(KOLOM_RIWAYAT);
    private final JTable tabelRiwayat = new JTable(modelRiwayat);
    private final JLabel ringkasanRiwayat = UIStyle.buatSubjudul("0 pesanan | Total Rp0");

    private final DefaultTableModel modelBelumDiambil = modelTabel(KOLOM_BELUM_DIAMBIL);
    private final JTable tabelBelumDiambil = new JTable(modelBelumDiambil);

    private final JSpinner omzetDari = buatPemilihTanggal(LocalDate.now().withDayOfMonth(1));
    private final JSpinner omzetSampai = buatPemilihTanggal(LocalDate.now());
    private final DefaultTableModel modelOmzet = modelTabel(KOLOM_OMZET);
    private final JTable tabelOmzet = new JTable(modelOmzet);
    private final JLabel ringkasanOmzet = UIStyle.buatSubjudul("Total omzet: Rp0");

    public LaporanPanel(LaporanService laporanService, KategoriLayananService kategoriService) {
        super(new BorderLayout());
        this.laporanService = laporanService;
        this.kategoriService = kategoriService;
        setBackground(UIStyle.BACKGROUND);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(UIStyle.JARAK, UIStyle.JARAK, UIStyle.JARAK, UIStyle.JARAK));

        JPanel isi = new JPanel(new BorderLayout(0, UIStyle.JARAK)); isi.setOpaque(false);
        isi.add(UIStyle.buatJudul("Laporan"), BorderLayout.NORTH);
        JTabbedPane tab = new JTabbedPane();
        tab.setFont(UIStyle.FONT_BIASA); tab.setForeground(UIStyle.TEXT);
        tab.addTab("Riwayat Pesanan", buatTabRiwayat());
        tab.addTab("Belum Diambil", buatTabBelumDiambil());
        tab.addTab("Omzet Harian", buatTabOmzet());
        isi.add(tab, BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);

        pasangMenuTabel(tabelRiwayat, "Riwayat Pesanan");
        pasangMenuTabel(tabelBelumDiambil, "Pesanan Belum Diambil");
        pasangMenuTabel(tabelOmzet, "Omzet Harian");

        muatUlang();
    }

    @Override
    public void muatUlang() {
        muatKategori();
        cariRiwayat();
        muatBelumDiambil();
        cariOmzet();
    }

    private JPanel buatTabRiwayat() {
        JPanel panel = new JPanel(new BorderLayout(UIStyle.JARAK, UIStyle.JARAK)); panel.setOpaque(false);
        JPanel filter = UIStyle.buatKartu(new BorderLayout(UIStyle.JARAK, 0));
        JPanel input = new JPanel(new GridLayout(0, 2, UIStyle.JARAK, UIStyle.JARAK)); input.setOpaque(false);
        input.add(UIStyle.buatLabel("Tanggal masuk dari")); input.add(riwayatDari);
        input.add(UIStyle.buatLabel("Tanggal masuk sampai")); input.add(riwayatSampai);
        input.add(UIStyle.buatLabel("Status pesanan")); input.add(status);
        input.add(UIStyle.buatLabel("Kategori layanan")); input.add(kategori);
        JPanel aksi = new JPanel(new GridLayout(0, 1, 0, UIStyle.JARAK / 2)); aksi.setOpaque(false);
        aksi.add(tombol("Terapkan / Cari", this::cariRiwayat));
        aksi.add(tombol("Reset", this::resetRiwayat));
        filter.add(input, BorderLayout.CENTER); filter.add(aksi, BorderLayout.EAST);
        JPanel hasil = UIStyle.buatKartu(new BorderLayout(0, UIStyle.JARAK));
        hasil.add(ringkasanRiwayat, BorderLayout.NORTH); hasil.add(UIStyle.buatScrollTabel(tabelRiwayat), BorderLayout.CENTER);
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT)); bawah.setOpaque(false);
        bawah.add(tombol("Ekspor PDF", () -> eksporPdf("Riwayat Pesanan", tabelRiwayat,
                "Periode: " + FormatUtil.formatTanggal(tanggal(riwayatDari)) + " sampai "
                        + FormatUtil.formatTanggal(tanggal(riwayatSampai)) + " | " + ringkasanRiwayat.getText())));
        hasil.add(bawah, BorderLayout.SOUTH);
        panel.add(filter, BorderLayout.NORTH); panel.add(hasil, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatTabBelumDiambil() {
        JPanel panel = UIStyle.buatPanel(new BorderLayout(UIStyle.JARAK, UIStyle.JARAK));
        JPanel hasil = UIStyle.buatKartu(new BorderLayout(0, UIStyle.JARAK));
        hasil.add(UIStyle.buatSubjudul("Pesanan selesai yang belum diambil"), BorderLayout.NORTH);
        hasil.add(UIStyle.buatScrollTabel(tabelBelumDiambil), BorderLayout.CENTER);
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT)); bawah.setOpaque(false);
        bawah.add(tombol("Muat Ulang", this::muatBelumDiambil));
        bawah.add(tombol("Ekspor PDF", () -> eksporPdf("Pesanan Belum Diambil", tabelBelumDiambil,
                "Jumlah pesanan belum diambil: " + tabelBelumDiambil.getRowCount())));
        hasil.add(bawah, BorderLayout.SOUTH); panel.add(hasil, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatTabOmzet() {
        JPanel panel = new JPanel(new BorderLayout(UIStyle.JARAK, UIStyle.JARAK)); panel.setOpaque(false);
        JPanel filter = UIStyle.buatKartu(new BorderLayout(UIStyle.JARAK, 0));
        JPanel input = new JPanel(new GridLayout(0, 2, UIStyle.JARAK, UIStyle.JARAK)); input.setOpaque(false);
        input.add(UIStyle.buatLabel("Tanggal bayar dari")); input.add(omzetDari);
        input.add(UIStyle.buatLabel("Tanggal bayar sampai")); input.add(omzetSampai);
        JPanel aksi = new JPanel(new GridLayout(0, 1, 0, UIStyle.JARAK / 2)); aksi.setOpaque(false);
        aksi.add(tombol("Tampilkan / Cari", this::cariOmzet));
        aksi.add(tombol("Ekspor PDF", () -> eksporPdf("Omzet Harian", tabelOmzet,
                "Periode: " + FormatUtil.formatTanggal(tanggal(omzetDari)) + " sampai "
                        + FormatUtil.formatTanggal(tanggal(omzetSampai)) + " | " + ringkasanOmzet.getText())));
        filter.add(input, BorderLayout.CENTER); filter.add(aksi, BorderLayout.EAST);
        JPanel hasil = UIStyle.buatKartu(new BorderLayout(0, UIStyle.JARAK));
        hasil.add(ringkasanOmzet, BorderLayout.NORTH); hasil.add(UIStyle.buatScrollTabel(tabelOmzet), BorderLayout.CENTER);
        panel.add(filter, BorderLayout.NORTH); panel.add(hasil, BorderLayout.CENTER);
        return panel;
    }

    private void cariRiwayat() {
        try {
            LocalDate dari = tanggal(riwayatDari), sampai = tanggal(riwayatSampai);
            StatusPesanan statusDipilih = status.getSelectedItem() instanceof StatusPesanan
                    ? (StatusPesanan) status.getSelectedItem() : null;
            Integer kategoriId = kategori.getSelectedItem() instanceof KategoriLayanan
                    ? ((KategoriLayanan) kategori.getSelectedItem()).getId() : null;
            riwayat.clear(); riwayat.addAll(laporanService.cariRiwayat(dari, sampai, statusDipilih, kategoriId));
            modelRiwayat.setRowCount(0);
            BigDecimal total = BigDecimal.ZERO;
            for (Map<String, Object> row : riwayat) {
                BigDecimal nilaiTotal = nilaiUang(row.get("total")); total = total.add(nilaiTotal);
                modelRiwayat.addRow(new Object[]{row.get("kode_nota"), tampilkanTanggal(row.get("tgl_masuk")),
                        tampilkanTanggal(row.get("tgl_estimasi")), row.get("nama_pelanggan"), row.get("nama_petugas"),
                        row.get("daftar_layanan"), row.get("status"), row.get("status_bayar"),
                        FormatUtil.formatRupiah(nilaiUang(row.get("subtotal"))),
                        FormatUtil.formatRupiah(nilaiUang(row.get("diskon"))), FormatUtil.formatRupiah(nilaiTotal)});
            }
            ringkasanRiwayat.setText(riwayat.size() + " pesanan | Total " + FormatUtil.formatRupiah(total));
        } catch (Exception exception) { tampilkanError(exception); }
    }

    private void muatBelumDiambil() {
        try {
            belumDiambil.clear(); belumDiambil.addAll(laporanService.ambilBelumDiambil());
            modelBelumDiambil.setRowCount(0);
            for (Map<String, Object> row : belumDiambil) modelBelumDiambil.addRow(new Object[]{row.get("kode_nota"),
                    tampilkanTanggal(row.get("tgl_masuk")), tampilkanTanggal(row.get("tgl_estimasi")),
                    row.get("nama_pelanggan"), row.get("no_hp"), FormatUtil.formatRupiah(nilaiUang(row.get("total")))});
        } catch (Exception exception) { tampilkanError(exception); }
    }

    private void cariOmzet() {
        try {
            omzet.clear(); omzet.addAll(laporanService.ambilOmzet(tanggal(omzetDari), tanggal(omzetSampai)));
            modelOmzet.setRowCount(0);
            BigDecimal akumulasi = BigDecimal.ZERO;
            for (Map<String, Object> row : omzet) {
                BigDecimal pendapatan = nilaiUang(row.get("total_pendapatan")); akumulasi = akumulasi.add(pendapatan);
                modelOmzet.addRow(new Object[]{tampilkanTanggal(row.get("tgl_bayar")), row.get("jumlah_transaksi"), FormatUtil.formatRupiah(pendapatan)});
            }
            ringkasanOmzet.setText("Total omzet: " + FormatUtil.formatRupiah(akumulasi));
        } catch (Exception exception) { tampilkanError(exception); }
    }

    private void resetRiwayat() {
        aturTanggal(riwayatDari, LocalDate.now().withDayOfMonth(1));
        aturTanggal(riwayatSampai, LocalDate.now()); status.setSelectedItem(SEMUA); kategori.setSelectedIndex(0); cariRiwayat();
    }

    private void muatKategori() {
        Object sebelumnya = kategori.getSelectedItem();
        Integer idSebelumnya = sebelumnya instanceof KategoriLayanan
                ? ((KategoriLayanan) sebelumnya).getId() : null;
        kategori.removeAllItems();
        kategori.addItem(SEMUA);
        try {
            for (KategoriLayanan item : kategoriService.ambilSemua()) {
                kategori.addItem(item);
                if (idSebelumnya != null && item.getId() == idSebelumnya) {
                    kategori.setSelectedItem(item);
                }
            }
        } catch (Exception exception) {
            tampilkanError(exception);
        }
    }

    private void eksporPdf(String namaLaporan, JTable tabel, String ringkasan) {
        if (tabel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk diekspor.", namaLaporan, JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser pemilih = new JFileChooser();
        pemilih.setDialogTitle("Ekspor " + namaLaporan + " ke PDF");
        pemilih.setFileFilter(new FileNameExtensionFilter("PDF (*.pdf)", "pdf"));
        pemilih.setSelectedFile(new File(namaLaporan.toLowerCase(java.util.Locale.ROOT).replace(' ', '_') + ".pdf"));
        if (pemilih.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File tujuan = pemilih.getSelectedFile();
        if (!tujuan.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".pdf")) {
            tujuan = new File(tujuan.getParentFile(), tujuan.getName() + ".pdf");
        }
        if (tujuan.exists() && JOptionPane.showConfirmDialog(this,
                "File sudah ada. Timpa file tersebut?", "Konfirmasi", JOptionPane.YES_NO_OPTION)
                != JOptionPane.YES_OPTION) return;
        String[] kolom = new String[tabel.getColumnCount()];
        for (int indeks = 0; indeks < kolom.length; indeks++) kolom[indeks] = tabel.getColumnName(indeks);
        Object[][] data = new Object[tabel.getRowCount()][tabel.getColumnCount()];
        for (int baris = 0; baris < tabel.getRowCount(); baris++)
            for (int kolomIndeks = 0; kolomIndeks < tabel.getColumnCount(); kolomIndeks++)
                data[baris][kolomIndeks] = tabel.getValueAt(baris, kolomIndeks);
        try {
            PdfExporter.ekspor("Laporan " + namaLaporan, ringkasan, kolom, data, tujuan);
            JOptionPane.showMessageDialog(this, "Laporan berhasil diekspor ke:\n" + tujuan.getAbsolutePath(), namaLaporan, JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException exception) {
            JOptionPane.showMessageDialog(this, "Ekspor PDF gagal: " + exception.getMessage(), namaLaporan, JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pasangMenuTabel(JTable tabel, String namaLaporan) {
        tabel.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent event) { tampilkanMenu(event); }
            @Override public void mouseReleased(MouseEvent event) { tampilkanMenu(event); }

            private void tampilkanMenu(MouseEvent event) {
                if (!event.isPopupTrigger()) return;
                int baris = tabel.rowAtPoint(event.getPoint());
                if (baris < 0) return;
                tabel.setRowSelectionInterval(baris, baris);
                JPopupMenu menu = new JPopupMenu();
                JMenuItem salin = new JMenuItem("Salin Info Baris");
                salin.addActionListener(aksi -> salinBaris(tabel));
                JMenuItem ekspor = new JMenuItem("Ekspor PDF");
                ekspor.addActionListener(aksi -> eksporPdf(namaLaporan, tabel, ringkasanUntuk(tabel)));
                menu.add(salin);
                menu.add(ekspor);
                menu.show(tabel, event.getX(), event.getY());
            }
        });
    }

    private void salinBaris(JTable tabel) {
        int baris = tabel.getSelectedRow();
        if (baris < 0) return;
        StringBuilder teks = new StringBuilder();
        for (int kolom = 0; kolom < tabel.getColumnCount(); kolom++) {
            if (kolom > 0) teks.append(" | ");
            teks.append(tabel.getColumnName(kolom)).append(": ")
                    .append(tabel.getValueAt(baris, kolom));
        }
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(teks.toString()), null);
            JOptionPane.showMessageDialog(this, "Informasi baris berhasil disalin.", "Laporan", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception exception) {
            JOptionPane.showMessageDialog(this, "Tidak dapat menyalin baris: " + exception.getMessage(), "Laporan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String ringkasanUntuk(JTable tabel) {
        if (tabel == tabelRiwayat) {
            return "Periode: " + FormatUtil.formatTanggal(tanggal(riwayatDari)) + " sampai "
                    + FormatUtil.formatTanggal(tanggal(riwayatSampai)) + " | " + ringkasanRiwayat.getText();
        }
        if (tabel == tabelBelumDiambil) {
            return "Jumlah pesanan belum diambil: " + tabelBelumDiambil.getRowCount();
        }
        return "Periode: " + FormatUtil.formatTanggal(tanggal(omzetDari)) + " sampai "
                + FormatUtil.formatTanggal(tanggal(omzetSampai)) + " | " + ringkasanOmzet.getText();
    }

    private static javax.swing.JButton tombol(String teks, Runnable aksi) {
        javax.swing.JButton button = UIStyle.buatTombolSekunder(teks); button.addActionListener(event -> aksi.run()); return button;
    }
    private static DefaultTableModel modelTabel(String[] kolom) {
        return new DefaultTableModel(kolom, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int baris, int kolom) { return false; }
        };
    }
    private static JSpinner buatPemilihTanggal(LocalDate tanggal) {
        java.util.Date nilai = java.util.Date.from(tanggal.atStartOfDay(ZoneId.systemDefault()).toInstant());
        JSpinner spinner = new JSpinner(new SpinnerDateModel(nilai, null, null, java.util.Calendar.DAY_OF_MONTH));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd MMM yyyy")); return spinner;
    }
    private static JComboBox<Object> buatPilihanStatus() {
        JComboBox<Object> combo = new JComboBox<>(); combo.addItem(SEMUA);
        for (StatusPesanan item : StatusPesanan.values()) combo.addItem(item); return combo;
    }
    private static LocalDate tanggal(JSpinner spinner) {
        return ((java.util.Date) spinner.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
    private static void aturTanggal(JSpinner spinner, LocalDate tanggal) {
        spinner.setValue(java.util.Date.from(tanggal.atStartOfDay(ZoneId.systemDefault()).toInstant()));
    }
    private static String tampilkanTanggal(Object nilai) {
        if (nilai instanceof Date) return FormatUtil.formatTanggal(((Date) nilai).toLocalDate());
        if (nilai instanceof LocalDate) return FormatUtil.formatTanggal((LocalDate) nilai);
        return FormatUtil.formatTanggal(null);
    }
    private static BigDecimal nilaiUang(Object nilai) { return nilai instanceof BigDecimal ? (BigDecimal) nilai : BigDecimal.ZERO; }
    private void tampilkanError(Exception exception) {
        String judul = exception instanceof ValidasiException ? "Validasi laporan" : "Laporan gagal";
        JOptionPane.showMessageDialog(this, judul + ": " + exception.getMessage(), "Laporan", JOptionPane.ERROR_MESSAGE);
    }
}

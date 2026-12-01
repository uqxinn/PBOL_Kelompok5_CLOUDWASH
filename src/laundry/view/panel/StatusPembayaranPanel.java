package laundry.view.panel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import laundry.exception.StatusTidakValidException;
import laundry.exception.ValidasiException;
import laundry.model.MetodeBayar;
import laundry.model.StatusPesanan;
import laundry.service.LaporanService;
import laundry.service.StatusService;
import laundry.util.FormatUtil;
import laundry.view.UIStyle;

public class StatusPembayaranPanel extends JPanel implements PanelMuatUlang {
    private static final long serialVersionUID = 1L;
    private static final int KOLOM_ID = 0;
    private static final int KOLOM_STATUS = 6;
    private static final int KOLOM_STATUS_BAYAR = 7;
    private static final String SEMUA = "Semua";
    private static final String[] KOLOM = {"ID", "Kode Nota", "Pelanggan", "Tanggal Masuk", "Estimasi", "Total", "Status", "Pembayaran"};

    private final StatusService statusService;
    private final LaporanService laporanService;
    private final javax.swing.JTextField pencarian = UIStyle.buatTextField(20);
    private final JComboBox<Object> filterStatus = buatFilterStatus();
    private final JComboBox<String> filterPembayaran = new JComboBox<>(new String[]{SEMUA, "BELUM_LUNAS", "LUNAS"});
    private final JComboBox<MetodeBayar> metodeBayar = new JComboBox<>(MetodeBayar.values());
    private final DefaultTableModel model = new DefaultTableModel(KOLOM, 0) {
        private static final long serialVersionUID = 1L;
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabel = new JTable(model);
    private final List<Map<String, Object>> pesanan = new ArrayList<>();
    private final JLabel info = UIStyle.buatLabelRedup("Pilih pesanan untuk melihat aksi yang tersedia.");
    private final javax.swing.JButton ubahStatus = UIStyle.buatTombolUtama("Proses ke status berikutnya");
    private final javax.swing.JButton bayar = UIStyle.buatTombolUtama("Bayar Lunas");
    private final javax.swing.JButton ambil = UIStyle.buatTombolSekunder("Ambil Pesanan");
    private final javax.swing.JButton batalkan = UIStyle.buatTombolBahaya("Batalkan Pesanan");

    public StatusPembayaranPanel(StatusService statusService, LaporanService laporanService) {
        super(new BorderLayout(UIStyle.JARAK, UIStyle.JARAK));
        this.statusService = statusService;
        this.laporanService = laporanService;
        setBackground(UIStyle.BACKGROUND);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(UIStyle.JARAK, UIStyle.JARAK, UIStyle.JARAK, UIStyle.JARAK));
        add(UIStyle.buatJudul("Status & Pembayaran"), BorderLayout.NORTH);
        add(buatKonten(), BorderLayout.CENTER);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) perbaruiAksi();
        });
        pasangPopupStatus();
        pencarian.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { terapkanFilter(); }
            @Override public void removeUpdate(DocumentEvent event) { terapkanFilter(); }
            @Override public void changedUpdate(DocumentEvent event) { terapkanFilter(); }
        });
        filterStatus.addActionListener(event -> terapkanFilter());
        filterPembayaran.addActionListener(event -> terapkanFilter());
        ubahStatus.addActionListener(event -> jalankan("Status pesanan berhasil diperbarui.", () -> {
            Map<String, Object> item = pilihan();
            statusService.ubahStatus(idPilihan(), StatusPesanan.valueOf((String) item.get("status")).berikutnya());
        }));
        bayar.addActionListener(event -> jalankan("Pembayaran berhasil dicatat.",
                () -> statusService.bayar(idPilihan(), (MetodeBayar) metodeBayar.getSelectedItem())));
        ambil.addActionListener(event -> jalankan("Pesanan berhasil ditandai sudah diambil.",
                () -> statusService.ambil(idPilihan())));
        batalkan.addActionListener(event -> konfirmasiBatalkan());
        muatUlang();
    }

    private JPanel buatKonten() {
        JPanel konten = new JPanel(new BorderLayout(0, UIStyle.JARAK)); konten.setOpaque(false);
        JPanel filter = UIStyle.buatKartu(new BorderLayout(UIStyle.JARAK, 0));
        JPanel filterInput = new JPanel(new GridLayout(0, 2, UIStyle.JARAK, UIStyle.JARAK)); filterInput.setOpaque(false);
        filterInput.add(UIStyle.buatLabel("Cari nota / pelanggan")); filterInput.add(pencarian);
        filterInput.add(UIStyle.buatLabel("Status pesanan")); filterInput.add(filterStatus);
        filterInput.add(UIStyle.buatLabel("Status pembayaran")); filterInput.add(filterPembayaran);
        javax.swing.JButton refresh = UIStyle.buatTombolSekunder("Muat Ulang");
        refresh.addActionListener(event -> muatUlang());
        filter.add(filterInput, BorderLayout.CENTER); filter.add(refresh, BorderLayout.EAST);
        JPanel areaTabel = UIStyle.buatKartu(new BorderLayout(0, UIStyle.JARAK));
        areaTabel.add(UIStyle.buatSubjudul("Daftar Pesanan"), BorderLayout.NORTH);
        JScrollPane scroll = UIStyle.buatScrollTabel(tabel); areaTabel.add(scroll, BorderLayout.CENTER);
        JPanel aksi = UIStyle.buatKartu(new BorderLayout(0, UIStyle.JARAK));
        aksi.add(info, BorderLayout.NORTH);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, UIStyle.JARAK, 0)); tombol.setOpaque(false);
        tombol.add(ubahStatus); tombol.add(metodeBayar); tombol.add(bayar); tombol.add(ambil); tombol.add(batalkan);
        aksi.add(tombol, BorderLayout.CENTER);
        konten.add(filter, BorderLayout.NORTH); konten.add(areaTabel, BorderLayout.CENTER); konten.add(aksi, BorderLayout.SOUTH);
        return konten;
    }

    @Override
    public void muatUlang() {
        try {
            pesanan.clear();
            pesanan.addAll(laporanService.cariRiwayat(null, null, null, null));
            terapkanFilter();
        } catch (Exception exception) {
            tampilkanError(exception);
            pesanan.clear(); model.setRowCount(0); perbaruiAksi();
        }
    }

    private void terapkanFilter() {
        model.setRowCount(0);
        String kata = pencarian.getText().trim().toLowerCase(java.util.Locale.ROOT);
        Object statusDipilih = filterStatus.getSelectedItem();
        String pembayaranDipilih = (String) filterPembayaran.getSelectedItem();
        for (Map<String, Object> item : pesanan) {
            String status = String.valueOf(item.get("status"));
            String pembayaran = String.valueOf(item.get("status_bayar"));
            String teksCari = (item.get("kode_nota") + " " + item.get("nama_pelanggan")).toLowerCase(java.util.Locale.ROOT);
            if ((!kata.isEmpty() && !teksCari.contains(kata))
                    || (statusDipilih instanceof StatusPesanan && !status.equals(statusDipilih.toString()))
                    || (!SEMUA.equals(pembayaranDipilih) && !pembayaran.equals(pembayaranDipilih))) continue;
            model.addRow(new Object[]{item.get("id"), item.get("kode_nota"), item.get("nama_pelanggan"),
                    formatTanggal(item.get("tgl_masuk")), formatTanggal(item.get("tgl_estimasi")),
                    FormatUtil.formatRupiah((BigDecimal) item.get("total")), status, pembayaran});
        }
        perbaruiAksi();
    }

    private void perbaruiAksi() {
        int baris = tabel.getSelectedRow();
        boolean adaPilihan = baris >= 0;
        if (!adaPilihan) {
            info.setText("Pilih pesanan untuk melihat aksi yang tersedia.");
            ubahStatus.setText("Proses ke status berikutnya");
            ubahStatus.setEnabled(false); bayar.setEnabled(false); ambil.setEnabled(false); batalkan.setEnabled(false);
            return;
        }
        String status = String.valueOf(model.getValueAt(baris, KOLOM_STATUS));
        String statusBayar = String.valueOf(model.getValueAt(baris, KOLOM_STATUS_BAYAR));
        boolean lunas = "LUNAS".equals(statusBayar);
        info.setText("Status: " + status + " | Pembayaran: " + statusBayar);
        ubahStatus.setText(StatusPesanan.DIPROSES.name().equals(status)
                ? "Tandai Selesai" : "Proses Pesanan");
        ubahStatus.setEnabled(StatusPesanan.DITERIMA.name().equals(status) || StatusPesanan.DIPROSES.name().equals(status));
        bayar.setEnabled(!lunas && !StatusPesanan.BATAL.name().equals(status));
        ambil.setEnabled(StatusPesanan.SELESAI.name().equals(status) && lunas);
        batalkan.setEnabled(StatusPesanan.DITERIMA.name().equals(status) && !lunas);
    }

    private void pasangPopupStatus() {
        tabel.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent event) { tampilkanPopup(event); }
            @Override public void mouseReleased(MouseEvent event) { tampilkanPopup(event); }

            private void tampilkanPopup(MouseEvent event) {
                if (!event.isPopupTrigger()) return;
                int barisView = tabel.rowAtPoint(event.getPoint());
                if (barisView < 0) return;
                tabel.setRowSelectionInterval(barisView, barisView);
                perbaruiAksi();
                String statusTerpilih = String.valueOf(model.getValueAt(barisView, KOLOM_STATUS));
                JPopupMenu menu = new JPopupMenu();
                JMenuItem proses = itemMenu("Proses Pesanan", () -> ubahStatus.doClick());
                proses.setEnabled(StatusPesanan.DITERIMA.name().equals(statusTerpilih));
                JMenuItem selesai = itemMenu("Tandai Selesai", () -> ubahStatus.doClick());
                selesai.setEnabled(StatusPesanan.DIPROSES.name().equals(statusTerpilih));
                menu.add(proses);
                menu.add(selesai);
                menu.addSeparator();
                tambahAksi(menu, "Bayar Lunas", bayar);
                tambahAksi(menu, "Ambil Pesanan", ambil);
                tambahAksi(menu, "Batalkan Pesanan", batalkan);
                menu.show(tabel, event.getX(), event.getY());
            }
        });
    }

    private static JMenuItem itemMenu(String teks, Runnable aksi) {
        JMenuItem item = new JMenuItem(teks);
        item.addActionListener(event -> aksi.run());
        return item;
    }

    private static void tambahAksi(JPopupMenu menu, String teks, javax.swing.JButton tombol) {
        JMenuItem item = itemMenu(teks, tombol::doClick);
        item.setEnabled(tombol.isEnabled());
        menu.add(item);
    }

    private void jalankan(String pesanSukses, AksiStatus aksi) {
        try {
            aksi.jalankan();
            JOptionPane.showMessageDialog(this, pesanSukses, "Status Pesanan", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception exception) {
            tampilkanError(exception);
        } finally {
            muatUlang();
        }
    }

    private void konfirmasiBatalkan() {
        Map<String, Object> item = pilihan();
        if (item == null) return;
        int jawab = JOptionPane.showConfirmDialog(this,
                "Batalkan pesanan " + item.get("kode_nota") + "?", "Konfirmasi Pembatalan",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (jawab == JOptionPane.YES_OPTION) {
            jalankan("Pesanan berhasil dibatalkan.", () -> statusService.batalkan(idPilihan()));
        }
    }

    private Map<String, Object> pilihan() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) return null;
        Object id = model.getValueAt(baris, KOLOM_ID);
        for (Map<String, Object> item : pesanan) if (item.get("id").equals(id)) return item;
        return null;
    }
    private int idPilihan() { Map<String, Object> item = pilihan(); return item == null ? -1 : (Integer) item.get("id"); }
    private static String formatTanggal(Object tanggal) {
        if (tanggal instanceof Date) return FormatUtil.formatTanggal(((Date) tanggal).toLocalDate());
        if (tanggal instanceof java.time.LocalDate) return FormatUtil.formatTanggal((java.time.LocalDate) tanggal);
        return FormatUtil.formatTanggal(null);
    }
    private void tampilkanError(Exception exception) {
        String jenis = exception instanceof StatusTidakValidException ? "Aksi tidak valid"
                : exception instanceof ValidasiException ? "Validasi gagal" : "Operasi gagal";
        JOptionPane.showMessageDialog(this, jenis + ": " + exception.getMessage(), "Status Pesanan", JOptionPane.ERROR_MESSAGE);
    }
    private static JComboBox<Object> buatFilterStatus() {
        JComboBox<Object> combo = new JComboBox<>(); combo.addItem(SEMUA);
        for (StatusPesanan status : StatusPesanan.values()) combo.addItem(status);
        return combo;
    }
    @FunctionalInterface private interface AksiStatus { void jalankan() throws Exception; }
}

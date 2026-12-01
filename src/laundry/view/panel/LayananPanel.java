package laundry.view.panel;

import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import laundry.exception.ValidasiException;
import laundry.model.KategoriLayanan;
import laundry.model.Layanan;
import laundry.service.KategoriLayananService;
import laundry.service.LayananService;
import laundry.util.FormatUtil;
import laundry.view.UIStyle;

public class LayananPanel extends BaseMasterPanel implements PanelMuatUlang {
    private static final long serialVersionUID = 1L;
    private static final String[] KOLOM = {"ID", "Nama", "Kategori", "Satuan", "Harga", "Durasi (hari)"};
    private final LayananService service;
    private final KategoriLayananService kategoriService;
    private final List<Layanan> baris = new ArrayList<>();
    private List<KategoriLayanan> kategori = new ArrayList<>();
    private boolean memuat;

    public LayananPanel(LayananService service, KategoriLayananService kategoriService) {
        super("Layanan", "Kelola layanan, harga, satuan, dan durasi.", KOLOM);
        this.service = service; this.kategoriService = kategoriService;
        pasangPopupLayanan();
        getFieldPencarian().getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { cari(); }
            public void removeUpdate(DocumentEvent e) { cari(); }
            public void changedUpdate(DocumentEvent e) { cari(); }
        });
        muatUlang();
    }

    private void pasangPopupLayanan() {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem ubah = new JMenuItem("Ubah Data");
        JMenuItem hapus = new JMenuItem("Hapus Data");
        ubah.addActionListener(event -> {
            int indeks = barisTerpilih();
            if (indeks >= 0) saatUbah(indeks);
        });
        hapus.addActionListener(event -> {
            int indeks = barisTerpilih();
            if (indeks >= 0) saatHapus(indeks);
        });
        menu.add(ubah);
        menu.add(hapus);
        pasangMenuKonteks(menu);
    }

    @Override protected void saatTambah() { simpan(null); }
    @Override protected void saatUbah(int indeksBaris) { if (indeksBaris >= 0 && indeksBaris < baris.size()) simpan(baris.get(indeksBaris)); }
    @Override protected void saatHapus(int indeksBaris) {
        if (indeksBaris < 0 || indeksBaris >= baris.size()) return;
        Layanan item = baris.get(indeksBaris);
        if (JOptionPane.showConfirmDialog(this, "Hapus layanan \"" + item.getNama() + "\"?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { service.hapus(item.getId()); JOptionPane.showMessageDialog(this, "Layanan berhasil dihapus."); }
        catch (Exception e) { gagal(e); }
        muatUlang();
    }

    private void simpan(Layanan lama) {
        JTextField nama = UIStyle.buatTextField(24), harga = UIStyle.buatTextField(12);
        JComboBox<KategoriLayanan> pilihKategori = new JComboBox<>(kategori.toArray(new KategoriLayanan[0]));
        JComboBox<String> satuan = new JComboBox<>(new String[]{"KG", "PCS"});
        JSpinner durasi = new JSpinner(new SpinnerNumberModel(1, 1, 365, 1));
        if (lama != null) {
            nama.setText(lama.getNama()); harga.setText(lama.getHarga().toPlainString());
            satuan.setSelectedItem(lama.getSatuan()); durasi.setValue(lama.getDurasiHari());
            kategori.stream().filter(k -> k.getId() == lama.getKategoriId()).findFirst().ifPresent(pilihKategori::setSelectedItem);
        }
        JPanel form = new JPanel(new GridLayout(0, 1, 0, UIStyle.JARAK / 2)); form.setOpaque(false);
        form.add(UIStyle.buatLabel("Nama layanan")); form.add(nama);
        form.add(UIStyle.buatLabel("Kategori")); form.add(pilihKategori);
        form.add(UIStyle.buatLabel("Satuan")); form.add(satuan);
        form.add(UIStyle.buatLabel("Harga (" + FormatUtil.formatRupiah(BigDecimal.ZERO) + ")")); form.add(harga);
        form.add(UIStyle.buatLabel("Durasi hari")); form.add(durasi);
        if (JOptionPane.showConfirmDialog(this, form, lama == null ? "Tambah Layanan" : "Ubah Layanan", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        boolean berhasil = false;
        try {
            KategoriLayanan kat = (KategoriLayanan) pilihKategori.getSelectedItem();
            if (kat == null) throw new ValidasiException("Kategori layanan wajib dipilih.");
            Layanan data = new Layanan(lama == null ? 0 : lama.getId(), kat.getId(), nama.getText().trim(),
                    (String) satuan.getSelectedItem(), new BigDecimal(harga.getText().trim()), (Integer) durasi.getValue());
            if (lama == null) service.tambah(data); else service.ubah(data);
            JOptionPane.showMessageDialog(this, lama == null ? "Layanan berhasil ditambahkan." : "Layanan berhasil diubah.");
            berhasil = true;
        } catch (Exception e) { gagal(e); }
        if (berhasil && lama == null) getFieldPencarian().setText("");
        muatUlang();
    }

    private void cari() {
        if (memuat) return;
        try { isi(service.cari(getFieldPencarian().getText())); } catch (Exception e) { gagal(e); }
    }
    @Override
    public void muatUlang() {
        try { kategori = kategoriService.ambilSemua(); isi(service.cari(getFieldPencarian().getText())); }
        catch (Exception e) { gagal(e); }
    }
    private void isi(List<Layanan> data) {
        memuat = true; baris.clear(); baris.addAll(data); getModelTabel().setRowCount(0);
        for (Layanan l : baris) {
            String namaKategori = kategori.stream().filter(k -> k.getId() == l.getKategoriId()).map(KategoriLayanan::getNama).findFirst().orElse("(tidak diketahui)");
            getModelTabel().addRow(new Object[]{l.getId(), l.getNama(), namaKategori, l.getSatuan(), FormatUtil.formatRupiah(l.getHarga()), l.getDurasiHari()});
        }
        memuat = false;
    }
    private void gagal(Exception e) {
        String jenis = e instanceof ValidasiException ? "Validasi gagal" : "Operasi gagal";
        JOptionPane.showMessageDialog(this, jenis + ": " + e.getMessage(), "Layanan", JOptionPane.ERROR_MESSAGE);
    }
}

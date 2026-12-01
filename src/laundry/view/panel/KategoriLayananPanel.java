package laundry.view.panel;

import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import laundry.exception.ValidasiException;
import laundry.model.KategoriLayanan;
import laundry.service.KategoriLayananService;
import laundry.view.UIStyle;

public class KategoriLayananPanel extends BaseMasterPanel implements PanelMuatUlang {

    private static final long serialVersionUID = 1L;
    private final KategoriLayananService service;
    private final List<KategoriLayanan> baris = new ArrayList<>();
    private boolean memuat;

    public KategoriLayananPanel(KategoriLayananService service) {
        super("Kategori Layanan", "Kelola kelompok layanan yang tersedia di CloudWash.",
                "ID", "Nama Kategori", "Keterangan");
        this.service = service;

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
        getFieldPencarian().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { cari(); }
            @Override public void removeUpdate(DocumentEvent event) { cari(); }
            @Override public void changedUpdate(DocumentEvent event) { cari(); }
        });
        muatUlang();
    }

    @Override
    protected void saatTambah() {
        KategoriLayanan data = tampilkanForm(null);
        if (data == null) return;
        try {
            service.tambah(data);
            getFieldPencarian().setText("");
            muatUlang();
            JOptionPane.showMessageDialog(this, "Kategori layanan berhasil ditambahkan.");
        } catch (Exception exception) {
            tampilkanGagal(exception);
        }
    }

    @Override
    protected void saatUbah(int indeksBaris) {
        if (!indeksValid(indeksBaris)) return;
        KategoriLayanan lama = baris.get(indeksBaris);
        KategoriLayanan perubahan = tampilkanForm(lama);
        if (perubahan == null) return;
        try {
            service.ubah(perubahan);
            muatUlang();
            JOptionPane.showMessageDialog(this, "Kategori layanan berhasil diubah.");
        } catch (Exception exception) {
            tampilkanGagal(exception);
        }
    }

    @Override
    protected void saatHapus(int indeksBaris) {
        if (!indeksValid(indeksBaris)) return;
        KategoriLayanan item = baris.get(indeksBaris);
        if (JOptionPane.showConfirmDialog(this,
                "Hapus kategori layanan ‘" + item.getNama() + "’?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION)
                != JOptionPane.YES_OPTION) return;
        try {
            service.hapus(item.getId());
            muatUlang();
            JOptionPane.showMessageDialog(this, "Kategori layanan berhasil dihapus.");
        } catch (Exception exception) {
            tampilkanGagal(exception);
        }
    }

    @Override
    public void muatUlang() {
        cari();
    }

    private void cari() {
        if (memuat) return;
        try {
            isi(service.cari(getFieldPencarian().getText()));
        } catch (Exception exception) {
            tampilkanGagal(exception);
        }
    }

    private void isi(List<KategoriLayanan> data) {
        memuat = true;
        try {
            baris.clear();
            baris.addAll(data);
            getModelTabel().setRowCount(0);
            for (KategoriLayanan item : baris) {
                getModelTabel().addRow(new Object[] {
                    item.getId(), item.getNama(), item.getKeterangan()
                });
            }
        } finally {
            memuat = false;
        }
    }

    private KategoriLayanan tampilkanForm(KategoriLayanan awal) {
        JTextField nama = UIStyle.buatTextField(24);
        JTextField keterangan = UIStyle.buatTextField(24);
        if (awal != null) {
            nama.setText(awal.getNama());
            keterangan.setText(awal.getKeterangan());
        }
        JPanel form = new JPanel(new GridLayout(0, 1, 0, UIStyle.JARAK / 2));
        form.setOpaque(false);
        form.add(UIStyle.buatLabel("Nama kategori"));
        form.add(nama);
        form.add(UIStyle.buatLabel("Keterangan"));
        form.add(keterangan);
        String judul = awal == null ? "Tambah Kategori" : "Ubah Kategori";
        if (JOptionPane.showConfirmDialog(this, form, judul, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return null;
        if (nama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama kategori wajib diisi.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return new KategoriLayanan(awal == null ? 0 : awal.getId(),
                nama.getText().trim(), keterangan.getText().trim());
    }

    private boolean indeksValid(int indeks) {
        return indeks >= 0 && indeks < baris.size();
    }

    private void tampilkanGagal(Exception exception) {
        String judul = exception instanceof ValidasiException
                ? "Validasi kategori gagal" : "Kategori layanan gagal";
        JOptionPane.showMessageDialog(this, judul + ": " + exception.getMessage(),
                "Kategori Layanan", JOptionPane.ERROR_MESSAGE);
    }
}

package laundry.view.panel;

import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import laundry.exception.ValidasiException;
import laundry.model.Parfum;
import laundry.service.ParfumService;
import laundry.view.UIStyle;

public class ParfumPanel extends BaseMasterPanel implements PanelMuatUlang {

    private static final long serialVersionUID = 1L;
    private final ParfumService service;
    private final List<Parfum> baris = new ArrayList<>();
    private boolean memuat;

    public ParfumPanel(ParfumService service) {
        super("Parfum", "Kelola pilihan aroma untuk pesanan laundry.",
                "ID", "Nama Parfum", "Keterangan");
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
        Parfum data = tampilkanForm(null);
        if (data == null) return;
        try {
            service.tambah(data);
            getFieldPencarian().setText("");
            muatUlang();
            JOptionPane.showMessageDialog(this, "Parfum berhasil ditambahkan.");
        } catch (Exception exception) {
            tampilkanGagal(exception);
        }
    }

    @Override
    protected void saatUbah(int indeksBaris) {
        if (!indeksValid(indeksBaris)) return;
        Parfum lama = baris.get(indeksBaris);
        Parfum perubahan = tampilkanForm(lama);
        if (perubahan == null) return;
        try {
            service.ubah(perubahan);
            muatUlang();
            JOptionPane.showMessageDialog(this, "Parfum berhasil diubah.");
        } catch (Exception exception) {
            tampilkanGagal(exception);
        }
    }

    @Override
    protected void saatHapus(int indeksBaris) {
        if (!indeksValid(indeksBaris)) return;
        Parfum item = baris.get(indeksBaris);
        if (JOptionPane.showConfirmDialog(this,
                "Hapus parfum ‘" + item.getNama() + "’?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION)
                != JOptionPane.YES_OPTION) return;
        try {
            service.hapus(item.getId());
            muatUlang();
            JOptionPane.showMessageDialog(this, "Parfum berhasil dihapus.");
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

    private void isi(List<Parfum> data) {
        memuat = true;
        try {
            baris.clear();
            baris.addAll(data);
            getModelTabel().setRowCount(0);
            for (Parfum item : baris) {
                getModelTabel().addRow(new Object[] {
                    item.getId(), item.getNama(), item.getKeterangan()
                });
            }
        } finally {
            memuat = false;
        }
    }

    private Parfum tampilkanForm(Parfum awal) {
        JTextField nama = UIStyle.buatTextField(24);
        JTextField keterangan = UIStyle.buatTextField(24);
        if (awal != null) {
            nama.setText(awal.getNama());
            keterangan.setText(awal.getKeterangan());
        }
        JPanel form = new JPanel(new GridLayout(0, 1, 0, UIStyle.JARAK / 2));
        form.setOpaque(false);
        form.add(UIStyle.buatLabel("Nama parfum"));
        form.add(nama);
        form.add(UIStyle.buatLabel("Keterangan"));
        form.add(keterangan);
        String judul = awal == null ? "Tambah Parfum" : "Ubah Parfum";
        if (JOptionPane.showConfirmDialog(this, form, judul, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return null;
        if (nama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama parfum wajib diisi.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return new Parfum(awal == null ? 0 : awal.getId(),
                nama.getText().trim(), keterangan.getText().trim());
    }

    private boolean indeksValid(int indeks) {
        return indeks >= 0 && indeks < baris.size();
    }

    private void tampilkanGagal(Exception exception) {
        String judul = exception instanceof ValidasiException
                ? "Validasi parfum gagal" : "Parfum gagal";
        JOptionPane.showMessageDialog(this, judul + ": " + exception.getMessage(),
                "Parfum", JOptionPane.ERROR_MESSAGE);
    }
}

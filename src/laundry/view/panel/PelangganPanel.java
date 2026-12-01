package laundry.view.panel;

import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JCheckBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JMenuItem;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import laundry.exception.ValidasiException;
import laundry.model.Pelanggan;
import laundry.service.PelangganService;
import laundry.view.MainFrame;
import laundry.view.UIStyle;

public class PelangganPanel extends BaseMasterPanel implements PanelMuatUlang {
    private static final long serialVersionUID = 1L;
    private static final String[] KOLOM = {"ID", "Nama", "No. HP", "Alamat", "Member"};
    private final PelangganService service;
    private final boolean admin;
    private final List<Pelanggan> baris = new ArrayList<>();
    private boolean memuat;

    public PelangganPanel(PelangganService service, String role) {
        super("Pelanggan", "Kelola data pelanggan.", KOLOM);
        this.service = service;
        this.admin = MainFrame.ROLE_ADMIN.equals(role);
        if (!admin) {
            aturAksiHapusDiaktifkan(false);
        }
        pasangPopupPelanggan();
        getFieldPencarian().getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { cari(); }
            public void removeUpdate(DocumentEvent e) { cari(); }
            public void changedUpdate(DocumentEvent e) { cari(); }
        });
        segarkan();
    }

    private void pasangPopupPelanggan() {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem ubah = new JMenuItem("Ubah Data");
        JMenuItem hapus = new JMenuItem("Hapus Data");
        hapus.setEnabled(admin);
        ubah.addActionListener(event -> {
            int indeks = barisTerpilih();
            if (indeks >= 0) saatUbah(indeks);
        });
        hapus.addActionListener(event -> {
            int indeks = barisTerpilih();
            if (admin && indeks >= 0) saatHapus(indeks);
        });
        menu.add(ubah);
        menu.add(hapus);
        pasangMenuKonteks(menu);
    }

    @Override protected void saatTambah() { simpan(null); }

    @Override protected void saatUbah(int indeksBaris) {
        if (indeksBaris >= 0 && indeksBaris < baris.size()) simpan(baris.get(indeksBaris));
    }

    @Override protected void saatHapus(int indeksBaris) {
        if (!admin || indeksBaris < 0 || indeksBaris >= baris.size()) return;
        Pelanggan item = baris.get(indeksBaris);
        if (JOptionPane.showConfirmDialog(this, "Hapus pelanggan \"" + item.getNama() + "\"?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            service.hapus(item.getId());
            JOptionPane.showMessageDialog(this, "Pelanggan berhasil dihapus.");
        } catch (Exception e) { gagal(e); }
        segarkan();
    }

    private void simpan(Pelanggan lama) {
        JTextField nama = UIStyle.buatTextField(24);
        JTextField hp = UIStyle.buatTextField(24);
        JTextField alamat = UIStyle.buatTextField(24);
        JCheckBox member = new JCheckBox("Pelanggan member");
        member.setOpaque(false);
        member.setEnabled(admin);
        if (lama != null) {
            nama.setText(lama.getNama()); hp.setText(lama.getNoHp()); alamat.setText(lama.getAlamat());
            member.setSelected(lama.isMember());
        }
        JPanel form = new JPanel(new GridLayout(0, 1, 0, UIStyle.JARAK / 2));
        form.setOpaque(false);
        form.add(UIStyle.buatLabel("Nama")); form.add(nama);
        form.add(UIStyle.buatLabel("No. HP")); form.add(hp);
        form.add(UIStyle.buatLabel("Alamat")); form.add(alamat); form.add(member);
        if (JOptionPane.showConfirmDialog(this, form, lama == null ? "Tambah Pelanggan" : "Ubah Pelanggan",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        Pelanggan data = new Pelanggan(lama == null ? 0 : lama.getId(), nama.getText().trim(),
                hp.getText().trim(), alamat.getText().trim(), admin ? member.isSelected() : lama != null && lama.isMember());
        boolean berhasil = false;
        try {
            if (lama == null) service.tambah(data); else service.ubah(data);
            JOptionPane.showMessageDialog(this, lama == null ? "Pelanggan berhasil ditambahkan." : "Pelanggan berhasil diubah.");
            berhasil = true;
        } catch (Exception e) { gagal(e); }
        if (berhasil && lama == null) getFieldPencarian().setText("");
        muatUlang();
    }

    private void cari() {
        if (memuat) return;
        try { isi(service.cari(getFieldPencarian().getText())); }
        catch (Exception e) { gagal(e); }
    }

    @Override
    public void muatUlang() {
        try { isi(service.cari(getFieldPencarian().getText())); }
        catch (Exception e) { gagal(e); }
    }

    private void segarkan() {
        muatUlang();
    }

    private void isi(List<Pelanggan> data) {
        memuat = true;
        baris.clear(); baris.addAll(data); getModelTabel().setRowCount(0);
        for (Pelanggan p : baris) getModelTabel().addRow(new Object[]{p.getId(), p.getNama(), p.getNoHp(), p.getAlamat(), p.isMember() ? "Ya" : "Tidak"});
        memuat = false;
    }

    private void gagal(Exception e) {
        String jenis = e instanceof ValidasiException ? "Validasi gagal" : "Operasi gagal";
        JOptionPane.showMessageDialog(this, jenis + ": " + e.getMessage(), "Pelanggan", JOptionPane.ERROR_MESSAGE);
    }
}

package laundry.view.panel;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import laundry.view.UIStyle;

public class KategoriLayananPanel extends BaseMasterPanel {

    private static final long serialVersionUID = 1L;

    private final List<KategoriContoh> kategori = new ArrayList<>();
    private int idBerikutnya = 1;

    public KategoriLayananPanel() {
        super("Kategori Layanan",
                "Kelola kelompok layanan yang tersedia di CloudWash.",
                "ID", "Nama Kategori", "Keterangan");

        isiDataContoh();
        JLabel catatan = UIStyle.buatLabelRedup(
                "Mode contoh: perubahan hanya disimpan selama panel terbuka; backend kategori belum tersedia.");
        catatan.setBorder(BorderFactory.createEmptyBorder(8, 2, 0, 2));
        add(catatan, BorderLayout.SOUTH);
    }

    @Override
    protected void saatTambah() {
        KategoriContoh baru = tampilkanForm(null);
        if (baru == null) {
            return;
        }
        if (namaSudahAda(baru.nama, -1)) {
            tampilkanPesan("Nama kategori sudah ada.", JOptionPane.WARNING_MESSAGE);
            return;
        }

        baru.id = idBerikutnya++;
        kategori.add(baru);
        tambahKeTabel(baru);
    }

    @Override
    protected void saatUbah(int indeksBaris) {
        if (!indeksValid(indeksBaris)) {
            return;
        }
        KategoriContoh lama = kategori.get(indeksBaris);
        KategoriContoh perubahan = tampilkanForm(lama);
        if (perubahan == null) {
            return;
        }
        if (namaSudahAda(perubahan.nama, indeksBaris)) {
            tampilkanPesan("Nama kategori sudah digunakan kategori lain.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        lama.nama = perubahan.nama;
        lama.keterangan = perubahan.keterangan;
        getModelTabel().setValueAt(lama.nama, indeksBaris, 1);
        getModelTabel().setValueAt(lama.keterangan, indeksBaris, 2);
    }

    @Override
    protected void saatHapus(int indeksBaris) {
        if (!indeksValid(indeksBaris)) {
            return;
        }
        KategoriContoh yangDipilih = kategori.get(indeksBaris);
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus kategori \"" + yangDipilih.nama + "\" dari data contoh?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (pilihan == JOptionPane.YES_OPTION) {
            kategori.remove(indeksBaris);
            getModelTabel().removeRow(indeksBaris);
        }
    }

    private void isiDataContoh() {
        tambahDataContoh("Cuci Kering", "Layanan pencucian dan pengeringan");
        tambahDataContoh("Cuci Setrika", "Pencucian dan penyetrikaan pakaian");
        tambahDataContoh("Setrika", "Layanan penyetrikaan pakaian");
        tambahDataContoh("Dry Cleaning", "Pembersihan tanpa proses cuci air biasa");
        tambahDataContoh("Cuci Express", "Layanan pencucian dengan waktu cepat");
        tambahDataContoh("Bed Cover", "Pencucian perlengkapan tempat tidur");
        tambahDataContoh("Laundry Sepatu", "Pembersihan sepatu");
        tambahDataContoh("Laundry Tas", "Pembersihan tas");
        tambahDataContoh("Laundry Boneka", "Pembersihan boneka");
        tambahDataContoh("Cuci Karpet", "Pencucian karpet");
    }

    private void tambahDataContoh(String nama, String keterangan) {
        KategoriContoh data = new KategoriContoh(idBerikutnya++, nama, keterangan);
        kategori.add(data);
        tambahKeTabel(data);
    }

    private void tambahKeTabel(KategoriContoh data) {
        getModelTabel().addRow(new Object[] {data.id, data.nama, data.keterangan});
    }

    private KategoriContoh tampilkanForm(KategoriContoh dataAwal) {
        JTextField txtNama = UIStyle.buatTextField(24);
        JTextField txtKeterangan = UIStyle.buatTextField(24);
        if (dataAwal != null) {
            txtNama.setText(dataAwal.nama);
            txtKeterangan.setText(dataAwal.keterangan);
        }

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 8));
        form.setOpaque(false);
        form.add(UIStyle.buatLabel("Nama kategori"));
        form.add(txtNama);
        form.add(UIStyle.buatLabel("Keterangan"));
        form.add(txtKeterangan);

        String judul = dataAwal == null ? "Tambah Kategori" : "Ubah Kategori";
        int pilihan = JOptionPane.showConfirmDialog(this, form, judul,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (pilihan != JOptionPane.OK_OPTION) {
            return null;
        }

        String nama = txtNama.getText().trim();
        if (nama.isEmpty()) {
            tampilkanPesan("Nama kategori wajib diisi.", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return new KategoriContoh(dataAwal == null ? 0 : dataAwal.id,
                nama, txtKeterangan.getText().trim());
    }

    private boolean namaSudahAda(String nama, int indeksDikecualikan) {
        for (int indeks = 0; indeks < kategori.size(); indeks++) {
            if (indeks != indeksDikecualikan
                    && kategori.get(indeks).nama.equalsIgnoreCase(nama)) {
                return true;
            }
        }
        return false;
    }

    private boolean indeksValid(int indeksBaris) {
        return indeksBaris >= 0 && indeksBaris < kategori.size();
    }

    private void tampilkanPesan(String pesan, int tipe) {
        JOptionPane.showMessageDialog(this, pesan, "Kategori Layanan", tipe);
    }

    private static final class KategoriContoh {
        private int id;
        private String nama;
        private String keterangan;

        private KategoriContoh(int id, String nama, String keterangan) {
            this.id = id;
            this.nama = nama;
            this.keterangan = keterangan;
        }
    }
}

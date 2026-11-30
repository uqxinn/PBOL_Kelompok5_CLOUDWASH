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

public class ParfumPanel extends BaseMasterPanel {

    private static final long serialVersionUID = 1L;

    private final List<ParfumContoh> parfum = new ArrayList<>();
    private int idBerikutnya = 1;

    public ParfumPanel() {
        super("Parfum", "Kelola pilihan aroma untuk pesanan laundry.",
                "ID", "Nama Parfum", "Keterangan");

        isiDataContoh();
        JLabel catatan = UIStyle.buatLabelRedup(
                "Mode contoh: perubahan hanya disimpan selama panel terbuka; backend parfum belum tersedia.");
        catatan.setBorder(BorderFactory.createEmptyBorder(8, 2, 0, 2));
        add(catatan, BorderLayout.SOUTH);
    }

    @Override
    protected void saatTambah() {
        ParfumContoh baru = tampilkanForm(null);
        if (baru == null) {
            return;
        }
        if (namaSudahAda(baru.nama, -1)) {
            tampilkanPesan("Nama parfum sudah ada.", JOptionPane.WARNING_MESSAGE);
            return;
        }

        baru.id = idBerikutnya++;
        parfum.add(baru);
        tambahKeTabel(baru);
    }

    @Override
    protected void saatUbah(int indeksBaris) {
        if (!indeksValid(indeksBaris)) {
            return;
        }
        ParfumContoh lama = parfum.get(indeksBaris);
        ParfumContoh perubahan = tampilkanForm(lama);
        if (perubahan == null) {
            return;
        }
        if (namaSudahAda(perubahan.nama, indeksBaris)) {
            tampilkanPesan("Nama parfum sudah digunakan parfum lain.",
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
        ParfumContoh yangDipilih = parfum.get(indeksBaris);
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus parfum \"" + yangDipilih.nama + "\" dari data contoh?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (pilihan == JOptionPane.YES_OPTION) {
            parfum.remove(indeksBaris);
            getModelTabel().removeRow(indeksBaris);
        }
    }

    private void isiDataContoh() {
        tambahDataContoh("Lavender", "Aroma lavender yang menenangkan");
        tambahDataContoh("Rose", "Aroma bunga mawar");
        tambahDataContoh("Ocean Fresh", "Aroma segar seperti lautan");
        tambahDataContoh("Vanilla", "Aroma manis vanilla");
        tambahDataContoh("Sakura", "Aroma bunga sakura");
        tambahDataContoh("Lemon", "Aroma citrus yang segar");
        tambahDataContoh("Green Tea", "Aroma teh hijau");
    }

    private void tambahDataContoh(String nama, String keterangan) {
        ParfumContoh data = new ParfumContoh(idBerikutnya++, nama, keterangan);
        parfum.add(data);
        tambahKeTabel(data);
    }

    private void tambahKeTabel(ParfumContoh data) {
        getModelTabel().addRow(new Object[] {data.id, data.nama, data.keterangan});
    }

    private ParfumContoh tampilkanForm(ParfumContoh dataAwal) {
        JTextField txtNama = UIStyle.buatTextField(24);
        JTextField txtKeterangan = UIStyle.buatTextField(24);
        if (dataAwal != null) {
            txtNama.setText(dataAwal.nama);
            txtKeterangan.setText(dataAwal.keterangan);
        }

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 8));
        form.setOpaque(false);
        form.add(UIStyle.buatLabel("Nama parfum"));
        form.add(txtNama);
        form.add(UIStyle.buatLabel("Keterangan"));
        form.add(txtKeterangan);

        String judul = dataAwal == null ? "Tambah Parfum" : "Ubah Parfum";
        int pilihan = JOptionPane.showConfirmDialog(this, form, judul,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (pilihan != JOptionPane.OK_OPTION) {
            return null;
        }

        String nama = txtNama.getText().trim();
        if (nama.isEmpty()) {
            tampilkanPesan("Nama parfum wajib diisi.", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return new ParfumContoh(dataAwal == null ? 0 : dataAwal.id,
                nama, txtKeterangan.getText().trim());
    }

    private boolean namaSudahAda(String nama, int indeksDikecualikan) {
        for (int indeks = 0; indeks < parfum.size(); indeks++) {
            if (indeks != indeksDikecualikan
                    && parfum.get(indeks).nama.equalsIgnoreCase(nama)) {
                return true;
            }
        }
        return false;
    }

    private boolean indeksValid(int indeksBaris) {
        return indeksBaris >= 0 && indeksBaris < parfum.size();
    }

    private void tampilkanPesan(String pesan, int tipe) {
        JOptionPane.showMessageDialog(this, pesan, "Parfum", tipe);
    }

    private static final class ParfumContoh {
        private int id;
        private String nama;
        private String keterangan;

        private ParfumContoh(int id, String nama, String keterangan) {
            this.id = id;
            this.nama = nama;
            this.keterangan = keterangan;
        }
    }
}

package laundry.view.panel;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import laundry.exception.ValidasiException;
import laundry.model.DetailPesanan;
import laundry.model.Layanan;
import laundry.model.Pelanggan;
import laundry.model.Parfum;
import laundry.model.Pesanan;
import laundry.service.LayananService;
import laundry.service.ParfumService;
import laundry.service.PelangganService;
import laundry.service.PesananService;
import laundry.util.FormatUtil;
import laundry.view.UIStyle;

public class PesananPanel extends JPanel implements PanelMuatUlang {
    private static final long serialVersionUID = 1L;
    private static final int TINGGI_TABEL_DETAIL = 220;
    private static final String[] KOLOM = {"Layanan", "Satuan", "Jumlah", "Harga Satuan", "Subtotal"};
    private final PesananService pesananService;
    private final PelangganService pelangganService;
    private final ParfumService parfumService;
    private final LayananService layananService;
    private final int userId;
    private final JComboBox<Pelanggan> pelanggan = new JComboBox<>();
    private final JComboBox<Parfum> parfum = new JComboBox<>();
    private final JComboBox<Layanan> layanan = new JComboBox<>();
    private final JLabel infoPelanggan = UIStyle.buatLabelRedup("Pilih pelanggan");
    private final JLabel infoLayanan = UIStyle.buatLabelRedup("Pilih layanan");
    private final JLabel infoTanggal = UIStyle.buatLabelRedup("");
    private final JSpinner jumlah = new JSpinner(new SpinnerNumberModel(1.0, 1.0, null, 0.1));
    private final DefaultTableModel model = new DefaultTableModel(KOLOM, 0) {
        private static final long serialVersionUID = 1L;
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabel = new JTable(model);
    private final List<DetailPesanan> detail = new ArrayList<>();
    private final JLabel nilaiSubtotal = UIStyle.buatLabel("Rp0");
    private final JLabel nilaiDiskon = UIStyle.buatLabel("Rp0");
    private final JLabel nilaiTotal = UIStyle.buatSubjudul("Rp0");
    private final JLabel nilaiEstimasi = UIStyle.buatLabel("-");
    private final javax.swing.JButton tombolHapusItem = UIStyle.buatTombolBahaya("Hapus Item Terpilih");
    private boolean memperbaruiPilihan;

    public PesananPanel(PesananService pesananService, PelangganService pelangganService,
            ParfumService parfumService, LayananService layananService,
            int userId, String namaPetugas) {
        super(new BorderLayout(UIStyle.JARAK, UIStyle.JARAK));
        this.pesananService = pesananService;
        this.pelangganService = pelangganService;
        this.parfumService = parfumService;
        this.layananService = layananService;
        this.userId = userId;
        setBackground(UIStyle.BACKGROUND);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(UIStyle.JARAK, UIStyle.JARAK, UIStyle.JARAK, UIStyle.JARAK));
        add(UIStyle.buatJudul("Pesanan Baru"), BorderLayout.NORTH);
        JPanel isi = new JPanel(new BorderLayout(UIStyle.JARAK, UIStyle.JARAK));
        isi.setOpaque(false);
        isi.add(buatPilihanUtama(), BorderLayout.NORTH);
        isi.add(buatAreaTransaksi(), BorderLayout.CENTER);
        JScrollPane gulirHalaman = new JScrollPane(isi);
        gulirHalaman.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        gulirHalaman.getViewport().setBackground(UIStyle.BACKGROUND);
        gulirHalaman.getVerticalScrollBar().setUnitIncrement(UIStyle.JARAK);
        add(gulirHalaman, BorderLayout.CENTER);
        infoTanggal.setText("Tanggal masuk: " + FormatUtil.formatTanggal(LocalDate.now()) + "  |  Petugas: " + namaPetugas);
        muatUlang();
        pelanggan.addActionListener(event -> {
            if (!memperbaruiPilihan) { perbaruiInfoPelanggan(); hitung(); }
        });
        layanan.addActionListener(event -> {
            if (!memperbaruiPilihan) { aturSatuan(); hitung(); }
        });
        parfum.addActionListener(event -> {
            if (!memperbaruiPilihan) hitung();
        });
    }

    private JPanel buatPilihanUtama() {
        JPanel kartu = UIStyle.buatKartu(new GridLayout(0, 2, UIStyle.JARAK, UIStyle.JARAK));
        kartu.add(UIStyle.buatLabel("Pelanggan")); kartu.add(pelanggan);
        kartu.add(infoPelanggan); kartu.add(infoTanggal);
        kartu.add(UIStyle.buatLabel("Parfum")); kartu.add(parfum);
        return kartu;
    }

    private JPanel buatAreaTransaksi() {
        JPanel wadah = new JPanel(new BorderLayout(0, UIStyle.JARAK)); wadah.setOpaque(false);
        JPanel atas = new JPanel(new BorderLayout(0, UIStyle.JARAK)); atas.setOpaque(false);
        JPanel kartuLayanan = UIStyle.buatKartu(new BorderLayout(UIStyle.JARAK, UIStyle.JARAK));
        JPanel form = new JPanel(new GridLayout(0, 2, UIStyle.JARAK, UIStyle.JARAK)); form.setOpaque(false);
        form.add(UIStyle.buatLabel("Layanan")); form.add(layanan);
        form.add(UIStyle.buatLabel("Jumlah")); form.add(jumlah);
        kartuLayanan.add(form, BorderLayout.CENTER); kartuLayanan.add(infoLayanan, BorderLayout.SOUTH);
        JPanel tombolItem = new JPanel(new GridLayout(1, 2, UIStyle.JARAK, 0)); tombolItem.setOpaque(false);
        javax.swing.JButton tambah = UIStyle.buatTombolUtama("Tambah Item");
        tombolHapusItem.setEnabled(false);
        tambah.addActionListener(event -> tambahItem()); tombolHapusItem.addActionListener(event -> hapusItem());
        tombolItem.add(tambah); tombolItem.add(tombolHapusItem);
        tabel.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(event ->
                tombolHapusItem.setEnabled(!event.getValueIsAdjusting() && tabel.getSelectedRow() >= 0));
        JScrollPane scroll = UIStyle.buatScrollTabel(tabel);
        scroll.setPreferredSize(new Dimension(0, TINGGI_TABEL_DETAIL));
        JPanel kartuTabel = UIStyle.buatKartu(new BorderLayout(0, UIStyle.JARAK));
        kartuTabel.add(UIStyle.buatSubjudul("Detail Item"), BorderLayout.NORTH); kartuTabel.add(scroll, BorderLayout.CENTER);
        JPanel bawah = new JPanel(new BorderLayout(UIStyle.JARAK, 0)); bawah.setOpaque(false);
        bawah.add(buatRingkasan(), BorderLayout.CENTER);
        JPanel aksi = new JPanel(new GridLayout(0, 1, 0, UIStyle.JARAK / 2)); aksi.setOpaque(false);
        javax.swing.JButton simpan = UIStyle.buatTombolUtama("Simpan Pesanan");
        javax.swing.JButton reset = UIStyle.buatTombolSekunder("Bersihkan / Reset Form");
        simpan.addActionListener(event -> simpan()); reset.addActionListener(event -> reset());
        aksi.add(simpan); aksi.add(reset); bawah.add(aksi, BorderLayout.EAST);
        atas.add(kartuLayanan, BorderLayout.CENTER); atas.add(tombolItem, BorderLayout.SOUTH);
        wadah.add(atas, BorderLayout.NORTH); wadah.add(kartuTabel, BorderLayout.CENTER); wadah.add(bawah, BorderLayout.SOUTH);
        return wadah;
    }

    private JPanel buatRingkasan() {
        JPanel kartu = UIStyle.buatKartu(new GridLayout(0, 2, UIStyle.JARAK, UIStyle.JARAK));
        kartu.add(UIStyle.buatLabel("Subtotal")); kartu.add(nilaiSubtotal);
        kartu.add(UIStyle.buatLabel("Diskon Member")); kartu.add(nilaiDiskon);
        kartu.add(UIStyle.buatSubjudul("Total Akhir")); kartu.add(nilaiTotal);
        kartu.add(UIStyle.buatLabel("Estimasi Selesai")); kartu.add(nilaiEstimasi);
        return kartu;
    }

    @Override
    public void muatUlang() {
        Pelanggan pelangganTerpilih = (Pelanggan) pelanggan.getSelectedItem();
        Parfum parfumTerpilih = (Parfum) parfum.getSelectedItem();
        Layanan layananTerpilih = (Layanan) layanan.getSelectedItem();
        int idPelanggan = pelangganTerpilih == null ? -1 : pelangganTerpilih.getId();
        int idParfum = parfumTerpilih == null ? -1 : parfumTerpilih.getId();
        int idLayanan = layananTerpilih == null ? -1 : layananTerpilih.getId();
        memperbaruiPilihan = true;
        try {
            pelanggan.removeAllItems();
            for (Pelanggan item : pelangganService.ambilSemua()) {
                pelanggan.addItem(item);
                if (item.getId() == idPelanggan) pelanggan.setSelectedItem(item);
            }
            parfum.removeAllItems();
            for (Parfum item : parfumService.ambilSemua()) {
                parfum.addItem(item);
                if (item.getId() == idParfum) parfum.setSelectedItem(item);
            }
            layanan.removeAllItems();
            for (Layanan item : layananService.ambilSemua()) {
                layanan.addItem(item);
                if (item.getId() == idLayanan) layanan.setSelectedItem(item);
            }
        } catch (Exception e) {
            tampilkanGagal(e);
        } finally {
            memperbaruiPilihan = false;
        }
        perbaruiInfoPelanggan();
        aturSatuan();
        hitung();
    }

    private void perbaruiInfoPelanggan() {
        Pelanggan p = (Pelanggan) pelanggan.getSelectedItem();
        infoPelanggan.setText(p == null ? "Tidak ada pelanggan" : p.getNama() + " — " + (p.isMember() ? "Member" : "Non-member"));
    }

    private void aturSatuan() {
        Layanan l = (Layanan) layanan.getSelectedItem();
        if (l == null) { infoLayanan.setText("Tidak ada layanan"); return; }
        infoLayanan.setText(l.getNama() + " | " + l.getSatuan() + " | " + FormatUtil.formatRupiah(l.getHarga()) + " | " + l.getDurasiHari() + " hari");
        memperbaruiPilihan = true;
        SpinnerNumberModel modelJumlah = "PCS".equals(l.getSatuan())
                ? new SpinnerNumberModel(1, 1, null, 1)
                : new SpinnerNumberModel(1.0, 1.0, null, 0.1);
        jumlah.setModel(modelJumlah); memperbaruiPilihan = false;
    }

    private void tambahItem() {
        Layanan terpilih = (Layanan) layanan.getSelectedItem();
        if (terpilih == null) { JOptionPane.showMessageDialog(this, "Pilih layanan terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE); return; }
        for (DetailPesanan d : detail) if (d.getLayananId() == terpilih.getId()) {
            JOptionPane.showMessageDialog(this, "Layanan ini sudah ada di detail pesanan.", "Validasi", JOptionPane.WARNING_MESSAGE); return;
        }
        Number nilai = (Number) jumlah.getValue();
        detail.add(new DetailPesanan(terpilih.getId(), new BigDecimal(nilai.toString())));
        perbaruiTabel(); hitung();
    }

    private void hapusItem() {
        int barisDipilih = tabel.getSelectedRow();
        if (barisDipilih >= 0 && barisDipilih < detail.size()) {
            detail.remove(barisDipilih); perbaruiTabel(); hitung();
        }
    }

    private void perbaruiTabel() {
        model.setRowCount(0);
        for (DetailPesanan d : detail) {
            Layanan l = cariLayanan(d.getLayananId());
            model.addRow(new Object[]{l == null ? "?" : l.getNama(), l == null ? "" : l.getSatuan(), d.getJumlah(),
                    FormatUtil.formatRupiah(d.getHargaSatuan()), FormatUtil.formatRupiah(d.getSubtotal())});
        }
    }

    private void hitung() {
        Pelanggan p = (Pelanggan) pelanggan.getSelectedItem();
        if (p == null || parfum.getSelectedItem() == null || detail.isEmpty()) { kosongkanRingkasan(); return; }
        try {
            Pesanan draft = buatPesanan(); pesananService.hitungBiaya(draft); tampilkanRingkasan(draft);
            perbaruiTabel();
        } catch (Exception e) { kosongkanRingkasan(); tampilkanGagal(e); }
    }

    private Pesanan buatPesanan() {
        Pelanggan p = (Pelanggan) pelanggan.getSelectedItem(); Parfum f = (Parfum) parfum.getSelectedItem();
        Pesanan draft = new Pesanan(); draft.setPelangganId(p == null ? 0 : p.getId());
        draft.setParfumId(f == null ? 0 : f.getId()); draft.setUserId(userId); draft.setTglMasuk(LocalDate.now());
        for (DetailPesanan d : detail) draft.tambahDetail(d);
        return draft;
    }

    private void tampilkanRingkasan(Pesanan p) {
        nilaiSubtotal.setText(FormatUtil.formatRupiah(p.getSubtotal())); nilaiDiskon.setText(FormatUtil.formatRupiah(p.getDiskon()));
        nilaiTotal.setText(FormatUtil.formatRupiah(p.getTotal())); nilaiEstimasi.setText(FormatUtil.formatTanggal(p.getTglEstimasi()));
    }
    private void kosongkanRingkasan() {
        nilaiSubtotal.setText(FormatUtil.formatRupiah(BigDecimal.ZERO)); nilaiDiskon.setText(FormatUtil.formatRupiah(BigDecimal.ZERO));
        nilaiTotal.setText(FormatUtil.formatRupiah(BigDecimal.ZERO)); nilaiEstimasi.setText("-");
    }
    private Layanan cariLayanan(int id) {
        for (int i = 0; i < layanan.getItemCount(); i++) if (layanan.getItemAt(i).getId() == id) return layanan.getItemAt(i);
        return null;
    }
    private void simpan() {
        try {
            Pesanan pesanan = buatPesanan(); pesananService.simpan(pesanan); tampilkanRingkasan(pesanan);
            JOptionPane.showMessageDialog(this, "Pesanan berhasil disimpan.\nNota: " + pesanan.getKodeNota()
                    + "\nTotal: " + FormatUtil.formatRupiah(pesanan.getTotal())
                    + "\nEstimasi selesai: " + FormatUtil.formatTanggal(pesanan.getTglEstimasi()), "Pesanan tersimpan", JOptionPane.INFORMATION_MESSAGE);
            reset();
        } catch (Exception e) { tampilkanGagal(e); }
    }
    private void reset() {
        detail.clear(); model.setRowCount(0); pelanggan.setSelectedIndex(pelanggan.getItemCount() == 0 ? -1 : 0);
        parfum.setSelectedIndex(parfum.getItemCount() == 0 ? -1 : 0); layanan.setSelectedIndex(layanan.getItemCount() == 0 ? -1 : 0);
        perbaruiInfoPelanggan(); aturSatuan(); kosongkanRingkasan();
    }
    private void tampilkanGagal(Exception e) {
        String kategori = e instanceof ValidasiException ? "Validasi ditolak" : "Pesanan gagal";
        JOptionPane.showMessageDialog(this, kategori + ": " + e.getMessage(), "Pesanan", JOptionPane.ERROR_MESSAGE);
    }
}

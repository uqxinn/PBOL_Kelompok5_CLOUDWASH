package laundry.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.math.BigDecimal;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;

import laundry.util.FormatUtil;

/**
 * Jendela preview visual untuk UIStyle.
 * Jalankan langsung method main() dari IntelliJ IDEA (tidak butuh database).
 */
public class UIDemo {

    private static final int LEBAR_JENDELA = 1000;
    private static final int TINGGI_JENDELA = 760;

    public static void main(String[] args) {

        SwingUtilities.invokeLater(UIDemo::tampilkan);
    }

    private static void tampilkan() {
        JFrame frame = new JFrame("CloudWash - Preview UIStyle");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JScrollPane scroll = new JScrollPane(buatKonten());
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UIStyle.BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(UIStyle.JARAK);

        frame.setContentPane(scroll);
        frame.setSize(LEBAR_JENDELA, TINGGI_JENDELA);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    static JPanel buatKonten() {
        JPanel konten = UIStyle.buatPanel(null);
        konten.setLayout(new BoxLayout(konten, BoxLayout.Y_AXIS));

        tambahBagian(konten, buatHeader());
        tambahBagian(konten, buatBagianTombol());
        tambahBagian(konten, buatBagianInput());
        tambahBagian(konten, buatBagianKartuPastel());
        tambahBagian(konten, buatBagianTabel());
        return konten;
    }

    // ===== Bagian-bagian preview =====

    private static JComponent buatHeader() {
        JPanel header = buatWadah(new GridLayout(0, 1, 0, 4));
        header.add(UIStyle.buatJudul("CloudWash"));
        header.add(UIStyle.buatLabelRedup(
                "Preview UIStyle - konsep soft aesthetic dengan warna pastel"));
        return header;
    }

    private static JComponent buatBagianTombol() {
        JPanel kartu = UIStyle.buatKartu(new BorderLayout(0, UIStyle.JARAK));
        kartu.add(UIStyle.buatSubjudul("Tombol"), BorderLayout.NORTH);

        JPanel baris = buatWadah(new FlowLayout(FlowLayout.LEFT, 10, 0));
        baris.add(UIStyle.buatTombolUtama("Simpan"));
        baris.add(UIStyle.buatTombolSekunder("Reset"));
        baris.add(UIStyle.buatTombolBahaya("Hapus"));

        JButton tombolNonaktif = UIStyle.buatTombolUtama("Nonaktif");
        tombolNonaktif.setEnabled(false);
        baris.add(tombolNonaktif);

        kartu.add(baris, BorderLayout.CENTER);
        kartu.add(UIStyle.buatLabelRedup(
                "Arahkan kursor dan klik tombol untuk melihat efek hover dan tekan."),
                BorderLayout.SOUTH);
        return kartu;
    }

    private static JComponent buatBagianInput() {
        JPanel kartu = UIStyle.buatKartu(new BorderLayout(0, UIStyle.JARAK));
        kartu.add(UIStyle.buatSubjudul("Input"), BorderLayout.NORTH);

        JTextField txtNama = UIStyle.buatTextField(20);
        txtNama.setText("Andi Pratama");
        JTextField txtNoHp = UIStyle.buatTextField(20);
        JPasswordField txtPassword = UIStyle.buatPasswordField();
        txtPassword.setText("Admin123!");

        JPanel form = buatWadah(new GridLayout(0, 2, UIStyle.JARAK, 10));
        form.add(UIStyle.buatLabel("Nama Pelanggan"));
        form.add(txtNama);
        form.add(UIStyle.buatLabel("Nomor HP"));
        form.add(txtNoHp);
        form.add(UIStyle.buatLabel("Password"));
        form.add(txtPassword);

        JPanel pembatasLebar = buatWadah(new BorderLayout());
        pembatasLebar.add(form, BorderLayout.WEST);
        kartu.add(pembatasLebar, BorderLayout.CENTER);
        kartu.add(UIStyle.buatLabelRedup(
                "Klik salah satu field: border berubah biru saat fokus."),
                BorderLayout.SOUTH);
        return kartu;
    }

    private static JComponent buatBagianKartuPastel() {
        JPanel baris = buatWadah(new GridLayout(1, 4, UIStyle.JARAK, 0));
        baris.add(buatKartuStatistik("Pesanan Hari Ini", "8", UIStyle.SOFT_BLUE));
        baris.add(buatKartuStatistik("Antrean", "12", UIStyle.LAVENDER));
        baris.add(buatKartuStatistik("Siap Diambil", "5", UIStyle.MINT));
        baris.add(buatKartuStatistik("Pendapatan Hari Ini",
                FormatUtil.formatRupiah(new BigDecimal("445500")), UIStyle.SURFACE));
        return baris;
    }

    private static JComponent buatKartuStatistik(String judul, String nilai, Color warna) {
        JPanel kartu = UIStyle.buatKartu(new BorderLayout(0, 6), warna);
        kartu.add(UIStyle.buatLabelRedup(judul), BorderLayout.NORTH);
        kartu.add(UIStyle.buatJudul(nilai), BorderLayout.CENTER);
        return kartu;
    }

    private static JComponent buatBagianTabel() {
        JPanel kartu = UIStyle.buatKartu(new BorderLayout(0, UIStyle.JARAK));
        kartu.add(UIStyle.buatSubjudul("Tabel Pesanan"), BorderLayout.NORTH);

        JTable tabel = new JTable(buatModelContoh());
        JScrollPane scrollTabel = UIStyle.buatScrollTabel(tabel);
        scrollTabel.setPreferredSize(new Dimension(0, 230));
        kartu.add(scrollTabel, BorderLayout.CENTER);
        return kartu;
    }

    private static DefaultTableModel buatModelContoh() {
        String[] kolom = {"Kode Nota", "Pelanggan", "Layanan", "Status", "Jumlah", "Total"};
        Object[][] data = {
            {"LDR-20261129-A1B2", "Andi Pratama", "Cuci Setrika Reguler", "DITERIMA", 3,
                FormatUtil.formatRupiah(new BigDecimal("27000"))},
            {"LDR-20261129-C3D4", "Budi Santoso", "Cuci Bed Cover", "DIPROSES", 1,
                FormatUtil.formatRupiah(new BigDecimal("25000"))},
            {"LDR-20261128-E5F6", "Siti Rahma", "Cuci Express", "SELESAI", 2,
                FormatUtil.formatRupiah(new BigDecimal("27000"))},
            {"LDR-20261128-G7H8", "Nadia Putri", "Cuci Sepatu", "DIAMBIL", 2,
                FormatUtil.formatRupiah(new BigDecimal("60000"))},
            {"LDR-20261127-J9K0", "Dimas Kurniawan", "Dry Cleaning Jas", "BATAL", 1,
                FormatUtil.formatRupiah(new BigDecimal("36000"))},
        };
        return new DefaultTableModel(data, kolom) {
            private static final long serialVersionUID = 1L;

            @Override
            public Class<?> getColumnClass(int indeksKolom) {
                return indeksKolom == 4 ? Integer.class : String.class;
            }

            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
    }

    // ===== Helper tata letak =====

    /** Wadah transparan agar latar dari UIStyle di belakangnya tetap terlihat. */
    private static JPanel buatWadah(LayoutManager layout) {
        JPanel wadah = new JPanel(layout);
        wadah.setOpaque(false);
        return wadah;
    }

    private static void tambahBagian(JPanel konten, JComponent bagian) {
        bagian.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        bagian.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                bagian.getPreferredSize().height));
        if (konten.getComponentCount() > 0) {
            JComponent jarak = (JComponent) Box.createVerticalStrut(UIStyle.JARAK);
            jarak.setAlignmentX(JComponent.LEFT_ALIGNMENT);
            konten.add(jarak);
        }
        konten.add(bagian);
    }
}

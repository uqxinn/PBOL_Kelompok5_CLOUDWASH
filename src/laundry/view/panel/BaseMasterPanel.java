package laundry.view.panel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import laundry.view.UIStyle;

public abstract class BaseMasterPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JTextField txtCari = UIStyle.buatTextField(24);
    private final JButton btnTambah = UIStyle.buatTombolUtama("Tambah");
    private final JButton btnUbah = UIStyle.buatTombolSekunder("Ubah");
    private final JButton btnHapus = UIStyle.buatTombolBahaya("Hapus");
    private final DefaultTableModel modelTabel;
    private final JTable tabel;
    private final TableRowSorter<DefaultTableModel> pengurut;

    /**
     * Membuat kerangka halaman master data.
     */
    protected BaseMasterPanel(String judul, String deskripsi, String... namaKolom) {
        super(new BorderLayout(UIStyle.JARAK, UIStyle.JARAK));
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                UIStyle.JARAK, UIStyle.JARAK, UIStyle.JARAK, UIStyle.JARAK));

        modelTabel = new DefaultTableModel(namaKolom, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
        tabel = new JTable(modelTabel);
        tabel.setRowSelectionAllowed(true);
        tabel.setColumnSelectionAllowed(false);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        pengurut = new TableRowSorter<>(modelTabel);
        tabel.setRowSorter(pengurut);

        add(buatBagianAtas(judul, deskripsi), BorderLayout.NORTH);
        add(buatBagianTabel(), BorderLayout.CENTER);

        // Pasang setelah styling tabel agar status aksi mengikuti seleksi final.
        tabel.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                aturStatusTombol();
            }
        });

        btnTambah.addActionListener(event -> saatTambah());
        btnUbah.addActionListener(event -> {
            int indeks = barisTerpilih();
            if (indeks >= 0) {
                saatUbah(indeks);
            }
        });
        btnHapus.addActionListener(event -> {
            int indeks = barisTerpilih();
            if (indeks >= 0) {
                saatHapus(indeks);
            }
        });
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
        txtCari.setToolTipText("Cari pada semua kolom");
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                terapkanPencarian();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                terapkanPencarian();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                terapkanPencarian();
            }
        });
    }

    protected abstract void saatTambah();

    protected abstract void saatUbah(int indeksBaris);

    protected abstract void saatHapus(int indeksBaris);

    protected final JTable getTabel() {
        return tabel;
    }

    protected final DefaultTableModel getModelTabel() {
        return modelTabel;
    }

    protected final JTextField getFieldPencarian() {
        return txtCari;
    }

    /** Mengatur ketersediaan aksi hapus untuk role yang sedang login. */
    protected final void aturAksiHapusDiaktifkan(boolean diaktifkan) {
        btnHapus.setVisible(diaktifkan);
        btnHapus.setEnabled(diaktifkan && tabel.getSelectedRowCount() == 1);
    }

    /** Memilih baris di bawah pointer lalu menampilkan menu konteks pada klik kanan. */
    protected final void pasangMenuKonteks(JPopupMenu menu) {
        getTabel().addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent event) { tampilkanJikaPemicu(event); }
            @Override public void mouseReleased(MouseEvent event) { tampilkanJikaPemicu(event); }

            private void tampilkanJikaPemicu(MouseEvent event) {
                if (!event.isPopupTrigger()) return;
                int barisView = getTabel().rowAtPoint(event.getPoint());
                if (barisView < 0) return;
                getTabel().setRowSelectionInterval(barisView, barisView);
                menu.show(getTabel(), event.getX(), event.getY());
            }
        });
    }

    protected final int barisTerpilih() {
        if (tabel.getSelectedRowCount() != 1) {
            return -1;
        }
        int indeksView = tabel.getSelectedRow();
        return indeksView < 0 ? -1 : tabel.convertRowIndexToModel(indeksView);
    }

    private JPanel buatBagianAtas(String judul, String deskripsi) {
        JPanel bagianAtas = new JPanel(new BorderLayout(0, UIStyle.JARAK));
        bagianAtas.setOpaque(false);

        JPanel identitas = new JPanel(new BorderLayout(0, 4));
        identitas.setOpaque(false);
        JLabel lblJudul = UIStyle.buatJudul(judul);
        JLabel lblDeskripsi = UIStyle.buatLabelRedup(deskripsi);
        identitas.add(lblJudul, BorderLayout.NORTH);
        identitas.add(lblDeskripsi, BorderLayout.CENTER);

        JPanel barisAksi = new JPanel(new BorderLayout(UIStyle.JARAK, 0));
        barisAksi.setOpaque(false);
        JPanel areaCari = new JPanel(new BorderLayout(8, 0));
        areaCari.setOpaque(false);
        JLabel lblCari = UIStyle.buatLabel("Cari");
        lblCari.setHorizontalAlignment(SwingConstants.LEFT);
        areaCari.add(lblCari, BorderLayout.WEST);
        areaCari.add(txtCari, BorderLayout.CENTER);

        JPanel tombolAksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombolAksi.setOpaque(false);
        tombolAksi.add(btnTambah);
        tombolAksi.add(btnUbah);
        tombolAksi.add(btnHapus);

        barisAksi.add(areaCari, BorderLayout.CENTER);
        barisAksi.add(tombolAksi, BorderLayout.EAST);
        bagianAtas.add(identitas, BorderLayout.NORTH);
        bagianAtas.add(barisAksi, BorderLayout.CENTER);
        return bagianAtas;
    }

    private JScrollPane buatBagianTabel() {
        JScrollPane scroll = UIStyle.buatScrollTabel(tabel);
        scroll.setPreferredSize(new java.awt.Dimension(0, 360));
        return scroll;
    }

    private void terapkanPencarian() {
        String teks = txtCari.getText().trim();
        pengurut.setRowFilter(teks.isEmpty() ? null : RowFilter.regexFilter("(?i)" +
                java.util.regex.Pattern.quote(teks)));
        aturStatusTombol();
    }

    private void aturStatusTombol() {
        boolean adaPilihan = tabel.getSelectedRowCount() == 1;
        btnUbah.setEnabled(adaPilihan);
        btnHapus.setEnabled(adaPilihan);
    }
}

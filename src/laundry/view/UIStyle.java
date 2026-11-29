package laundry.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Arrays;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Gaya tampilan CloudWash dengan konsep soft aesthetic (warna pastel).
 * Semua komponen view sebaiknya dibuat melalui factory method di kelas ini
 * agar tampilan seluruh aplikasi konsisten.
 */
public final class UIStyle {

    // ===== Warna utama =====
    public static final Color PRIMARY = new Color(0xA8C9F5);
    public static final Color BACKGROUND = new Color(0xF5F7FC);
    public static final Color SURFACE = new Color(0xFFFFFF);
    public static final Color SOFT_BLUE = new Color(0xE4EDFC);
    public static final Color LAVENDER = new Color(0xDCD8F5);
    public static final Color MINT = new Color(0xD7EEE5);
    public static final Color TEXT = new Color(0x46546B);

    // ===== Warna turunan =====
    public static final Color PRIMARY_HOVER = new Color(0x93BBF0);
    public static final Color PRIMARY_PRESSED = new Color(0x7FADEB);
    public static final Color TEXT_MUTED = new Color(0x8A95A8);
    public static final Color BORDER = new Color(0xDDE3EE);
    public static final Color DANGER = new Color(0xF5C6CB);
    public static final Color DANGER_HOVER = new Color(0xF0B0B7);
    public static final Color DANGER_PRESSED = new Color(0xEA9AA3);
    public static final Color DANGER_TEXT = new Color(0x8C3B45);
    public static final Color DISABLED = new Color(0xECEFF4);

    // ===== Font =====
    private static final String FAMILI_FONT = pilihFamiliFont(
            "Segoe UI", "Poppins", "Nunito", "SansSerif");

    public static final Font FONT_JUDUL = new Font(FAMILI_FONT, Font.BOLD, 22);
    public static final Font FONT_SUBJUDUL = new Font(FAMILI_FONT, Font.BOLD, 16);
    public static final Font FONT_BIASA = new Font(FAMILI_FONT, Font.PLAIN, 13);
    public static final Font FONT_TEBAL = new Font(FAMILI_FONT, Font.BOLD, 13);
    public static final Font FONT_KECIL = new Font(FAMILI_FONT, Font.PLAIN, 11);

    // ===== Ukuran =====
    public static final int RADIUS = 14;
    public static final int TINGGI_KOMPONEN = 36;
    public static final int TINGGI_BARIS_TABEL = 32;
    public static final int JARAK = 16;

    private UIStyle() {
    }

    // ===== Tombol =====

    public static JButton buatTombolUtama(String teks) {
        return new TombolLembut(teks, PRIMARY, PRIMARY_HOVER, PRIMARY_PRESSED, TEXT);
    }

    public static JButton buatTombolSekunder(String teks) {
        return new TombolLembut(teks, SOFT_BLUE, LAVENDER, PRIMARY, TEXT);
    }

    public static JButton buatTombolBahaya(String teks) {
        return new TombolLembut(teks, DANGER, DANGER_HOVER, DANGER_PRESSED, DANGER_TEXT);
    }

    // ===== Input =====

    public static JTextField buatTextField() {
        return buatTextField(0);
    }

    public static JTextField buatTextField(int kolom) {
        JTextField field = new JTextField(kolom) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics grafis) {
                isiLatarBulat(this, grafis);
                super.paintComponent(grafis);
            }
        };
        aturTextField(field);
        field.setOpaque(false);
        return field;
    }

    public static JPasswordField buatPasswordField() {
        JPasswordField field = new JPasswordField() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics grafis) {
                isiLatarBulat(this, grafis);
                super.paintComponent(grafis);
            }
        };
        aturTextField(field);
        field.setOpaque(false);
        return field;
    }

    /**
     * Menerapkan gaya pada text field yang sudah ada (termasuk JPasswordField).
     * Field tetap opaque sehingga sudutnya berlatar putih; gunakan
     * buatTextField/buatPasswordField untuk sudut yang benar-benar bulat.
     */
    public static void aturTextField(JTextField field) {
        Border normal = new BorderBulat(BORDER, RADIUS, new Insets(6, 12, 6, 12));
        Border fokus = new BorderBulat(PRIMARY, RADIUS, new Insets(6, 12, 6, 12));

        field.setFont(FONT_BIASA);
        field.setForeground(TEXT);
        field.setBackground(SURFACE);
        field.setCaretColor(TEXT);
        field.setSelectionColor(SOFT_BLUE);
        field.setSelectedTextColor(TEXT);
        field.setBorder(normal);
        field.setPreferredSize(new Dimension(
                field.getPreferredSize().width, TINGGI_KOMPONEN));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                field.setBorder(fokus);
            }

            @Override
            public void focusLost(FocusEvent event) {
                field.setBorder(normal);
            }
        });
    }

    // ===== Label =====

    public static JLabel buatJudul(String teks) {
        return buatLabel(teks, FONT_JUDUL, TEXT);
    }

    public static JLabel buatSubjudul(String teks) {
        return buatLabel(teks, FONT_SUBJUDUL, TEXT);
    }

    public static JLabel buatLabel(String teks) {
        return buatLabel(teks, FONT_BIASA, TEXT);
    }

    public static JLabel buatLabelRedup(String teks) {
        return buatLabel(teks, FONT_KECIL, TEXT_MUTED);
    }

    private static JLabel buatLabel(String teks, Font font, Color warna) {
        JLabel label = new JLabel(teks);
        label.setFont(font);
        label.setForeground(warna);
        return label;
    }

    // ===== Panel =====

    /** Panel latar halaman (warna background) dengan padding standar. */
    public static JPanel buatPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(JARAK, JARAK, JARAK, JARAK));
        return panel;
    }

    /** Panel kartu putih bersudut bulat untuk mengelompokkan konten. */
    public static JPanel buatKartu(LayoutManager layout) {
        return buatKartu(layout, SURFACE);
    }

    /** Panel kartu dengan warna isi tertentu, misalnya MINT atau LAVENDER. */
    public static JPanel buatKartu(LayoutManager layout, Color warnaIsi) {
        JPanel kartu = new PanelBulat(layout, warnaIsi);
        kartu.setBorder(BorderFactory.createEmptyBorder(JARAK, JARAK, JARAK, JARAK));
        return kartu;
    }

    // ===== Tabel =====

    public static void aturTabel(JTable tabel) {
        tabel.setFont(FONT_BIASA);
        tabel.setForeground(TEXT);
        tabel.setBackground(SURFACE);
        tabel.setRowHeight(TINGGI_BARIS_TABEL);
        tabel.setShowGrid(false);
        tabel.setIntercellSpacing(new Dimension(0, 0));
        tabel.setSelectionBackground(SOFT_BLUE);
        tabel.setSelectionForeground(TEXT);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setFillsViewportHeight(true);

        tabel.setDefaultRenderer(Object.class, new RendererSel(SwingConstants.LEFT));
        tabel.setDefaultRenderer(Number.class, new RendererSel(SwingConstants.RIGHT));

        JTableHeader header = tabel.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(
                header.getPreferredSize().width, TINGGI_BARIS_TABEL + 4));
        header.setDefaultRenderer(new RendererHeader());
    }

    /** Membungkus tabel dalam scroll pane yang sudah diberi gaya. */
    public static JScrollPane buatScrollTabel(JTable tabel) {
        aturTabel(tabel);
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(SURFACE);
        return scroll;
    }

    // ===== Helper =====

    private static String pilihFamiliFont(String... kandidat) {
        String[] tersedia = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();
        for (String nama : kandidat) {
            if (Arrays.asList(tersedia).contains(nama)) {
                return nama;
            }
        }
        return Font.SANS_SERIF;
    }

    private static void isiLatarBulat(Component komponen, Graphics grafis) {
        Graphics2D g2 = siapkanGrafis(grafis);
        g2.setColor(komponen.isEnabled() ? komponen.getBackground() : DISABLED);
        g2.fillRoundRect(0, 0, komponen.getWidth() - 1, komponen.getHeight() - 1,
                RADIUS, RADIUS);
        g2.dispose();
    }

    private static Graphics2D siapkanGrafis(Graphics grafis) {
        Graphics2D g2 = (Graphics2D) grafis.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        return g2;
    }

    // ===== Komponen kustom =====

    private static final class TombolLembut extends JButton {

        private static final long serialVersionUID = 1L;

        private final Color warnaNormal;
        private final Color warnaHover;
        private final Color warnaTekan;

        private TombolLembut(String teks, Color warnaNormal, Color warnaHover,
                Color warnaTekan, Color warnaTeks) {
            super(teks);
            this.warnaNormal = warnaNormal;
            this.warnaHover = warnaHover;
            this.warnaTekan = warnaTekan;

            setFont(FONT_TEBAL);
            setForeground(warnaTeks);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
            setPreferredSize(new Dimension(
                    getPreferredSize().width, TINGGI_KOMPONEN));
        }

        @Override
        protected void paintComponent(Graphics grafis) {
            Graphics2D g2 = siapkanGrafis(grafis);
            Color warna;
            if (!isEnabled()) {
                warna = DISABLED;
            } else if (getModel().isPressed()) {
                warna = warnaTekan;
            } else if (getModel().isRollover()) {
                warna = warnaHover;
            } else {
                warna = warnaNormal;
            }
            g2.setColor(warna);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), RADIUS, RADIUS);
            g2.dispose();
            super.paintComponent(grafis);
        }
    }

    private static final class PanelBulat extends JPanel {

        private static final long serialVersionUID = 1L;

        private final Color warnaIsi;

        private PanelBulat(LayoutManager layout, Color warnaIsi) {
            super(layout);
            this.warnaIsi = warnaIsi;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics grafis) {
            Graphics2D g2 = siapkanGrafis(grafis);
            g2.setColor(warnaIsi);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIUS, RADIUS);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIUS, RADIUS);
            g2.dispose();
            super.paintComponent(grafis);
        }
    }

    private static final class BorderBulat extends AbstractBorder {

        private static final long serialVersionUID = 1L;

        private final Color warna;
        private final int radius;
        private final Insets padding;

        private BorderBulat(Color warna, int radius, Insets padding) {
            this.warna = warna;
            this.radius = radius;
            this.padding = padding;
        }

        @Override
        public void paintBorder(Component komponen, Graphics grafis,
                int x, int y, int lebar, int tinggi) {
            Graphics2D g2 = siapkanGrafis(grafis);
            g2.setColor(warna);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, lebar - 1, tinggi - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component komponen) {
            return new Insets(padding.top, padding.left, padding.bottom, padding.right);
        }

        @Override
        public Insets getBorderInsets(Component komponen, Insets insets) {
            insets.set(padding.top, padding.left, padding.bottom, padding.right);
            return insets;
        }
    }

    private static final class RendererSel extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        private RendererSel(int perataan) {
            setHorizontalAlignment(perataan);
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabel, Object nilai,
                boolean dipilih, boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(tabel, nilai, dipilih, false, baris, kolom);
            setFont(FONT_BIASA);
            setForeground(TEXT);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            if (dipilih) {
                setBackground(SOFT_BLUE);
            } else {
                setBackground(baris % 2 == 0 ? SURFACE : BACKGROUND);
            }
            return this;
        }
    }

    private static final class RendererHeader extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable tabel, Object nilai,
                boolean dipilih, boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(tabel, nilai, false, false, baris, kolom);
            setFont(FONT_TEBAL);
            setForeground(TEXT);
            setBackground(LAVENDER);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }
}

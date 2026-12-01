package laundry.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.util.EnumMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import laundry.view.panel.PanelMuatUlang;

public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_PETUGAS = "PETUGAS";

    private static final int LEBAR_JENDELA = 1100;
    private static final int TINGGI_JENDELA = 700;
    private static final int LEBAR_SIDEBAR = 220;
    private static final int LEBAR_SIDEBAR_CIUT = 76;
    private static final int LEBAR_KARTU_PLACEHOLDER = 440;

    /**
     * Daftar halaman beserta hak akses per role.
     */
    public enum Halaman {
        //                 judul               ADMIN  PETUGAS
        DASHBOARD("Dashboard", true, true),
        KATEGORI_LAYANAN("Kategori Layanan", true, false),
        PARFUM("Parfum", true, false),
        PELANGGAN("Pelanggan", true, true),
        LAYANAN("Layanan", true, false),
        PESANAN("Pesanan", true, true),
        STATUS_PEMBAYARAN("Status & Pembayaran", true, true),
        LAPORAN("Laporan", true, true);

        private final String judul;
        private final boolean bolehAdmin;
        private final boolean bolehPetugas;

        Halaman(String judul, boolean bolehAdmin, boolean bolehPetugas) {
            this.judul = judul;
            this.bolehAdmin = bolehAdmin;
            this.bolehPetugas = bolehPetugas;
        }

        public String getJudul() {
            return judul;
        }

        public boolean bolehDiakses(String role) {
            return ROLE_ADMIN.equals(role) ? bolehAdmin : bolehPetugas;
        }

        private String getSingkatan() {
            StringBuilder singkatan = new StringBuilder();
            for (String kata : judul.split(" ")) {
                singkatan.append(kata.charAt(0));
            }
            return singkatan.toString();
        }
    }

    private final String namaPengguna;
    private final String role;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel areaKonten = new JPanel(cardLayout);
    private final Map<Halaman, JComponent> daftarHalaman = new EnumMap<>(Halaman.class);

    private final JPanel sidebar = new JPanel();
    private final JButton btnCiutkan = UIStyle.buatTombolSekunder("«");
    private final JLabel lblJudulHalaman = UIStyle.buatSubjudul("");

    private Halaman halamanAktif;
    private boolean sidebarCiut;
    private Runnable aksiKeluar = this::kembaliKeLogin;

    public MainFrame(String namaPengguna, String role) {
        super("CloudWash");
        if (!ROLE_ADMIN.equals(role) && !ROLE_PETUGAS.equals(role)) {
            throw new IllegalArgumentException("Role tidak dikenal: " + role);
        }
        this.namaPengguna = namaPengguna == null || namaPengguna.isBlank()
                ? role : namaPengguna.trim();
        this.role = role;

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(LEBAR_JENDELA, TINGGI_JENDELA);
        setMinimumSize(new Dimension(800, 520));
        setLocationRelativeTo(null);

        areaKonten.setOpaque(false);
        for (Halaman halaman : Halaman.values()) {
            if (halaman.bolehDiakses(role)) {
                pasangHalaman(halaman, buatPlaceholder(halaman));
            }
        }

        JPanel latar = new JPanel(new BorderLayout());
        latar.setBackground(UIStyle.BACKGROUND);
        latar.add(buatSidebarWadah(), BorderLayout.WEST);
        latar.add(buatBagianKanan(), BorderLayout.CENTER);
        setContentPane(latar);

        tampilkanHalaman(Halaman.DASHBOARD);
    }

    // ===== API untuk anggota tim =====

    /**
     * Mengganti isi halaman, misalnya placeholder diganti DashboardPanel.
     */
    public final void pasangHalaman(Halaman halaman, JComponent panel) {
        if (!halaman.bolehDiakses(role)) {
            return;
        }
        JComponent lama = daftarHalaman.put(halaman, panel);
        if (lama != null) {
            areaKonten.remove(lama);
        }
        areaKonten.add(panel, halaman.name());
        if (halaman == halamanAktif) {
            cardLayout.show(areaKonten, halaman.name());
        }
        areaKonten.revalidate();
        areaKonten.repaint();
    }

    public final void tampilkanHalaman(Halaman halaman) {
        if (!daftarHalaman.containsKey(halaman)) {
            return;
        }
        halamanAktif = halaman;
        cardLayout.show(areaKonten, halaman.name());
        lblJudulHalaman.setText(halaman.getJudul());
        bangunMenuSidebar();
        JComponent panel = daftarHalaman.get(halaman);
        if (panel instanceof PanelMuatUlang) {
            ((PanelMuatUlang) panel).muatUlang();
        }
    }

    /** Mengganti aksi tombol Keluar. Bawaan: tutup jendela dan buka LoginFrame. */
    public void setAksiKeluar(Runnable aksiKeluar) {
        this.aksiKeluar = aksiKeluar;
    }

    public String getRole() {
        return role;
    }

    public String getNamaPengguna() {
        return namaPengguna;
    }

    // ===== Header =====

    private JPanel buatBagianKanan() {
        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setOpaque(false);
        kanan.add(buatHeader(), BorderLayout.NORTH);

        JPanel bungkusKonten = UIStyle.buatPanel(new BorderLayout());
        bungkusKonten.add(areaKonten, BorderLayout.CENTER);
        kanan.add(bungkusKonten, BorderLayout.CENTER);
        return kanan;
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIStyle.SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UIStyle.BORDER),
                BorderFactory.createEmptyBorder(10, UIStyle.JARAK, 10, UIStyle.JARAK)));

        btnCiutkan.setToolTipText("Ciutkan menu");
        btnCiutkan.addActionListener(event -> aturSidebarCiut(!sidebarCiut));

        JPanel kiri = buatWadah(new FlowLayout(FlowLayout.LEFT, 12, 0));
        kiri.add(btnCiutkan);
        kiri.add(lblJudulHalaman);

        JPanel identitas = buatWadah(new GridLayout(0, 1));
        JLabel lblNama = beriRuangTeks(UIStyle.buatLabel(namaPengguna));
        lblNama.setHorizontalAlignment(SwingConstants.RIGHT);
        JLabel lblRole = beriRuangTeks(UIStyle.buatLabelRedup(
                ROLE_ADMIN.equals(role) ? "Admin" : "Petugas"));
        lblRole.setHorizontalAlignment(SwingConstants.RIGHT);
        identitas.add(lblNama);
        identitas.add(lblRole);

        JButton btnKeluar = UIStyle.buatTombolSekunder("Keluar");
        btnKeluar.addActionListener(event -> konfirmasiKeluar());

        JPanel kanan = buatWadah(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        kanan.add(identitas);
        kanan.add(btnKeluar);

        header.add(kiri, BorderLayout.WEST);
        header.add(kanan, BorderLayout.EAST);
        return header;
    }

    // ===== Sidebar =====

    private JPanel buatSidebarWadah() {
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UIStyle.SURFACE);
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, UIStyle.BORDER),
                BorderFactory.createEmptyBorder(UIStyle.JARAK, 12, UIStyle.JARAK, 12)));
        aturLebarSidebar();
        return sidebar;
    }

    /** Menyusun ulang menu; menu aktif memakai tombol utama, lainnya sekunder. */
    private void bangunMenuSidebar() {
        sidebar.removeAll();

        JLabel lblMerek = UIStyle.buatSubjudul(sidebarCiut ? "CW" : "CloudWash");
        lblMerek.setHorizontalAlignment(SwingConstants.CENTER);
        tambahKeSidebar(lblMerek, 0);
        sidebar.add(Box.createVerticalStrut(UIStyle.JARAK));

        if (!sidebarCiut) {
            tambahKeSidebar(UIStyle.buatLabelRedup("MENU"), 0);
            sidebar.add(Box.createVerticalStrut(6));
        }

        for (Halaman halaman : daftarHalaman.keySet()) {
            JButton tombol = halaman == halamanAktif
                    ? UIStyle.buatTombolUtama(teksMenu(halaman))
                    : UIStyle.buatTombolSekunder(teksMenu(halaman));
            tombol.setHorizontalAlignment(sidebarCiut
                    ? SwingConstants.CENTER : SwingConstants.LEFT);
            tombol.setToolTipText(halaman.getJudul());
            tombol.addActionListener(event -> tampilkanHalaman(halaman));
            tambahKeSidebar(tombol, 8);
        }

        sidebar.add(Box.createVerticalGlue());
        sidebar.revalidate();
        sidebar.repaint();
    }

    private String teksMenu(Halaman halaman) {
        return sidebarCiut ? halaman.getSingkatan() : halaman.getJudul();
    }

    private void tambahKeSidebar(JComponent komponen, int jarakAtas) {
        if (jarakAtas > 0) {
            sidebar.add(Box.createVerticalStrut(jarakAtas));
        }
        komponen.setAlignmentX(CENTER_ALIGNMENT);
        komponen.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                komponen.getPreferredSize().height));
        sidebar.add(komponen);
    }

    private void aturSidebarCiut(boolean ciut) {
        sidebarCiut = ciut;
        btnCiutkan.setText(ciut ? "»" : "«");
        btnCiutkan.setToolTipText(ciut ? "Lebarkan menu" : "Ciutkan menu");
        aturLebarSidebar();
        bangunMenuSidebar();
    }

    private void aturLebarSidebar() {
        int lebar = sidebarCiut ? LEBAR_SIDEBAR_CIUT : LEBAR_SIDEBAR;
        sidebar.setPreferredSize(new Dimension(lebar, 0));
        sidebar.revalidate();
    }

    // ===== Placeholder =====

    private JComponent buatPlaceholder(Halaman halaman) {
        JPanel kartu = UIStyle.buatKartu(new GridLayout(0, 1, 0, 8));
        kartu.setBorder(BorderFactory.createEmptyBorder(
                UIStyle.JARAK * 2, UIStyle.JARAK * 2, UIStyle.JARAK * 2, UIStyle.JARAK * 2));
        kartu.add(beriRuangTeks(UIStyle.buatJudul(halaman.getJudul())));
        kartu.add(beriRuangTeks(UIStyle.buatLabel("Halaman ini belum dibuat.")));
        kartu.add(beriRuangTeks(UIStyle.buatLabelRedup(keteranganPlaceholder(halaman))));

        Dimension ukuran = kartu.getPreferredSize();
        kartu.setPreferredSize(new Dimension(
                Math.max(ukuran.width + 60, LEBAR_KARTU_PLACEHOLDER), ukuran.height));

        JPanel tengah = buatWadah(new GridBagLayout());
        tengah.add(kartu);
        return tengah;
    }

    private String keteranganPlaceholder(Halaman halaman) {
        switch (halaman) {
            case DASHBOARD:
                return "Data tersedia dari DashboardDao; panel tampilan menyusul.";
            case KATEGORI_LAYANAN:
                return "Menunggu model, DAO, dan service kategori layanan dari backend.";
            case PARFUM:
                return "Menunggu model, DAO, dan service parfum dari backend.";
            case PELANGGAN:
                return "Kelola data pelanggan.";
            case LAYANAN:
                return "Kelola layanan laundry.";
            case PESANAN:
                return "Buat transaksi pesanan laundry.";
            case STATUS_PEMBAYARAN:
                return "Pantau status dan pembayaran pesanan.";
            case LAPORAN:
                return "Lihat riwayat, pesanan belum diambil, dan omzet.";
            default:
                return "";
        }
    }

    // ===== Aksi =====

    private void konfirmasiKeluar() {
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Keluar dari CloudWash?", "Keluar",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (pilihan == JOptionPane.YES_OPTION && aksiKeluar != null) {
            aksiKeluar.run();
        }
    }

    private void kembaliKeLogin() {
        dispose();
        new LoginFrame().setVisible(true);
    }


    private static JLabel beriRuangTeks(JLabel label) {
        label.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
        return label;
    }

    private static JPanel buatWadah(LayoutManager layout) {
        JPanel wadah = new JPanel(layout);
        wadah.setOpaque(false);
        return wadah;
    }

    public static void main(String[] args) {
        String role = args.length > 0 ? args[0].toUpperCase() : ROLE_ADMIN;
        String nama = ROLE_ADMIN.equals(role) ? "Administrator CLOUDWASH" : "Petugas CLOUDWASH";
        SwingUtilities.invokeLater(() -> new MainFrame(nama, role).setVisible(true));
    }
}

package laundry.view;

import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.sql.SQLException;
import java.util.Arrays;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import laundry.exception.ValidasiException;


public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final int LEBAR_JENDELA = 900;
    private static final int TINGGI_JENDELA = 600;
    private static final int LEBAR_KARTU = 380;
    private static final String PESAN_BACKEND_BELUM_ADA =
            "Fitur login belum tersedia.\n"
            + "Backend autentikasi (service untuk tabel users) belum dibuat.";

    @FunctionalInterface
    public interface PenanganLogin {

        /**
         * Memverifikasi username dan password.
         */
        void login(String username, char[] password)
                throws SQLException, ValidasiException;
    }

    private final JTextField txtUsername = UIStyle.buatTextField(20);
    private final JPasswordField txtPassword = UIStyle.buatPasswordField();
    private final JButton btnLogin = UIStyle.buatTombolUtama("Login");
    private final JLabel lblPesan = UIStyle.buatLabelRedup(" ");

    private PenanganLogin penanganLogin;

    public LoginFrame() {
        super("CloudWash - Login");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setContentPane(buatLatar());
        setSize(LEBAR_JENDELA, TINGGI_JENDELA);
        setMinimumSize(new Dimension(LEBAR_KARTU + 80, 520));
        setLocationRelativeTo(null);

        getRootPane().setDefaultButton(btnLogin);
        btnLogin.addActionListener(event -> prosesLogin());
        txtUsername.addActionListener(event -> txtPassword.requestFocusInWindow());
    }


    public void setPenanganLogin(PenanganLogin penanganLogin) {
        this.penanganLogin = penanganLogin;
    }

    // ===== Tampilan =====

    private JPanel buatLatar() {
        JPanel latar = UIStyle.buatPanel(new GridBagLayout());
        latar.add(buatKartuLogin());
        return latar;
    }

    private JPanel buatKartuLogin() {
        JPanel kartu = UIStyle.buatKartu(null);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBorder(BorderFactory.createEmptyBorder(
                UIStyle.JARAK * 2, UIStyle.JARAK * 2, UIStyle.JARAK * 2, UIStyle.JARAK * 2));

        tambah(kartu, buatAksenPastel(), 0);
        tambah(kartu, UIStyle.buatJudul("CloudWash"), UIStyle.JARAK);
        tambah(kartu, UIStyle.buatLabelRedup("Masuk untuk mengelola pesanan laundry"), 4);

        tambah(kartu, UIStyle.buatLabel("Username"), UIStyle.JARAK + 8);
        tambah(kartu, txtUsername, 6);
        tambah(kartu, UIStyle.buatLabel("Password"), UIStyle.JARAK);
        tambah(kartu, txtPassword, 6);

        lblPesan.setForeground(UIStyle.DANGER_TEXT);
        tambah(kartu, lblPesan, 10);
        tambah(kartu, btnLogin, 10);

        JLabel lblFooter = UIStyle.buatLabelRedup("PBOL Kelompok 5 - CLOUDWASH");
        lblFooter.setHorizontalAlignment(SwingConstants.CENTER);
        tambah(kartu, lblFooter, UIStyle.JARAK + 4);
        return kartu;
    }

    /** Tiga potongan warna pastel sebagai identitas visual CloudWash. */
    private JComponent buatAksenPastel() {
        JPanel aksen = buatWadah(new GridLayout(1, 3, 6, 0));
        aksen.add(UIStyle.buatKartu(null, UIStyle.PRIMARY));
        aksen.add(UIStyle.buatKartu(null, UIStyle.LAVENDER));
        aksen.add(UIStyle.buatKartu(null, UIStyle.MINT));
        aksen.setPreferredSize(new Dimension(LEBAR_KARTU, 8));
        return aksen;
    }

    private static JPanel buatWadah(LayoutManager layout) {
        JPanel wadah = new JPanel(layout);
        wadah.setOpaque(false);
        return wadah;
    }

    /** Menambah komponen selebar kartu dengan jarak vertikal di atasnya. */
    private static void tambah(JPanel kartu, JComponent komponen, int jarakAtas) {
        if (jarakAtas > 0) {
            JComponent jarak = (JComponent) Box.createVerticalStrut(jarakAtas);
            jarak.setAlignmentX(LEFT_ALIGNMENT);
            kartu.add(jarak);
        }
        int tinggi = komponen.getPreferredSize().height;
        komponen.setAlignmentX(LEFT_ALIGNMENT);
        komponen.setPreferredSize(new Dimension(LEBAR_KARTU, tinggi));
        komponen.setMaximumSize(new Dimension(Integer.MAX_VALUE, tinggi));
        kartu.add(komponen);
    }

    // ===== Aksi =====

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        if (username.isEmpty()) {
            tampilkanPesan("Username wajib diisi", txtUsername);
            return;
        }
        if (txtPassword.getPassword().length == 0) {
            tampilkanPesan("Password wajib diisi", txtPassword);
            return;
        }
        if (penanganLogin == null) {
            lblPesan.setText(" ");
            JOptionPane.showMessageDialog(this, PESAN_BACKEND_BELUM_ADA,
                    "Login", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        char[] password = txtPassword.getPassword();
        try {
            penanganLogin.login(username, password);
            dispose();
        } catch (ValidasiException exception) {
            tampilkanPesan(exception.getMessage(), txtPassword);
        } catch (SQLException | RuntimeException exception) {
            lblPesan.setText(" ");
            JOptionPane.showMessageDialog(this,
                    "Gagal terhubung ke server: " + exception.getMessage(),
                    "Login", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(password, '\0');
            txtPassword.setText("");
        }
    }

    private void tampilkanPesan(String pesan, JComponent fokus) {
        lblPesan.setText(pesan);
        fokus.requestFocusInWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}

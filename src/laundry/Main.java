package laundry;

import java.sql.SQLException;

import javax.swing.SwingUtilities;

import laundry.config.DatabaseConnection;
import laundry.dao.UserDao;
import laundry.dao.PelangganDao;
import laundry.dao.LayananDao;
import laundry.dao.KategoriLayananDao;
import laundry.dao.ParfumDao;
import laundry.dao.PesananDao;
import laundry.dao.StatusDao;
import laundry.dao.LaporanDao;
import laundry.exception.ValidasiException;
import laundry.model.User;
import laundry.service.AuthService;
import laundry.service.PelangganService;
import laundry.service.LayananService;
import laundry.service.KategoriLayananService;
import laundry.service.ParfumService;
import laundry.service.PesananService;
import laundry.service.StatusService;
import laundry.service.LaporanService;
import laundry.view.LoginFrame;
import laundry.view.MainFrame;
import laundry.view.panel.DashboardPanel;
import laundry.view.panel.KategoriLayananPanel;
import laundry.view.panel.ParfumPanel;
import laundry.view.panel.PelangganPanel;
import laundry.view.panel.LayananPanel;
import laundry.view.panel.PesananPanel;
import laundry.view.panel.StatusPembayaranPanel;
import laundry.view.panel.LaporanPanel;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::tampilkanLogin);
    }

    private static void tampilkanLogin() {
        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setPenanganLogin(
                (username, password) -> bukaJendelaUtama(masuk(username, password)));
        loginFrame.setVisible(true);
    }

    private static User masuk(String username, char[] password)
            throws SQLException, ValidasiException {
        // Sesuaikan baris ini jika constructor login berbeda.
        AuthService authService =
                new AuthService(new UserDao(DatabaseConnection.getConnection()));
        return authService.login(username, password);
    }

    // SQLException diteruskan ke LoginFrame, yang menampilkan pesan galat.
    private static void bukaJendelaUtama(User user) throws SQLException {
        MainFrame mainFrame =
                new MainFrame(user.getNama(), String.valueOf(user.getRole()));
        try {
            pasangSemuaHalaman(mainFrame, user.getId());
        } catch (SQLException exception) {
            mainFrame.dispose();
            throw exception;
        }
        mainFrame.setAksiKeluar(() -> {
            mainFrame.dispose();
            tampilkanLogin();
        });
        mainFrame.setVisible(true);
    }

    private static void pasangSemuaHalaman(MainFrame mainFrame, int currentUserId)
            throws SQLException {
        PelangganDao pelangganDao = new PelangganDao(DatabaseConnection.getConnection());
        LayananDao layananDao = new LayananDao(DatabaseConnection.getConnection());
        PesananDao pesananDao = new PesananDao(DatabaseConnection.getConnection());
        PelangganService pelangganService = new PelangganService(pelangganDao);
        LayananService layananService = new LayananService(layananDao);
        ParfumService parfumService = new ParfumService(
                new ParfumDao(DatabaseConnection.getConnection()));
        KategoriLayananService kategoriService = new KategoriLayananService(
                new KategoriLayananDao(DatabaseConnection.getConnection()));
        mainFrame.pasangHalaman(MainFrame.Halaman.DASHBOARD, new DashboardPanel());
        mainFrame.pasangHalaman(
                MainFrame.Halaman.KATEGORI_LAYANAN,
                new KategoriLayananPanel(kategoriService));
        mainFrame.pasangHalaman(
                MainFrame.Halaman.PARFUM, new ParfumPanel(parfumService));
        mainFrame.pasangHalaman(MainFrame.Halaman.PELANGGAN,
                new PelangganPanel(pelangganService, mainFrame.getRole()));
        mainFrame.pasangHalaman(MainFrame.Halaman.LAYANAN,
                new LayananPanel(layananService,
                        kategoriService));
        mainFrame.pasangHalaman(MainFrame.Halaman.PESANAN,
                new PesananPanel(new PesananService(pesananDao, pelangganDao, layananDao),
                        pelangganService, parfumService, layananService, currentUserId,
                        mainFrame.getNamaPengguna()));
        mainFrame.pasangHalaman(MainFrame.Halaman.STATUS_PEMBAYARAN,
                new StatusPembayaranPanel(new StatusService(
                        new StatusDao(DatabaseConnection.getConnection())),
                        new LaporanService(new LaporanDao())));
        LaporanService laporanService = new LaporanService(new LaporanDao());
        mainFrame.pasangHalaman(MainFrame.Halaman.LAPORAN,
                new LaporanPanel(laporanService, kategoriService));
        mainFrame.tampilkanHalaman(MainFrame.Halaman.DASHBOARD);
    }
}

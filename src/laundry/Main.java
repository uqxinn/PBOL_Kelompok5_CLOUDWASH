package laundry;

import java.sql.SQLException;

import javax.swing.SwingUtilities;

import laundry.config.DatabaseConnection;
import laundry.dao.UserDao;
import laundry.dao.PelangganDao;
import laundry.dao.LayananDao;
import laundry.dao.KategoriLayananDao;
import laundry.exception.ValidasiException;
import laundry.model.User;
import laundry.service.AuthService;
import laundry.service.PelangganService;
import laundry.service.LayananService;
import laundry.service.KategoriLayananService;
import laundry.view.LoginFrame;
import laundry.view.MainFrame;
import laundry.view.panel.DashboardPanel;
import laundry.view.panel.KategoriLayananPanel;
import laundry.view.panel.ParfumPanel;
import laundry.view.panel.PelangganPanel;
import laundry.view.panel.LayananPanel;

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

    private static void bukaJendelaUtama(User user) {
        MainFrame mainFrame =
                new MainFrame(user.getNama(), String.valueOf(user.getRole()));
        pasangSemuaHalaman(mainFrame);
        mainFrame.setAksiKeluar(() -> {
            mainFrame.dispose();
            tampilkanLogin();
        });
        mainFrame.setVisible(true);
    }

    private static void pasangSemuaHalaman(MainFrame mainFrame) {
        mainFrame.pasangHalaman(MainFrame.Halaman.DASHBOARD, new DashboardPanel());
        mainFrame.pasangHalaman(
                MainFrame.Halaman.KATEGORI_LAYANAN, new KategoriLayananPanel());
        mainFrame.pasangHalaman(MainFrame.Halaman.PARFUM, new ParfumPanel());
        mainFrame.pasangHalaman(MainFrame.Halaman.PELANGGAN,
                new PelangganPanel(new PelangganService(
                        new PelangganDao(DatabaseConnection.getConnection())), mainFrame.getRole()));
        mainFrame.pasangHalaman(MainFrame.Halaman.LAYANAN,
                new LayananPanel(new LayananService(
                        new LayananDao(DatabaseConnection.getConnection())),
                        new KategoriLayananService(new KategoriLayananDao(
                                DatabaseConnection.getConnection()))));
    }
}

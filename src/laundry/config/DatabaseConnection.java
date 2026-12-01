package laundry.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Menyediakan satu koneksi bersama ke PostgreSQL.
 * Kelas ini tidak menampilkan dialog apa pun; kesalahan dilempar
 * sebagai SQLException agar ditangani oleh service/view.
 * DAO TIDAK boleh menutup koneksi ini; tutup lewat closeConnection()
 * saat aplikasi keluar.
 */
public final class DatabaseConnection {

    private static final String CONFIG_FILE = "db.properties";

    private static Connection connection;

    private DatabaseConnection() {
    }

    public static synchronized Connection getConnection()
            throws SQLException {
        if (connection == null || connection.isClosed()) {
            Properties properties = muatKonfigurasi();
            connection = DriverManager.getConnection(
                    properties.getProperty("db.url"),
                    properties.getProperty("db.username"),
                    properties.getProperty("db.password"));
        }
        return connection;
    }

    public static synchronized void closeConnection() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
        connection = null;
    }

    private static Properties muatKonfigurasi() throws SQLException {
        Properties properties = new Properties();
        try (FileInputStream file = new FileInputStream(CONFIG_FILE)) {
            properties.load(file);
        } catch (IOException exception) {
            throw new SQLException("File " + CONFIG_FILE
                    + " tidak ditemukan. Salin dari db.properties.example",
                    exception);
        }
        if (properties.getProperty("db.url") == null) {
            throw new SQLException("db.url belum diisi di " + CONFIG_FILE);
        }
        return properties;
    }
}

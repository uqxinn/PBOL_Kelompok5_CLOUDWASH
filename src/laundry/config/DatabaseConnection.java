package laundry.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class DatabaseConnection {

    private static final String CONFIG_FILE = "db.properties";

    private static Connection connection;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {

                Properties properties = new Properties();

                try (FileInputStream file =
                        new FileInputStream(CONFIG_FILE)) {
                    properties.load(file);
                }

                String driver = properties.getProperty("db.driver");
                String url = properties.getProperty("db.url");
                String username = properties.getProperty("db.username");
                String password = properties.getProperty("db.password");

                Class.forName(driver);

                connection = DriverManager.getConnection(
                        url, username, password
                );
            }

        } catch (IOException | ClassNotFoundException | SQLException e) {
            throw new RuntimeException(
                    "Gagal menghubungkan ke database CLOUDWASH: "
                    + e.getMessage(), e
            );
        }

        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                connection = null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Gagal menutup koneksi database: " + e.getMessage(), e
            );
        }
    }
}
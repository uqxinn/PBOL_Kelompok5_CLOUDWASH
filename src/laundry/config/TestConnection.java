package laundry.config;

import java.sql.Connection;
import java.sql.SQLException;

public class TestConnection {

    public static void main(String[] args) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            System.out.println("Koneksi database berhasil!");
            System.out.println("Database: " + conn.getCatalog());
            DatabaseConnection.closeConnection();
        } catch (SQLException exception) {
            System.out.println("Koneksi database gagal!");
            exception.printStackTrace();
        }
    }
}

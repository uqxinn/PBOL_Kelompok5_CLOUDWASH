package laundry.config;

import java.sql.Connection;

public class TestConnection {

    public static void main(String[] args) {
        try {
            Connection conn = DatabaseConnection.getConnection();

            System.out.println("Koneksi database berhasil!");
            System.out.println("Database: " + conn.getCatalog());

            DatabaseConnection.closeConnection();

        } catch (Exception e) {
            System.out.println("Koneksi database gagal!");
            e.printStackTrace();
        }
    }
}

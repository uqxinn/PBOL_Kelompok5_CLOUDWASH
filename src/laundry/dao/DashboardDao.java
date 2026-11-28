
package laundry.dao;

import laundry.config.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class DashboardDao {

    // Menghitung pesanan masuk pada tanggal tertentu
    // Pesanan yang dibatalkan tidak ikut dihitung.
    public int hitungPesananHariIni(LocalDate tanggal)
            throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM pesanan
            WHERE DATE(tgl_masuk) = ?
            AND status <> 'BATAL'
            """;

        try (PreparedStatement ps =
                     DatabaseConnection.getConnection()
                             .prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(tanggal));

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // Menghitung pesanan yang masih dalam antrean
    public int hitungAntrean() throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM pesanan
            WHERE status IN ('DITERIMA', 'DIPROSES')
            """;

        try (PreparedStatement ps =
                     DatabaseConnection.getConnection()
                             .prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // Menghitung pesanan yang siap diambil
    public int hitungPesananSiapDiambil()
            throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM pesanan
            WHERE status = 'SELESAI'
            """;

        try (PreparedStatement ps =
                     DatabaseConnection.getConnection()
                             .prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // Menghitung pendapatan berdasarkan tanggal pembayaran
    public BigDecimal hitungPendapatanHariIni(LocalDate tanggal)
            throws SQLException {

        String sql = """
            SELECT COALESCE(SUM(total), 0)
            FROM pesanan
            WHERE status_bayar = 'LUNAS'
            AND DATE(tgl_bayar) = ?
            """;

        try (PreparedStatement ps =
                     DatabaseConnection.getConnection()
                             .prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(tanggal));

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1)
                        : BigDecimal.ZERO;
            }
        }
    }
}

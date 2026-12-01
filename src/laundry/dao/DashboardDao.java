
package laundry.dao;

import laundry.config.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DashboardDao {

    public List<Map<String, Object>> ambilPesananTerbaru() throws SQLException {
        String namaDatabase = DatabaseConnection.getConnection()
                .getMetaData().getDatabaseProductName();
        String ekspresiLayanan = "MySQL".equalsIgnoreCase(namaDatabase)
                ? "GROUP_CONCAT(l.nama ORDER BY l.nama SEPARATOR ', ')"
                : "STRING_AGG(l.nama, ', ' ORDER BY l.nama)";
        String sql = """
            SELECT p.kode_nota, pl.nama AS nama_pelanggan,
                   COALESCE(%s, '-') AS daftar_layanan,
                   p.status, p.total
            FROM pesanan p
            JOIN pelanggan pl ON pl.id = p.pelanggan_id
            LEFT JOIN detail_pesanan dp ON dp.pesanan_id = p.id
            LEFT JOIN layanan l ON l.id = dp.layanan_id
            GROUP BY p.id, pl.nama
            ORDER BY p.tgl_masuk DESC, p.id DESC
            LIMIT 10
            """.formatted(ekspresiLayanan);
        List<Map<String, Object>> hasil = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> baris = new LinkedHashMap<>();
                baris.put("kode_nota", rs.getString("kode_nota"));
                baris.put("nama_pelanggan", rs.getString("nama_pelanggan"));
                baris.put("daftar_layanan", rs.getString("daftar_layanan"));
                baris.put("status", rs.getString("status"));
                baris.put("total", rs.getBigDecimal("total"));
                hasil.add(baris);
            }
        }
        return hasil;
    }

    // Menghitung pesanan masuk pada tanggal tertentu
    // Pesanan yang dibatalkan tidak ikut dihitung.
    public int hitungPesananHariIni(LocalDate tanggal)
            throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM pesanan
            WHERE tgl_masuk = ?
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
            AND tgl_bayar = ?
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

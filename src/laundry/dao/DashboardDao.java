package laundry.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import laundry.config.DatabaseConnection;

public class DashboardDao {

    private static final String SQL_PESANAN_MASUK =
            "SELECT COUNT(*) FROM pesanan"
            + " WHERE tgl_masuk = ? AND status <> 'BATAL'";

    private static final String SQL_ANTREAN =
            "SELECT COUNT(*) FROM pesanan"
            + " WHERE status IN ('DITERIMA', 'DIPROSES')";

    private static final String SQL_SIAP_DIAMBIL =
            "SELECT COUNT(*) FROM pesanan"
            + " WHERE status = 'SELESAI'";

    private static final String SQL_PENDAPATAN =
            "SELECT COALESCE(SUM(total), 0) FROM pesanan"
            + " WHERE status_bayar = 'LUNAS' AND tgl_bayar = ?";

    private final Connection connection;

    /** Memakai koneksi bersama dari DatabaseConnection. */
    public DashboardDao() {
        this(null);
    }

    /** Memungkinkan penggunaan koneksi khusus untuk pengujian. */
    public DashboardDao(Connection connection) {
        this.connection = connection;
    }

    /** 10 pesanan terbaru beserta daftar layanannya. */
    public List<Map<String, Object>> ambilPesananTerbaru() throws SQLException {
        Connection conn = koneksi();
        String namaDatabase = conn.getMetaData().getDatabaseProductName();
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
        try (PreparedStatement ps = conn.prepareStatement(sql);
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

    /** Pesanan masuk pada tanggal tertentu, tidak termasuk BATAL. */
    public int hitungPesananHariIni(LocalDate tanggal)
            throws SQLException {
        return ambilAngka(SQL_PESANAN_MASUK, tanggal).intValue();
    }

    public int hitungPesananHariIni() throws SQLException {
        return hitungPesananHariIni(LocalDate.now());
    }

    /** Antrean pengerjaan: status DITERIMA dan DIPROSES. */
    public int hitungAntrean() throws SQLException {
        return ambilAngka(SQL_ANTREAN, null).intValue();
    }

    /** Laundry siap diambil: status SELESAI. */
    public int hitungPesananSiapDiambil() throws SQLException {
        return ambilAngka(SQL_SIAP_DIAMBIL, null).intValue();
    }

    /** Pendapatan transaksi LUNAS berdasarkan tgl_bayar. */
    public BigDecimal hitungPendapatanHariIni(LocalDate tanggal)
            throws SQLException {
        return ambilAngka(SQL_PENDAPATAN, tanggal);
    }

    public BigDecimal hitungPendapatanHariIni() throws SQLException {
        return hitungPendapatanHariIni(LocalDate.now());
    }

    private BigDecimal ambilAngka(String sql, LocalDate tanggal)
            throws SQLException {
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            if (tanggal != null) {
                ps.setDate(1, Date.valueOf(tanggal));
            }

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        }
    }

    private Connection koneksi() throws SQLException {
        return connection != null
                ? connection
                : DatabaseConnection.getConnection();
    }
}


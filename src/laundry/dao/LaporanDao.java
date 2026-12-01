package laundry.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import laundry.config.DatabaseConnection;

public class LaporanDao {

    private static final Set<String> STATUS_VALID = Set.of(
            "DITERIMA", "DIPROSES", "SELESAI", "DIAMBIL", "BATAL");

    // Daftar layanan digabung lewat subquery, filter kategori lewat
    // EXISTS, sehingga satu nota selalu tepat satu baris.
    private static final String SQL_RIWAYAT = """
            SELECT p.id, p.kode_nota, p.tgl_masuk, p.tgl_estimasi,
                   p.status, p.status_bayar, p.subtotal, p.diskon, p.total,
                   pl.nama AS nama_pelanggan, u.nama AS nama_petugas,
                   (SELECT STRING_AGG(l.nama, ', ' ORDER BY l.nama)
                      FROM detail_pesanan dp
                      JOIN layanan l ON l.id = dp.layanan_id
                     WHERE dp.pesanan_id = p.id) AS daftar_layanan
            FROM pesanan p
            JOIN pelanggan pl ON pl.id = p.pelanggan_id
            JOIN users u ON u.id = p.user_id
            WHERE 1 = 1
            """;
    private static final String SQL_FILTER_KATEGORI = """
             AND EXISTS (SELECT 1 FROM detail_pesanan dp2
                         JOIN layanan l2 ON l2.id = dp2.layanan_id
                         WHERE dp2.pesanan_id = p.id
                           AND l2.kategori_id = ?)
            """;
    private static final String SQL_BELUM_DIAMBIL = """
            SELECT p.id, p.kode_nota, p.tgl_masuk, p.tgl_estimasi,
                   pl.nama AS nama_pelanggan, pl.no_hp,
                   p.status_bayar, p.total
            FROM pesanan p
            JOIN pelanggan pl ON pl.id = p.pelanggan_id
            WHERE p.status = 'SELESAI'
            ORDER BY p.tgl_estimasi, p.id
            """;
    private static final String SQL_PENDAPATAN_HARIAN = """
            SELECT tgl_bayar, COUNT(*)::int AS jumlah_transaksi,
                   SUM(total) AS total_pendapatan
            FROM pesanan
            WHERE status_bayar = 'LUNAS'
              AND tgl_bayar BETWEEN ? AND ?
            GROUP BY tgl_bayar
            ORDER BY tgl_bayar DESC
            """;

    private final Connection connection;

    /** Memakai koneksi bersama dari DatabaseConnection. */
    public LaporanDao() {
        this(null);
    }

    public LaporanDao(Connection connection) {
        this.connection = connection;
    }

    /**
     * Riwayat pesanan. Semua parameter boleh null (= tanpa filter).
     * Filter tanggal memakai tgl_masuk (inklusif).
     */
    public List<Map<String, Object>> ambilRiwayatPesanan(
            LocalDate tanggalMulai, LocalDate tanggalSelesai,
            String status, Integer kategoriId) throws SQLException {
        validasiRentang(tanggalMulai, tanggalSelesai);
        boolean pakaiStatus = status != null && !status.isBlank();
        if (pakaiStatus && !STATUS_VALID.contains(status)) {
            throw new IllegalArgumentException("Status tidak valid: " + status);
        }
        List<Object> parameter = new ArrayList<>();
        StringBuilder sql = new StringBuilder(SQL_RIWAYAT);
        tambahFilter(sql, parameter, " AND p.tgl_masuk >= ?", tanggalMulai);
        tambahFilter(sql, parameter, " AND p.tgl_masuk <= ?", tanggalSelesai);
        tambahFilter(sql, parameter, " AND p.status = ?",
                pakaiStatus ? status : null);
        tambahFilter(sql, parameter, SQL_FILTER_KATEGORI, kategoriId);
        sql.append(" ORDER BY p.tgl_masuk DESC, p.id DESC");
        return jalankanQuery(sql.toString(), parameter);
    }

    /** Laporan laundry SELESAI yang belum diambil. */
    public List<Map<String, Object>> ambilPesananBelumDiambil()
            throws SQLException {
        return jalankanQuery(SQL_BELUM_DIAMBIL, List.of());
    }

    /** Omzet harian transaksi LUNAS, dikelompokkan per tgl_bayar. */
    public List<Map<String, Object>> ambilPendapatanHarian(
            LocalDate tanggalMulai, LocalDate tanggalSelesai)
            throws SQLException {
        if (tanggalMulai == null || tanggalSelesai == null) {
            throw new IllegalArgumentException("Rentang tanggal wajib diisi");
        }
        validasiRentang(tanggalMulai, tanggalSelesai);
        return jalankanQuery(SQL_PENDAPATAN_HARIAN,
                List.of(tanggalMulai, tanggalSelesai));
    }

    private void validasiRentang(LocalDate mulai, LocalDate selesai) {
        if (mulai != null && selesai != null && mulai.isAfter(selesai)) {
            throw new IllegalArgumentException(
                    "Tanggal mulai tidak boleh setelah tanggal selesai");
        }
    }

    private void tambahFilter(StringBuilder sql, List<Object> parameter,
            String kondisi, Object nilai) {
        if (nilai != null) {
            sql.append(kondisi);
            parameter.add(nilai);
        }
    }

    private List<Map<String, Object>> jalankanQuery(String sql,
            List<Object> parameter) throws SQLException {
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            for (int i = 0; i < parameter.size(); i++) {
                isiParameter(ps, i + 1, parameter.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return petakanBaris(rs);
            }
        }
    }

    private void isiParameter(PreparedStatement ps, int indeks, Object nilai)
            throws SQLException {
        if (nilai instanceof LocalDate tanggal) {
            ps.setDate(indeks, Date.valueOf(tanggal));
        } else if (nilai instanceof Integer angka) {
            ps.setInt(indeks, angka);
        } else {
            ps.setString(indeks, nilai.toString());
        }
    }

    // Kunci map = nama kolom (snake_case), sama seperti versi sebelumnya.
    private List<Map<String, Object>> petakanBaris(ResultSet rs)
            throws SQLException {
        List<Map<String, Object>> hasil = new ArrayList<>();
        ResultSetMetaData meta = rs.getMetaData();
        while (rs.next()) {
            Map<String, Object> baris = new LinkedHashMap<>();
            for (int kolom = 1; kolom <= meta.getColumnCount(); kolom++) {
                baris.put(meta.getColumnLabel(kolom), rs.getObject(kolom));
            }
            hasil.add(baris);
        }
        return hasil;
    }

    private Connection koneksi() throws SQLException {
        return connection != null
                ? connection
                : DatabaseConnection.getConnection();
    }
}

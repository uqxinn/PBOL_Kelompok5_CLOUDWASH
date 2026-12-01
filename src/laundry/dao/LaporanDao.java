
package laundry.dao;

import laundry.config.DatabaseConnection;

import java.io.IOException;
import java.io.Writer;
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

public class LaporanDao {

    // STRING_AGG hanya ada di PostgreSQL, MySQL memakai GROUP_CONCAT.
    private static String ekspresiGabungLayanan() throws SQLException {
        String database = DatabaseConnection.getConnection()
                .getMetaData().getDatabaseProductName();
        return "MySQL".equalsIgnoreCase(database)
                ? "GROUP_CONCAT(DISTINCT l.nama SEPARATOR ', ')"
                : "STRING_AGG(DISTINCT l.nama, ', ')";
    }

    // Mengambil riwayat pesanan dengan filter tanggal,
    // status, dan kategori layanan.
    public List<Map<String, Object>> ambilRiwayatPesanan(
            LocalDate tanggalMulai,
            LocalDate tanggalSelesai,
            String status,
            Integer kategoriId
    ) throws SQLException {

        List<Map<String, Object>> hasil = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
            SELECT
                p.id,
                p.kode_nota,
                p.tgl_masuk,
                p.tgl_estimasi,
                p.status,
                p.status_bayar,
                p.subtotal,
                p.diskon,
                p.total,
                pl.nama AS nama_pelanggan,
                u.nama AS nama_petugas,
                (
                    SELECT %s
                    FROM detail_pesanan dp
                    JOIN layanan l ON l.id = dp.layanan_id
                    WHERE dp.pesanan_id = p.id
                ) AS daftar_layanan
            FROM pesanan p
            JOIN pelanggan pl ON pl.id = p.pelanggan_id
            JOIN users u ON u.id = p.user_id
            WHERE 1 = 1
            """.formatted(ekspresiGabungLayanan()));

        if (tanggalMulai != null) {
            sql.append(" AND p.tgl_masuk >= ?");
        }

        if (tanggalSelesai != null) {
            sql.append(" AND p.tgl_masuk <= ?");
        }

        if (status != null && !status.isBlank()) {
            sql.append(" AND p.status = ?");
        }

        if (kategoriId != null) {
            sql.append("""
                AND EXISTS (
                    SELECT 1
                    FROM detail_pesanan dp2
                    JOIN layanan l2 ON l2.id = dp2.layanan_id
                    WHERE dp2.pesanan_id = p.id
                    AND l2.kategori_id = ?
                )
                """);
        }

        sql.append(" ORDER BY p.tgl_masuk DESC, p.id DESC");

        // Koneksi dipakai bersama, jadi tidak ikut ditutup di sini.
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps =
                     conn.prepareStatement(sql.toString())) {

            int index = 1;

            if (tanggalMulai != null) {
                ps.setDate(index++, Date.valueOf(tanggalMulai));
            }

            if (tanggalSelesai != null) {
                ps.setDate(index++, Date.valueOf(tanggalSelesai));
            }

            if (status != null && !status.isBlank()) {
                ps.setString(index++, status);
            }

            if (kategoriId != null) {
                ps.setInt(index, kategoriId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> data =
                            new LinkedHashMap<>();

                    data.put("id", rs.getInt("id"));
                    data.put("kode_nota", rs.getString("kode_nota"));
                    data.put("tgl_masuk", rs.getDate("tgl_masuk"));
                    data.put("tgl_estimasi", rs.getDate("tgl_estimasi"));
                    data.put("status", rs.getString("status"));
                    data.put("status_bayar",
                            rs.getString("status_bayar"));
                    data.put("subtotal", rs.getBigDecimal("subtotal"));
                    data.put("diskon", rs.getBigDecimal("diskon"));
                    data.put("total", rs.getBigDecimal("total"));
                    data.put("nama_pelanggan",
                            rs.getString("nama_pelanggan"));
                    data.put("nama_petugas",
                            rs.getString("nama_petugas"));
                    data.put("daftar_layanan",
                            rs.getString("daftar_layanan"));

                    hasil.add(data);
                }
            }
        }

        return hasil;
    }

    // Mengambil pesanan yang selesai tetapi belum diambil.
    public List<Map<String, Object>> ambilPesananBelumDiambil()
            throws SQLException {

        List<Map<String, Object>> hasil = new ArrayList<>();

        String sql = """
            SELECT
                p.id,
                p.kode_nota,
                p.tgl_masuk,
                p.tgl_estimasi,
                pl.nama AS nama_pelanggan,
                pl.no_hp,
                p.total
            FROM pesanan p
            JOIN pelanggan pl ON pl.id = p.pelanggan_id
            WHERE p.status = 'SELESAI'
            ORDER BY p.tgl_estimasi ASC, p.id ASC
            """;

        // Koneksi dipakai bersama, jadi tidak ikut ditutup di sini.
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> data = new LinkedHashMap<>();

                data.put("id", rs.getInt("id"));
                data.put("kode_nota", rs.getString("kode_nota"));
                data.put("tgl_masuk", rs.getDate("tgl_masuk"));
                data.put("tgl_estimasi", rs.getDate("tgl_estimasi"));
                data.put("nama_pelanggan",
                        rs.getString("nama_pelanggan"));
                data.put("no_hp", rs.getString("no_hp"));
                data.put("total", rs.getBigDecimal("total"));

                hasil.add(data);
            }
        }

        return hasil;
    }

    // Mengambil laporan pendapatan harian.
    // Pendapatan dihitung berdasarkan tanggal pembayaran.
    public List<Map<String, Object>> ambilPendapatanHarian(
            LocalDate tanggalMulai,
            LocalDate tanggalSelesai
    ) throws SQLException {

        List<Map<String, Object>> hasil = new ArrayList<>();

        String sql = """
            SELECT
                tgl_bayar,
                COUNT(*) AS jumlah_transaksi,
                SUM(total) AS total_pendapatan
            FROM pesanan
            WHERE status_bayar = 'LUNAS'
            AND tgl_bayar BETWEEN ? AND ?
            GROUP BY tgl_bayar
            ORDER BY tgl_bayar DESC
            """;

        // Koneksi dipakai bersama, jadi tidak ikut ditutup di sini.
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(tanggalMulai));
            ps.setDate(2, Date.valueOf(tanggalSelesai));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> data = new LinkedHashMap<>();

                    data.put("tgl_bayar", rs.getDate("tgl_bayar"));
                    data.put("jumlah_transaksi",
                            rs.getInt("jumlah_transaksi"));
                    data.put("total_pendapatan",
                            rs.getBigDecimal("total_pendapatan"));

                    hasil.add(data);
                }
            }
        }

        return hasil;
    }

    // Mengekspor riwayat pesanan ke format CSV.
    public void eksporRiwayatCsv(
            List<Map<String, Object>> data,
            Writer writer
    ) throws IOException {

        writer.write(
            "Kode Nota,Tanggal Masuk,Pelanggan,Petugas,"
            + "Layanan,Status,Status Bayar,Subtotal,Diskon,Total\n"
        );

        for (Map<String, Object> baris : data) {
            tulisKolomCsv(writer, baris.get("kode_nota"));
            tulisKolomCsv(writer, baris.get("tgl_masuk"));
            tulisKolomCsv(writer, baris.get("nama_pelanggan"));
            tulisKolomCsv(writer, baris.get("nama_petugas"));
            tulisKolomCsv(writer, baris.get("daftar_layanan"));
            tulisKolomCsv(writer, baris.get("status"));
            tulisKolomCsv(writer, baris.get("status_bayar"));
            tulisKolomCsv(writer, baris.get("subtotal"));
            tulisKolomCsv(writer, baris.get("diskon"));
            tulisKolomCsv(writer, baris.get("total"), true);

            writer.write("\n");
        }

        writer.flush();
    }

    // Membantu mengamankan isi setiap kolom CSV.
    private void tulisKolomCsv(
            Writer writer,
            Object nilai
    ) throws IOException {
        tulisKolomCsv(writer, nilai, false);
    }

    private void tulisKolomCsv(
            Writer writer,
            Object nilai,
            boolean kolomTerakhir
    ) throws IOException {

        String teks = nilai == null ? "" : nilai.toString();

        writer.write("\"");
        writer.write(teks.replace("\"", "\"\""));
        writer.write("\"");

        if (!kolomTerakhir) {
            writer.write(",");
        }
    }
}

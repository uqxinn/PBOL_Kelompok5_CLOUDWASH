package laundry.dao;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import laundry.config.DatabaseConnection;

/**
 * Uji DashboardDao & LaporanDao terhadap database/uji_transaksi.sql.
 * Jalankan: schema.sql -> seed.sql -> uji_transaksi.sql -> kelas ini.
 */
public class TestDao {

    private static int gagal = 0;

    public static void main(String[] args) throws SQLException {
        LocalDate hariIni = LocalDate.now();
        try {
            ujiDashboard(new DashboardDao(), hariIni);
            ujiLaporan(new LaporanDao(), hariIni);
        } finally {
            DatabaseConnection.closeConnection();
        }
        System.out.println(gagal == 0
                ? "\nSemua pengujian DAO LULUS"
                : "\n" + gagal + " pengujian GAGAL");
    }

    private static void ujiDashboard(DashboardDao dao, LocalDate hariIni)
            throws SQLException {
        System.out.println("=== DASHBOARD ===");
        cek("Pesanan masuk hari ini", 2, dao.hitungPesananHariIni(hariIni));
        cek("Antrean", 2, dao.hitungAntrean());
        cek("Siap diambil", 2, dao.hitungPesananSiapDiambil());
        cek("Pendapatan hari ini", new BigDecimal("64000"),
                dao.hitungPendapatanHariIni(hariIni));
    }

    private static void ujiLaporan(LaporanDao dao, LocalDate hariIni)
            throws SQLException {
        System.out.println("=== LAPORAN ===");
        cek("Riwayat tanpa filter", 6,
                dao.ambilRiwayatPesanan(null, null, null, null).size());
        cek("Riwayat status SELESAI", 2,
                dao.ambilRiwayatPesanan(null, null, "SELESAI", null).size());
        cek("Riwayat masuk hari ini", 3, dao.ambilRiwayatPesanan(
                hariIni, hariIni, null, null).size());
        List<Map<String, Object>> belum = dao.ambilPesananBelumDiambil();
        cek("Belum diambil", 2, belum.size());
        cek("Belum diambil pertama", "UJI-003",
                belum.isEmpty() ? null : belum.get(0).get("kode_nota"));
        List<Map<String, Object>> omzet =
                dao.ambilPendapatanHarian(hariIni.minusDays(7), hariIni);
        cek("Omzet jumlah hari", 2, omzet.size());
        cek("Omzet hari ini", new BigDecimal("64000"),
                omzet.isEmpty() ? null : omzet.get(0).get("total_pendapatan"));
        cek("Riwayat kategori Setrika (tanpa dobel)", 1,
                dao.ambilRiwayatPesanan(null, null, null,
                        idKategori("Setrika")).size());
    }

    private static int idKategori(String nama) throws SQLException {
        String sql = "SELECT id FROM kategori_layanan WHERE nama = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql)) {
            ps.setString(1, nama);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    private static void cek(String nama, Object harapan, Object hasil) {
        boolean lulus = harapan instanceof BigDecimal angka
                && hasil instanceof BigDecimal nyata
                ? angka.compareTo(nyata) == 0
                : harapan.equals(hasil);
        if (!lulus) {
            gagal++;
        }
        System.out.printf("[%s] %s: harap %s, dapat %s%n",
                lulus ? "LULUS" : "GAGAL", nama, harapan, hasil);
    }
}

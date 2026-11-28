
package laundry.dao;

import java.time.LocalDate;

public class TestDao {

    public static void main(String[] args) {

        DashboardDao dashboard = new DashboardDao();
        LaporanDao laporan = new LaporanDao();

        LocalDate hariIni = LocalDate.now();

        try {
            System.out.println("=== TES DASHBOARD ===");

            System.out.println(
                "Pesanan hari ini: "
                + dashboard.hitungPesananHariIni(hariIni)
            );

            System.out.println(
                "Antrean: "
                + dashboard.hitungAntrean()
            );

            System.out.println(
                "Siap diambil: "
                + dashboard.hitungPesananSiapDiambil()
            );

            System.out.println(
                "Pendapatan hari ini: "
                + dashboard.hitungPendapatanHariIni(hariIni)
            );

            System.out.println("\n=== TES LAPORAN ===");

            System.out.println(
                "Riwayat pesanan: "
                + laporan.ambilRiwayatPesanan(
                    null, null, null, null
                ).size()
            );

            System.out.println(
                "Pesanan belum diambil: "
                + laporan.ambilPesananBelumDiambil().size()
            );

            System.out.println(
                "Pendapatan harian: "
                + laporan.ambilPendapatanHarian(
                    hariIni.minusDays(30), hariIni
                ).size()
            );

            System.out.println("\nSemua pengujian DAO berhasil!");

        } catch (Exception e) {
            System.out.println("Pengujian DAO gagal!");
            e.printStackTrace();
        }
    }
}

package laundry.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import laundry.dao.DashboardDao;
import laundry.dao.LaporanDao;
import laundry.model.RingkasanDashboard;

public class DashboardService {

    private static final int BATAS_PESANAN_TERBARU = 5;

    private final DashboardDao dashboardDao;
    private final LaporanDao laporanDao;

    public DashboardService(DashboardDao dashboardDao, LaporanDao laporanDao) {
        this.dashboardDao = dashboardDao;
        this.laporanDao = laporanDao;
    }

    public RingkasanDashboard ambilRingkasan() throws SQLException {
        LocalDate hariIni = LocalDate.now();
        return new RingkasanDashboard(
                dashboardDao.hitungPesananHariIni(hariIni),
                dashboardDao.hitungAntrean(),
                dashboardDao.hitungPesananSiapDiambil(),
                dashboardDao.hitungPendapatanHariIni(hariIni));
    }

    public List<Map<String, Object>> ambilPesananTerbaru() throws SQLException {
        List<Map<String, Object>> riwayat =
                laporanDao.ambilRiwayatPesanan(null, null, null, null);
        return List.copyOf(riwayat.subList(
                0, Math.min(BATAS_PESANAN_TERBARU, riwayat.size())));
    }
}

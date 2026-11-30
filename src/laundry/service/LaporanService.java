package laundry.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import laundry.dao.LaporanDao;
import laundry.exception.ValidasiException;
import laundry.model.StatusPesanan;

public class LaporanService {

    private final LaporanDao laporanDao;

    public LaporanService(LaporanDao laporanDao) {
        this.laporanDao = laporanDao;
    }

    public List<Map<String, Object>> cariRiwayat(LocalDate tanggalMulai,
            LocalDate tanggalSelesai, StatusPesanan status, Integer kategoriId)
            throws SQLException, ValidasiException {
        validasiRentang(tanggalMulai, tanggalSelesai);
        String namaStatus = status == null ? null : status.name();
        return laporanDao.ambilRiwayatPesanan(
                tanggalMulai, tanggalSelesai, namaStatus, kategoriId);
    }

    public List<Map<String, Object>> ambilBelumDiambil() throws SQLException {
        return laporanDao.ambilPesananBelumDiambil();
    }

    public List<Map<String, Object>> ambilOmzet(LocalDate dari, LocalDate sampai)
            throws SQLException, ValidasiException {
        if (dari == null || sampai == null) {
            throw new ValidasiException("Tanggal awal dan akhir wajib diisi.");
        }
        validasiRentang(dari, sampai);
        return laporanDao.ambilPendapatanHarian(dari, sampai);
    }

    private void validasiRentang(LocalDate mulai, LocalDate selesai)
            throws ValidasiException {
        if (mulai != null && selesai != null && mulai.isAfter(selesai)) {
            throw new ValidasiException(
                    "Tanggal awal tidak boleh setelah tanggal akhir.");
        }
    }
}

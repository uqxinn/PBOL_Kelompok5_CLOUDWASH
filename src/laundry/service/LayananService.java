package laundry.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import laundry.dao.LayananDao;
import laundry.exception.ValidasiException;
import laundry.model.Layanan;

public class LayananService {

    private static final BigDecimal HARGA_MINIMUM = BigDecimal.ZERO;
    private static final int DURASI_MINIMUM_HARI = 1;
    private final LayananDao layananDao;

    public LayananService(LayananDao layananDao) {
        this.layananDao = layananDao;
    }

    public void tambah(Layanan layanan) throws SQLException, ValidasiException {
        validasi(layanan);
        layananDao.tambah(layanan);
    }

    public void ubah(Layanan layanan) throws SQLException, ValidasiException {
        validasi(layanan);
        if (layanan.isBaru()) {
            throw new ValidasiException("ID layanan untuk diubah tidak valid");
        }
        layananDao.ubah(layanan);
    }

    public void hapus(int id) throws SQLException, ValidasiException {
        if (id <= 0) {
            throw new ValidasiException("ID layanan tidak valid");
        }
        layananDao.hapus(id);
    }

    public Layanan cariBerdasarkanId(int id) throws SQLException {
        return layananDao.cariBerdasarkanId(id);
    }

    public List<Layanan> ambilSemua() throws SQLException {
        return layananDao.ambilSemua();
    }

    public List<Layanan> cari(String kataKunci) throws SQLException {
        return layananDao.cari(kataKunci == null ? "" : kataKunci.trim());
    }

    public List<Layanan> cari(String kataKunci, int kategoriId) throws SQLException {
        return layananDao.cari(kataKunci == null ? "" : kataKunci.trim(), kategoriId);
    }

    private void validasi(Layanan layanan) throws ValidasiException {
        if (layanan == null) {
            throw new ValidasiException("Data layanan wajib diisi");
        }
        if (layanan.getKategoriId() <= 0) {
            throw new ValidasiException("Kategori layanan wajib dipilih");
        }
        if (kosong(layanan.getNama())) {
            throw new ValidasiException("Nama layanan wajib diisi");
        }
        if (!"KG".equals(layanan.getSatuan()) && !"PCS".equals(layanan.getSatuan())) {
            throw new ValidasiException("Satuan hanya boleh KG atau PCS");
        }
        if (layanan.getHarga() == null || layanan.getHarga().compareTo(HARGA_MINIMUM) <= 0) {
            throw new ValidasiException("Harga layanan harus lebih besar dari nol");
        }
        if (layanan.getDurasiHari() < DURASI_MINIMUM_HARI) {
            throw new ValidasiException("Durasi layanan harus lebih besar dari nol");
        }
    }

    private boolean kosong(String nilai) {
        return nilai == null || nilai.trim().isEmpty();
    }
}

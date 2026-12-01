package laundry.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Collections;

import laundry.dao.PelangganDao;
import laundry.exception.ValidasiException;
import laundry.model.Pelanggan;

public class PelangganService {

    private static final int MINIMUM_PANJANG_NO_HP = 5;
    private final PelangganDao pelangganDao;

    public PelangganService(PelangganDao pelangganDao) {
        this.pelangganDao = pelangganDao;
    }

    public void tambah(Pelanggan pelanggan) throws SQLException, ValidasiException {
        validasi(pelanggan);
        pelangganDao.tambah(pelanggan);
    }

    public void ubah(Pelanggan pelanggan) throws SQLException, ValidasiException {
        validasi(pelanggan);
        if (pelanggan.isBaru()) {
            throw new ValidasiException("ID pelanggan untuk diubah tidak valid");
        }
        pelangganDao.ubah(pelanggan);
    }

    public void hapus(int id) throws SQLException, ValidasiException {
        if (id <= 0) {
            throw new ValidasiException("ID pelanggan tidak valid");
        }
        pelangganDao.hapus(id);
    }

    public Pelanggan cariBerdasarkanId(int id) throws SQLException {
        return pelangganDao.cariBerdasarkanId(id);
    }

    public List<Pelanggan> ambilSemua() throws SQLException {
        return pelangganDao.ambilSemua();
    }

    public List<Pelanggan> cari(String kataKunci) throws SQLException {
        String teks = kataKunci == null ? "" : kataKunci.trim();
        if (teks.matches("\\d+")) {
            try {
                Pelanggan pelanggan = pelangganDao.cariBerdasarkanId(Integer.parseInt(teks));
                if (pelanggan != null) {
                    return Collections.singletonList(pelanggan);
                }
            } catch (NumberFormatException exception) {
                // Nomor yang terlalu panjang tetap dicari sebagai teks, misalnya nomor HP.
            }
        }
        return pelangganDao.cari(teks);
    }

    private void validasi(Pelanggan pelanggan) throws ValidasiException {
        if (pelanggan == null) {
            throw new ValidasiException("Data pelanggan wajib diisi");
        }
        if (kosong(pelanggan.getNama())) {
            throw new ValidasiException("Nama pelanggan wajib diisi");
        }
        if (kosong(pelanggan.getNoHp())
                || pelanggan.getNoHp().trim().length() < MINIMUM_PANJANG_NO_HP) {
            throw new ValidasiException("Nomor HP tidak valid");
        }
    }

    private boolean kosong(String nilai) {
        return nilai == null || nilai.trim().isEmpty();
    }
}

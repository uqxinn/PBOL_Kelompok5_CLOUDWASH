package laundry.service;

import java.sql.SQLException;
import java.util.List;

import laundry.dao.CrudDao;
import laundry.exception.ValidasiException;
import laundry.model.DataReferensi;

public abstract class ReferensiService<T extends DataReferensi> {

    private static final int PANJANG_NAMA_MAKSIMUM = 100;

    private final CrudDao<T> dao;
    private final String labelData;

    protected ReferensiService(CrudDao<T> dao, String labelData) {
        this.dao = dao;
        this.labelData = labelData;
    }

    public void tambah(T data) throws SQLException, ValidasiException {
        validasi(data);
        dao.tambah(data);
    }

    public void ubah(T data) throws SQLException, ValidasiException {
        validasi(data);
        validasiId(data.getId());
        dao.ubah(data);
    }

    public void hapus(int id) throws SQLException, ValidasiException {
        validasiId(id);
        dao.hapus(id);
    }

    public T cariBerdasarkanId(int id) throws SQLException {
        return dao.cariBerdasarkanId(id);
    }

    public List<T> ambilSemua() throws SQLException {
        return dao.ambilSemua();
    }

    public List<T> cari(String kataKunci) throws SQLException {
        return dao.cari(bersihkan(kataKunci));
    }

    private void validasi(T data) throws ValidasiException {
        if (data == null) {
            throw new ValidasiException("Data " + labelData + " wajib diisi.");
        }
        data.setNama(bersihkan(data.getNama()));
        data.setKeterangan(bersihkan(data.getKeterangan()));
        if (data.getNama().isEmpty()) {
            throw new ValidasiException("Nama " + labelData + " wajib diisi.");
        }
        if (data.getNama().length() > PANJANG_NAMA_MAKSIMUM) {
            throw new ValidasiException("Nama " + labelData + " maksimal "
                    + PANJANG_NAMA_MAKSIMUM + " karakter.");
        }
    }

    private void validasiId(int id) throws ValidasiException {
        if (id <= 0) {
            throw new ValidasiException("Pilih " + labelData + " yang valid.");
        }
    }

    private static String bersihkan(String teks) {
        return teks == null ? "" : teks.trim();
    }
}

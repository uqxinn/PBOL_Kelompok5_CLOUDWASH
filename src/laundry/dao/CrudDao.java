package laundry.dao;

import java.sql.SQLException;
import java.util.List;

import laundry.model.BaseEntity;

/**
 * Kontrak operasi database untuk setiap data master.
 *
 * @param <T> jenis entitas yang dikelola
 */
public interface CrudDao<T extends BaseEntity> {

    void tambah(T data) throws SQLException;

    void ubah(T data) throws SQLException;

    void hapus(int id) throws SQLException;

    /** Mengembalikan null jika data tidak ditemukan. */
    T cariBerdasarkanId(int id) throws SQLException;

    List<T> ambilSemua() throws SQLException;

    List<T> cari(String kataKunci) throws SQLException;
}
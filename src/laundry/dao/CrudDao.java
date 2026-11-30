package laundry.dao;

import java.sql.SQLException;
import java.util.List;

import laundry.model.BaseEntity;
import laundry.exception.ValidasiException;

public interface CrudDao<T extends BaseEntity> {

    void tambah(T data) throws SQLException, ValidasiException;

    void ubah(T data) throws SQLException, ValidasiException;

    void hapus(int id) throws SQLException, ValidasiException;

    T cariBerdasarkanId(int id) throws SQLException;

    List<T> ambilSemua() throws SQLException;

    List<T> cari(String kataKunci) throws SQLException;
}

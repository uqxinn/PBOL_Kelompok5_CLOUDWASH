package laundry.dao;

import java.sql.SQLException;
import java.util.List;

import laundry.model.BaseEntity;

public interface CrudDao<T extends BaseEntity> {

    void tambah(T data) throws SQLException;

    void ubah(T data) throws SQLException;

    void hapus(int id) throws SQLException;

    T cariBerdasarkanId(int id) throws SQLException;

    List<T> ambilSemua() throws SQLException;

    List<T> cari(String kataKunci) throws SQLException;
}
package laundry.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import laundry.exception.ValidasiException;
import laundry.model.DataReferensi;

public abstract class ReferensiDao<T extends DataReferensi> implements CrudDao<T> {

    // SQLState PostgreSQL: 23505 = unique_violation, 23503 = foreign_key_violation.
    private static final String KODE_DATA_GANDA = "23505";
    private static final String KODE_DATA_MASIH_DIPAKAI = "23503";

    private final Connection connection;
    private final String namaTabel;

    protected ReferensiDao(Connection connection, String namaTabel) {
        this.connection = connection;
        this.namaTabel = namaTabel;
    }

    protected abstract T buatEntitas(int id, String nama, String keterangan);

    @Override
    public void tambah(T data) throws SQLException, ValidasiException {
        String sql = "INSERT INTO " + namaTabel + " (nama, keterangan) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(statement, data);
            statement.executeUpdate();
            isiIdBaru(statement, data);
        } catch (SQLException exception) {
            lemparKesalahan(exception);
        }
    }

    @Override
    public void ubah(T data) throws SQLException, ValidasiException {
        String sql = "UPDATE " + namaTabel + " SET nama = ?, keterangan = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            isiParameter(statement, data);
            statement.setInt(3, data.getId());
            pastikanAdaYangBerubah(statement.executeUpdate());
        } catch (SQLException exception) {
            lemparKesalahan(exception);
        }
    }

    @Override
    public void hapus(int id) throws SQLException, ValidasiException {
        String sql = "DELETE FROM " + namaTabel + " WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            pastikanAdaYangBerubah(statement.executeUpdate());
        } catch (SQLException exception) {
            lemparKesalahan(exception);
        }
    }

    @Override
    public T cariBerdasarkanId(int id) throws SQLException {
        String sql = buatSelect() + " WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet hasil = statement.executeQuery()) {
                return hasil.next() ? bacaEntitas(hasil) : null;
            }
        }
    }

    @Override
    public List<T> ambilSemua() throws SQLException {
        return cari("");
    }

    @Override
    public List<T> cari(String kataKunci) throws SQLException {
        String sql = buatSelect() + " WHERE nama ILIKE ? ORDER BY nama";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + kataKunci + "%");
            try (ResultSet hasil = statement.executeQuery()) {
                return bacaDaftar(hasil);
            }
        }
    }

    private String buatSelect() {
        return "SELECT id, nama, keterangan FROM " + namaTabel;
    }

    private void isiParameter(PreparedStatement statement, T data) throws SQLException {
        statement.setString(1, data.getNama());
        statement.setString(2, data.getKeterangan());
    }

    private void isiIdBaru(PreparedStatement statement, T data) throws SQLException {
        try (ResultSet kunci = statement.getGeneratedKeys()) {
            if (kunci.next()) {
                data.setId(kunci.getInt(1));
            }
        }
    }

    private List<T> bacaDaftar(ResultSet hasil) throws SQLException {
        List<T> daftar = new ArrayList<>();
        while (hasil.next()) {
            daftar.add(bacaEntitas(hasil));
        }
        return daftar;
    }

    private T bacaEntitas(ResultSet hasil) throws SQLException {
        return buatEntitas(hasil.getInt("id"), hasil.getString("nama"),
                hasil.getString("keterangan"));
    }

    private void pastikanAdaYangBerubah(int jumlahBaris) throws ValidasiException {
        if (jumlahBaris == 0) {
            throw new ValidasiException("Data tidak ditemukan.");
        }
    }

    private void lemparKesalahan(SQLException exception)
            throws SQLException, ValidasiException {
        if (KODE_DATA_GANDA.equals(exception.getSQLState())) {
            throw new ValidasiException("Nama sudah terdaftar.", exception);
        }
        if (KODE_DATA_MASIH_DIPAKAI.equals(exception.getSQLState())) {
            throw new ValidasiException(
                    "Data sedang dipakai, tidak bisa dihapus.", exception);
        }
        throw exception;
    }
}

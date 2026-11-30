package laundry.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import laundry.exception.ValidasiException;
import laundry.model.Pelanggan;

public class PelangganDao implements CrudDao<Pelanggan> {

    private static final String SELECT_COLUMNS = "id, nama, no_hp, alamat, is_member";
    private final Connection connection;

    public PelangganDao(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void tambah(Pelanggan pelanggan) throws SQLException, ValidasiException {
        String sql = "INSERT INTO pelanggan (nama, no_hp, alamat, is_member) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            isiParameter(statement, pelanggan);
            statement.executeUpdate();
        } catch (SQLException exception) {
            lemparKesalahan(exception);
        }
    }

    @Override
    public void ubah(Pelanggan pelanggan) throws SQLException, ValidasiException {
        String sql = "UPDATE pelanggan SET nama = ?, no_hp = ?, alamat = ?, is_member = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            isiParameter(statement, pelanggan);
            statement.setInt(5, pelanggan.getId());
            statement.executeUpdate();
        } catch (SQLException exception) {
            lemparKesalahan(exception);
        }
    }

    @Override
    public void hapus(int id) throws SQLException, ValidasiException {
        String sql = "DELETE FROM pelanggan WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            lemparKesalahan(exception);
        }
    }

    @Override
    public Pelanggan cariBerdasarkanId(int id) throws SQLException {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM pelanggan WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet hasil = statement.executeQuery()) {
                return hasil.next() ? bacaPelanggan(hasil) : null;
            }
        }
    }

    @Override
    public List<Pelanggan> ambilSemua() throws SQLException {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM pelanggan ORDER BY nama";
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet hasil = statement.executeQuery()) {
            return bacaDaftar(hasil);
        }
    }

    @Override
    public List<Pelanggan> cari(String kataKunci) throws SQLException {
        String sql = "SELECT " + SELECT_COLUMNS
                + " FROM pelanggan WHERE LOWER(nama) LIKE LOWER(?) OR LOWER(no_hp) LIKE LOWER(?) ORDER BY nama";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            String pola = "%" + kataKunci + "%";
            statement.setString(1, pola);
            statement.setString(2, pola);
            try (ResultSet hasil = statement.executeQuery()) {
                return bacaDaftar(hasil);
            }
        }
    }

    private void isiParameter(PreparedStatement statement, Pelanggan pelanggan)
            throws SQLException {
        statement.setString(1, pelanggan.getNama());
        statement.setString(2, pelanggan.getNoHp());
        statement.setString(3, pelanggan.getAlamat());
        statement.setBoolean(4, pelanggan.isMember());
    }

    private List<Pelanggan> bacaDaftar(ResultSet hasil) throws SQLException {
        List<Pelanggan> daftar = new ArrayList<>();
        while (hasil.next()) {
            daftar.add(bacaPelanggan(hasil));
        }
        return daftar;
    }

    private Pelanggan bacaPelanggan(ResultSet hasil) throws SQLException {
        return new Pelanggan(hasil.getInt("id"), hasil.getString("nama"),
                hasil.getString("no_hp"), hasil.getString("alamat"),
                hasil.getBoolean("is_member"));
    }

    private void lemparKesalahan(SQLException exception)
            throws SQLException, ValidasiException {
        if (SqlErrorUtil.isDataMasihDipakai(exception)) {
            throw new ValidasiException(
                    "Data sudah dipakai di transaksi, tidak bisa dihapus", exception);
        }
        if (SqlErrorUtil.isDataGanda(exception)) {
            throw new ValidasiException("Nomor HP sudah terdaftar", exception);
        }
        throw exception;
    }
}

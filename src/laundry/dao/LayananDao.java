package laundry.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import laundry.exception.ValidasiException;
import laundry.model.Layanan;

public class LayananDao implements CrudDao<Layanan> {

    private static final String SELECT_COLUMNS =
            "id, kategori_id, nama, satuan, harga, durasi_hari";
    private final Connection connection;

    public LayananDao(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void tambah(Layanan layanan) throws SQLException, ValidasiException {
        String sql = "INSERT INTO layanan (kategori_id, nama, satuan, harga, durasi_hari)"
                + " VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            isiParameter(statement, layanan);
            statement.executeUpdate();
        } catch (SQLException exception) {
            lemparKesalahan(exception);
        }
    }

    @Override
    public void ubah(Layanan layanan) throws SQLException, ValidasiException {
        String sql = "UPDATE layanan SET kategori_id = ?, nama = ?, satuan = ?, harga = ?,"
                + " durasi_hari = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            isiParameter(statement, layanan);
            statement.setInt(6, layanan.getId());
            statement.executeUpdate();
        } catch (SQLException exception) {
            lemparKesalahan(exception);
        }
    }

    @Override
    public void hapus(int id) throws SQLException, ValidasiException {
        String sql = "DELETE FROM layanan WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            lemparKesalahan(exception);
        }
    }

    @Override
    public Layanan cariBerdasarkanId(int id) throws SQLException {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM layanan WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet hasil = statement.executeQuery()) {
                return hasil.next() ? bacaLayanan(hasil) : null;
            }
        }
    }

    @Override
    public List<Layanan> ambilSemua() throws SQLException {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM layanan ORDER BY nama";
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet hasil = statement.executeQuery()) {
            return bacaDaftar(hasil);
        }
    }

    @Override
    public List<Layanan> cari(String kataKunci) throws SQLException {
        return cariDenganFilter(kataKunci, null);
    }

    public List<Layanan> cari(String kataKunci, int kategoriId) throws SQLException {
        return cariDenganFilter(kataKunci, kategoriId);
    }

    private List<Layanan> cariDenganFilter(String kataKunci, Integer kategoriId)
            throws SQLException {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM layanan WHERE LOWER(nama) LIKE LOWER(?)"
                + (kategoriId == null ? "" : " AND kategori_id = ?") + " ORDER BY nama";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + kataKunci + "%");
            if (kategoriId != null) {
                statement.setInt(2, kategoriId);
            }
            try (ResultSet hasil = statement.executeQuery()) {
                return bacaDaftar(hasil);
            }
        }
    }

    private void isiParameter(PreparedStatement statement, Layanan layanan)
            throws SQLException {
        statement.setInt(1, layanan.getKategoriId());
        statement.setString(2, layanan.getNama());
        statement.setString(3, layanan.getSatuan());
        statement.setBigDecimal(4, layanan.getHarga());
        statement.setInt(5, layanan.getDurasiHari());
    }

    private List<Layanan> bacaDaftar(ResultSet hasil) throws SQLException {
        List<Layanan> daftar = new ArrayList<>();
        while (hasil.next()) {
            daftar.add(bacaLayanan(hasil));
        }
        return daftar;
    }

    private Layanan bacaLayanan(ResultSet hasil) throws SQLException {
        return new Layanan(hasil.getInt("id"), hasil.getInt("kategori_id"),
                hasil.getString("nama"), hasil.getString("satuan"),
                hasil.getBigDecimal("harga"), hasil.getInt("durasi_hari"));
    }

    private void lemparKesalahan(SQLException exception)
            throws SQLException, ValidasiException {
        if (SqlErrorUtil.isDataMasihDipakai(exception)) {
            throw new ValidasiException(
                    "Data sudah dipakai di transaksi, tidak bisa dihapus", exception);
        }
        if (SqlErrorUtil.isDataGanda(exception)) {
            throw new ValidasiException("Nama layanan sudah terdaftar", exception);
        }
        throw exception;
    }
}

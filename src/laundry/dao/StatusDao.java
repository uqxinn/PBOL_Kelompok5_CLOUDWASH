package laundry.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import laundry.model.KondisiPesanan;
import laundry.model.MetodeBayar;
import laundry.model.StatusPesanan;

public class StatusDao {

    private static final String STATUS_LUNAS = "LUNAS";

    private final Connection connection;

    public StatusDao(Connection connection) {
        this.connection = connection;
    }

    public KondisiPesanan cariKondisi(int idPesanan) throws SQLException {
        String sql = "SELECT status, status_bayar FROM pesanan WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idPesanan);
            try (ResultSet hasil = statement.executeQuery()) {
                return hasil.next() ? bacaKondisi(hasil) : null;
            }
        }
    }

    public int ubahStatus(int idPesanan, StatusPesanan statusLama,
                          StatusPesanan statusBaru) throws SQLException {
        String sql = "UPDATE pesanan SET status = ? WHERE id = ? AND status = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, statusBaru.name());
            statement.setInt(2, idPesanan);
            statement.setString(3, statusLama.name());
            return statement.executeUpdate();
        }
    }

    public int bayar(int idPesanan, StatusPesanan statusLama, MetodeBayar metode,
                     LocalDate tanggal) throws SQLException {
        String sql = "UPDATE pesanan SET status_bayar = 'LUNAS', tgl_bayar = ?,"
                + " metode_bayar = ? WHERE id = ? AND status = ?"
                + " AND status_bayar = 'BELUM_LUNAS'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(tanggal));
            statement.setString(2, metode.name());
            statement.setInt(3, idPesanan);
            statement.setString(4, statusLama.name());
            return statement.executeUpdate();
        }
    }

    public int ambil(int idPesanan, LocalDate tanggal) throws SQLException {
        String sql = "UPDATE pesanan SET status = 'DIAMBIL', tgl_diambil = ?"
                + " WHERE id = ? AND status = 'SELESAI' AND status_bayar = 'LUNAS'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(tanggal));
            statement.setInt(2, idPesanan);
            return statement.executeUpdate();
        }
    }

    public int batalkan(int idPesanan) throws SQLException {
        String sql = "UPDATE pesanan SET status = 'BATAL' WHERE id = ?"
                + " AND status = 'DITERIMA' AND status_bayar = 'BELUM_LUNAS'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idPesanan);
            return statement.executeUpdate();
        }
    }

    private KondisiPesanan bacaKondisi(ResultSet hasil) throws SQLException {
        return new KondisiPesanan(StatusPesanan.valueOf(hasil.getString("status")),
                STATUS_LUNAS.equals(hasil.getString("status_bayar")));
    }
}

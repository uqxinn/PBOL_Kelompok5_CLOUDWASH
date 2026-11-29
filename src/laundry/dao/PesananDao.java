package laundry.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import laundry.model.DetailPesanan;
import laundry.model.Pesanan;

public class PesananDao {

    private final Connection connection;

    public PesananDao(Connection connection) {
        this.connection = connection;
    }

    public void simpan(Pesanan pesanan) throws SQLException {
        boolean autoCommitAwal = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            int idPesanan = simpanHeader(pesanan);
            simpanDetail(pesanan, idPesanan);
            connection.commit();
            pesanan.setId(idPesanan);
        } catch (SQLException | RuntimeException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(autoCommitAwal);
        }
    }

    public void simpanDenganDetailGagal(Pesanan pesanan) throws SQLException {
        boolean autoCommitAwal = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            int idPesanan = simpanHeader(pesanan);
            DetailPesanan detailGagal = new DetailPesanan(0, -1,
                    java.math.BigDecimal.ONE, java.math.BigDecimal.ONE,
                    java.math.BigDecimal.ONE);
            simpanSatuDetail(idPesanan, detailGagal);
            connection.commit();
        } catch (SQLException | RuntimeException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(autoCommitAwal);
        }
    }

    private int simpanHeader(Pesanan pesanan) throws SQLException {
        String sql = "INSERT INTO pesanan (kode_nota, pelanggan_id, user_id, parfum_id, "
                + "tgl_masuk, tgl_estimasi, status, status_bayar, subtotal, diskon, total) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, pesanan.getKodeNota());
            statement.setInt(2, pesanan.getPelangganId());
            statement.setInt(3, pesanan.getUserId());
            statement.setInt(4, pesanan.getParfumId());
            statement.setDate(5, Date.valueOf(pesanan.getTglMasuk()));
            statement.setDate(6, Date.valueOf(pesanan.getTglEstimasi()));
            statement.setString(7, pesanan.getStatus());
            statement.setString(8, pesanan.getStatusBayar());
            statement.setBigDecimal(9, pesanan.getSubtotal());
            statement.setBigDecimal(10, pesanan.getDiskon());
            statement.setBigDecimal(11, pesanan.getTotal());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("ID pesanan tidak dikembalikan database");
                }
                return keys.getInt(1);
            }
        }
    }

    private void simpanDetail(Pesanan pesanan, int idPesanan) throws SQLException {
        for (DetailPesanan detail : pesanan.getDetailPesanan()) {
            simpanSatuDetail(idPesanan, detail);
        }
    }

    private void simpanSatuDetail(int idPesanan, DetailPesanan detail) throws SQLException {
        String sql = "INSERT INTO detail_pesanan "
                + "(pesanan_id, layanan_id, jumlah, harga_satuan, subtotal) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idPesanan);
            statement.setInt(2, detail.getLayananId());
            statement.setBigDecimal(3, detail.getJumlah());
            statement.setBigDecimal(4, detail.getHargaSatuan());
            statement.setBigDecimal(5, detail.getSubtotal());
            statement.executeUpdate();
        }
    }
}

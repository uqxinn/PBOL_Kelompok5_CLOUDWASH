package laundry.dao;

import java.sql.Connection;

import laundry.model.KategoriLayanan;

public class KategoriLayananDao extends ReferensiDao<KategoriLayanan> {

    private static final String NAMA_TABEL = "kategori_layanan";

    public KategoriLayananDao(Connection connection) {
        super(connection, NAMA_TABEL);
    }

    @Override
    protected KategoriLayanan buatEntitas(int id, String nama, String keterangan) {
        return new KategoriLayanan(id, nama, keterangan);
    }
}

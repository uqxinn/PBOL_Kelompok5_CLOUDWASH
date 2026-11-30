package laundry.dao;

import java.sql.Connection;

import laundry.model.Parfum;

public class ParfumDao extends ReferensiDao<Parfum> {

    private static final String NAMA_TABEL = "parfum";

    public ParfumDao(Connection connection) {
        super(connection, NAMA_TABEL);
    }

    @Override
    protected Parfum buatEntitas(int id, String nama, String keterangan) {
        return new Parfum(id, nama, keterangan);
    }
}

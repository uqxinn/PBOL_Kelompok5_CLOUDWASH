package laundry.service;

import laundry.dao.CrudDao;
import laundry.model.KategoriLayanan;

public class KategoriLayananService extends ReferensiService<KategoriLayanan> {

    public KategoriLayananService(CrudDao<KategoriLayanan> dao) {
        super(dao, "kategori layanan");
    }
}

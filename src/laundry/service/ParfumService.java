package laundry.service;

import laundry.dao.CrudDao;
import laundry.model.Parfum;

public class ParfumService extends ReferensiService<Parfum> {

    public ParfumService(CrudDao<Parfum> dao) {
        super(dao, "parfum");
    }
}

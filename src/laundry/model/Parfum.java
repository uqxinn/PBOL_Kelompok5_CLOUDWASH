package laundry.model;

public class Parfum extends DataReferensi {

    public Parfum() {
        this("", "");
    }

    public Parfum(String nama, String keterangan) {
        this(0, nama, keterangan);
    }

    public Parfum(int id, String nama, String keterangan) {
        super(id, nama, keterangan);
    }

    public Parfum(Parfum sumber) {
        this(sumber.getId(), sumber.getNama(), sumber.getKeterangan());
    }
}

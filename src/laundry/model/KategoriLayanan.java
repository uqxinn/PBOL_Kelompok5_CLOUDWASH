package laundry.model;

public class KategoriLayanan extends DataReferensi {

    public KategoriLayanan() {
        this("", "");
    }

    public KategoriLayanan(String nama, String keterangan) {
        this(0, nama, keterangan);
    }

    public KategoriLayanan(int id, String nama, String keterangan) {
        super(id, nama, keterangan);
    }

    public KategoriLayanan(KategoriLayanan sumber) {
        this(sumber.getId(), sumber.getNama(), sumber.getKeterangan());
    }
}

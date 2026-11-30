package laundry.model;

public abstract class DataReferensi extends BaseEntity {

    private String nama;
    private String keterangan;

    protected DataReferensi(int id, String nama, String keterangan) {
        super(id);
        this.nama = nama;
        this.keterangan = keterangan;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    @Override
    public String toString() {
        return nama;
    }
}

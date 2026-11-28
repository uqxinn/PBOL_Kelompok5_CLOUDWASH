package laundry.model;

public class Pelanggan extends BaseEntity {

    private String nama;
    private String noHp;
    private String alamat;
    private boolean member;

    public Pelanggan() {
        this("", "", "", false);
    }

    public Pelanggan(String nama, String noHp, String alamat, boolean member) {
        this(0, nama, noHp, alamat, member);
    }

    public Pelanggan(int id, String nama, String noHp, String alamat, boolean member) {
        super(id);
        this.nama = nama;
        this.noHp = noHp;
        this.alamat = alamat;
        this.member = member;
    }

    public Pelanggan(Pelanggan sumber) {
        this(sumber.getId(), sumber.getNama(), sumber.getNoHp(),
                sumber.getAlamat(), sumber.isMember());
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public boolean isMember() {
        return member;
    }

    public void setMember(boolean member) {
        this.member = member;
    }

    @Override
    public String toString() {
        return nama;
    }
}

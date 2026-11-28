package laundry.model;

/**
 * Induk semua entitas yang disimpan di database dan memiliki kolom id.
 */
public abstract class BaseEntity {

    private static final int ID_BELUM_TERSIMPAN = 0;

    private int id;

    protected BaseEntity() {
        this(ID_BELUM_TERSIMPAN);
    }

    protected BaseEntity(int id) {
        this.id = validasiId(id);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = validasiId(id);
    }

    public boolean isBaru() {
        return id == ID_BELUM_TERSIMPAN;
    }

    private static int validasiId(int id) {
        if (id < ID_BELUM_TERSIMPAN) {
            throw new IllegalArgumentException("ID tidak boleh negatif.");
        }
        return id;
    }

    /** Teks yang tampil di komponen GUI, misalnya JComboBox. */
    @Override
    public abstract String toString();

    @Override
    public boolean equals(Object objek) {
        if (this == objek) {
            return true;
        }
        if (objek == null || getClass() != objek.getClass()) {
            return false;
        }
        BaseEntity lain = (BaseEntity) objek;
        return !isBaru() && id == lain.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
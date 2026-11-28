package laundry.model;

import java.math.BigDecimal;

public class Layanan extends BaseEntity {

    private int kategoriId;
    private String nama;
    private String satuan;
    private BigDecimal harga;
    private int durasiHari;

    public Layanan() {
        this(0, 0, "", "KG", BigDecimal.ZERO, 0);
    }

    public Layanan(int kategoriId, String nama, String satuan,
            BigDecimal harga, int durasiHari) {
        this(0, kategoriId, nama, satuan, harga, durasiHari);
    }

    public Layanan(int id, int kategoriId, String nama, String satuan,
            BigDecimal harga, int durasiHari) {
        super(id);
        this.kategoriId = kategoriId;
        this.nama = nama;
        this.satuan = satuan;
        this.harga = harga;
        this.durasiHari = durasiHari;
    }

    public int getKategoriId() {
        return kategoriId;
    }

    public void setKategoriId(int kategoriId) {
        this.kategoriId = kategoriId;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public BigDecimal getHarga() {
        return harga;
    }

    public void setHarga(BigDecimal harga) {
        this.harga = harga;
    }

    public int getDurasiHari() {
        return durasiHari;
    }

    public void setDurasiHari(int durasiHari) {
        this.durasiHari = durasiHari;
    }

    @Override
    public String toString() {
        return nama;
    }
}

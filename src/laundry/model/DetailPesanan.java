package laundry.model;

import java.math.BigDecimal;

public class DetailPesanan extends BaseEntity {

    private int pesananId;
    private int layananId;
    private BigDecimal jumlah;
    private BigDecimal hargaSatuan;
    private BigDecimal subtotal;

    public DetailPesanan() {
        this(0, 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    public DetailPesanan(int layananId, BigDecimal jumlah) {
        this(0, layananId, jumlah, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    public DetailPesanan(int pesananId, int layananId, BigDecimal jumlah,
            BigDecimal hargaSatuan, BigDecimal subtotal) {
        super();
        this.pesananId = pesananId;
        this.layananId = layananId;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
        this.subtotal = subtotal;
    }

    public int getPesananId() { return pesananId; }
    public void setPesananId(int pesananId) { this.pesananId = pesananId; }
    public int getLayananId() { return layananId; }
    public void setLayananId(int layananId) { this.layananId = layananId; }
    public BigDecimal getJumlah() { return jumlah; }
    public void setJumlah(BigDecimal jumlah) { this.jumlah = jumlah; }
    public BigDecimal getHargaSatuan() { return hargaSatuan; }
    public void setHargaSatuan(BigDecimal hargaSatuan) { this.hargaSatuan = hargaSatuan; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    @Override
    public String toString() {
        return layananId + " x " + jumlah;
    }
}

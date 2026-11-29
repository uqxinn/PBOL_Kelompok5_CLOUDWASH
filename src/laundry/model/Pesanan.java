package laundry.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Pesanan extends BaseEntity {

    private String kodeNota;
    private int pelangganId;
    private int userId;
    private int parfumId;
    private LocalDate tglMasuk;
    private LocalDate tglEstimasi;
    private LocalDate tglDiambil;
    private String status;
    private String statusBayar;
    private LocalDate tglBayar;
    private String metodeBayar;
    private BigDecimal subtotal;
    private BigDecimal diskon;
    private BigDecimal total;
    private final List<DetailPesanan> detailPesanan = new ArrayList<>();

    public Pesanan() {
        this.tglMasuk = LocalDate.now();
        this.status = "DITERIMA";
        this.statusBayar = "BELUM_LUNAS";
        this.subtotal = BigDecimal.ZERO;
        this.diskon = BigDecimal.ZERO;
        this.total = BigDecimal.ZERO;
    }

    public void tambahDetail(DetailPesanan detail) {
        detailPesanan.add(detail);
    }

    public List<DetailPesanan> getDetailPesanan() {
        return detailPesanan;
    }

    public String getKodeNota() { return kodeNota; }
    public void setKodeNota(String kodeNota) { this.kodeNota = kodeNota; }
    public int getPelangganId() { return pelangganId; }
    public void setPelangganId(int pelangganId) { this.pelangganId = pelangganId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getParfumId() { return parfumId; }
    public void setParfumId(int parfumId) { this.parfumId = parfumId; }
    public LocalDate getTglMasuk() { return tglMasuk; }
    public void setTglMasuk(LocalDate tglMasuk) { this.tglMasuk = tglMasuk; }
    public LocalDate getTglEstimasi() { return tglEstimasi; }
    public void setTglEstimasi(LocalDate tglEstimasi) { this.tglEstimasi = tglEstimasi; }
    public LocalDate getTglDiambil() { return tglDiambil; }
    public void setTglDiambil(LocalDate tglDiambil) { this.tglDiambil = tglDiambil; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getStatusBayar() { return statusBayar; }
    public void setStatusBayar(String statusBayar) { this.statusBayar = statusBayar; }
    public LocalDate getTglBayar() { return tglBayar; }
    public void setTglBayar(LocalDate tglBayar) { this.tglBayar = tglBayar; }
    public String getMetodeBayar() { return metodeBayar; }
    public void setMetodeBayar(String metodeBayar) { this.metodeBayar = metodeBayar; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public BigDecimal getDiskon() { return diskon; }
    public void setDiskon(BigDecimal diskon) { this.diskon = diskon; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    @Override
    public String toString() {
        return kodeNota == null ? "Pesanan baru" : kodeNota;
    }
}

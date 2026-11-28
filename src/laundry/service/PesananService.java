package laundry.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import laundry.dao.LayananDao;
import laundry.dao.PelangganDao;
import laundry.dao.PesananDao;
import laundry.exception.ValidasiException;
import laundry.model.DetailPesanan;
import laundry.model.Layanan;
import laundry.model.Pelanggan;
import laundry.model.Pesanan;

public class PesananService {

    private static final BigDecimal MEMBER_DISKON = new BigDecimal("0.10");
    private static final BigDecimal MINIMUM_JUMLAH = BigDecimal.ONE;
    private static final int SKALA_UANG = 0;
    private static final DateTimeFormatter FORMAT_NOTA = DateTimeFormatter.ofPattern("yyyyMMdd");
    private final PesananDao pesananDao;
    private final PelangganDao pelangganDao;
    private final LayananDao layananDao;

    public PesananService(PesananDao pesananDao, PelangganDao pelangganDao,
            LayananDao layananDao) {
        this.pesananDao = pesananDao;
        this.pelangganDao = pelangganDao;
        this.layananDao = layananDao;
    }

    public void hitungBiaya(Pesanan pesanan) throws SQLException, ValidasiException {
        if (pesanan == null) {
            throw new ValidasiException("Data pesanan wajib diisi");
        }
        Pelanggan pelanggan = pelangganDao.cariBerdasarkanId(pesanan.getPelangganId());
        if (pelanggan == null) {
            throw new ValidasiException("Pelanggan wajib dipilih");
        }
        validasiAwal(pesanan);
        Set<Integer> layananDipilih = new HashSet<>();
        int durasiTerlama = 0;
        BigDecimal subtotal = BigDecimal.ZERO;
        for (DetailPesanan detail : pesanan.getDetailPesanan()) {
            if (!layananDipilih.add(detail.getLayananId())) {
                throw new ValidasiException("Satu layanan hanya boleh sekali per nota");
            }
            Layanan layanan = layananDao.cariBerdasarkanId(detail.getLayananId());
            if (layanan == null) {
                throw new ValidasiException("Layanan tidak ditemukan");
            }
            validasiJumlah(detail, layanan);
            detail.setHargaSatuan(layanan.getHarga());
            detail.setSubtotal(detail.getJumlah().multiply(layanan.getHarga())
                    .setScale(SKALA_UANG, RoundingMode.HALF_UP));
            subtotal = subtotal.add(detail.getSubtotal());
            durasiTerlama = Math.max(durasiTerlama, layanan.getDurasiHari());
        }
        pesanan.setSubtotal(subtotal);
        pesanan.setDiskon(pelanggan.isMember()
                ? subtotal.multiply(MEMBER_DISKON).setScale(SKALA_UANG, RoundingMode.HALF_UP)
                : BigDecimal.ZERO);
        pesanan.setTotal(subtotal.subtract(pesanan.getDiskon()));
        pesanan.setTglEstimasi(pesanan.getTglMasuk().plusDays(durasiTerlama));
    }

    public void simpan(Pesanan pesanan) throws SQLException, ValidasiException {
        hitungBiaya(pesanan);
        pesanan.setKodeNota(buatKodeNota());
        pesanan.setStatus("DITERIMA");
        pesanan.setStatusBayar("BELUM_LUNAS");
        pesananDao.simpan(pesanan);
    }

    private void validasiAwal(Pesanan pesanan) throws ValidasiException {
        if (pesanan == null || pesanan.getPelangganId() <= 0 || pesanan.getParfumId() <= 0) {
            throw new ValidasiException("Pelanggan dan parfum wajib dipilih");
        }
        if (pesanan.getDetailPesanan().isEmpty()) {
            throw new ValidasiException("Minimal satu layanan wajib dipilih");
        }
        if (pesanan.getTglMasuk() == null) {
            pesanan.setTglMasuk(LocalDate.now());
        }
    }

    private void validasiJumlah(DetailPesanan detail, Layanan layanan)
            throws ValidasiException {
        BigDecimal jumlah = detail.getJumlah();
        if (jumlah == null || jumlah.compareTo(MINIMUM_JUMLAH) < 0) {
            throw new ValidasiException("Jumlah minimal adalah 1");
        }
        if ("PCS".equals(layanan.getSatuan()) && jumlah.stripTrailingZeros().scale() > 0) {
            throw new ValidasiException("Jumlah PCS harus bilangan bulat");
        }
        if ("KG".equals(layanan.getSatuan()) && jumlah.scale() > 2) {
            throw new ValidasiException("Jumlah KG maksimal 2 angka desimal");
        }
    }

    private String buatKodeNota() {
        String bagianUnik = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return "LDR-" + LocalDate.now().format(FORMAT_NOTA) + "-" + bagianUnik;
    }
}

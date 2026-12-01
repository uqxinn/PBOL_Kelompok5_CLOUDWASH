package laundry.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Collections;

import laundry.dao.PelangganDao;
import laundry.exception.ValidasiException;
import laundry.model.Pelanggan;

public class PelangganService {

    /** Sama dengan constraint chk_pelanggan_no_hp di database/schema.sql. */
    private static final String POLA_NO_HP = "[0-9]{10,15}";
    private static final String PESAN_NO_HP_TIDAK_VALID =
            "Nomor HP harus 10-15 digit angka (contoh 081234567890 atau +6281234567890)";

    private final PelangganDao pelangganDao;

    public PelangganService(PelangganDao pelangganDao) {
        this.pelangganDao = pelangganDao;
    }

    public void tambah(Pelanggan pelanggan) throws SQLException, ValidasiException {
        validasi(pelanggan);
        pelangganDao.tambah(pelanggan);
    }

    public void ubah(Pelanggan pelanggan) throws SQLException, ValidasiException {
        validasi(pelanggan);
        if (pelanggan.isBaru()) {
            throw new ValidasiException("ID pelanggan untuk diubah tidak valid");
        }
        pelangganDao.ubah(pelanggan);
    }

    public void hapus(int id) throws SQLException, ValidasiException {
        if (id <= 0) {
            throw new ValidasiException("ID pelanggan tidak valid");
        }
        pelangganDao.hapus(id);
    }

    public Pelanggan cariBerdasarkanId(int id) throws SQLException {
        return pelangganDao.cariBerdasarkanId(id);
    }

    public List<Pelanggan> ambilSemua() throws SQLException {
        return pelangganDao.ambilSemua();
    }

    public List<Pelanggan> cari(String kataKunci) throws SQLException {
        String teks = kataKunci == null ? "" : kataKunci.trim();
        // Angka murni dicoba dulu sebagai ID pelanggan.
        if (teks.matches("\\d+")) {
            try {
                Pelanggan pelanggan = pelangganDao.cariBerdasarkanId(Integer.parseInt(teks));
                if (pelanggan != null) {
                    return Collections.singletonList(pelanggan);
                }
            } catch (NumberFormatException exception) {
                // Nomor yang terlalu panjang tetap dicari sebagai teks, misalnya nomor HP.
            }
        }
        // Nomor disimpan dalam bentuk normal, jadi kata kunci yang berupa
        // nomor HP (mis. "0812-3456" atau "+62 812") ikut dinormalisasi.
        if (teks.matches("\\+?[0-9][0-9\\s-]*")) {
            teks = normalisasiNoHp(teks);
        }
        return pelangganDao.cari(teks);
    }

    /**
     * Menghapus spasi dan tanda hubung, lalu mengganti awalan +62 dengan 0.
     * Hasilnya belum tentu valid; validasi memakai POLA_NO_HP.
     */
    static String normalisasiNoHp(String noHp) {
        String hasil = noHp.replaceAll("[\\s-]", "");
        if (hasil.startsWith("+62")) {
            hasil = "0" + hasil.substring(3);
        }
        return hasil;
    }

    private void validasi(Pelanggan pelanggan) throws ValidasiException {
        if (pelanggan == null) {
            throw new ValidasiException("Data pelanggan wajib diisi");
        }
        if (kosong(pelanggan.getNama())) {
            throw new ValidasiException("Nama pelanggan wajib diisi");
        }
        if (kosong(pelanggan.getNoHp())) {
            throw new ValidasiException("Nomor HP wajib diisi");
        }
        String noHp = normalisasiNoHp(pelanggan.getNoHp());
        if (!noHp.matches(POLA_NO_HP)) {
            throw new ValidasiException(PESAN_NO_HP_TIDAK_VALID);
        }
        pelanggan.setNoHp(noHp);
    }

    private boolean kosong(String nilai) {
        return nilai == null || nilai.trim().isEmpty();
    }
}

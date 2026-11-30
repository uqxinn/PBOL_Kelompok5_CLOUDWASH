package laundry.service;

import java.sql.SQLException;
import java.time.LocalDate;

import laundry.dao.StatusDao;
import laundry.exception.StatusTidakValidException;
import laundry.model.KondisiPesanan;
import laundry.model.MetodeBayar;
import laundry.model.StatusPesanan;

public class StatusService {

    private final StatusDao statusDao;

    public StatusService(StatusDao statusDao) {
        this.statusDao = statusDao;
    }

    public void ubahStatus(int idPesanan, StatusPesanan statusBaru)
            throws SQLException, StatusTidakValidException {
        if (statusBaru == StatusPesanan.DIAMBIL || statusBaru == StatusPesanan.BATAL) {
            throw new StatusTidakValidException(
                    "Gunakan aksi Ambil atau Batalkan untuk status tersebut.");
        }
        StatusPesanan statusLama = ambilKondisi(idPesanan).status();
        if (statusBaru == null || statusLama.berikutnya() != statusBaru) {
            throw new StatusTidakValidException("Status " + statusLama
                    + " tidak bisa diubah menjadi " + statusBaru + ".");
        }
        pastikanBerubah(statusDao.ubahStatus(idPesanan, statusLama, statusBaru));
    }

    public void bayar(int idPesanan, MetodeBayar metode)
            throws SQLException, StatusTidakValidException {
        if (metode == null) {
            throw new StatusTidakValidException("Metode pembayaran wajib dipilih.");
        }
        KondisiPesanan kondisi = ambilKondisi(idPesanan);
        if (kondisi.status() == StatusPesanan.BATAL) {
            throw new StatusTidakValidException("Pesanan batal tidak bisa dibayar.");
        }
        if (kondisi.lunas()) {
            throw new StatusTidakValidException("Pesanan sudah lunas.");
        }
        pastikanBerubah(statusDao.bayar(
                idPesanan, kondisi.status(), metode, LocalDate.now()));
    }

    public void ambil(int idPesanan) throws SQLException, StatusTidakValidException {
        KondisiPesanan kondisi = ambilKondisi(idPesanan);
        if (kondisi.status() != StatusPesanan.SELESAI) {
            throw new StatusTidakValidException(
                    "Hanya pesanan SELESAI yang bisa diambil.");
        }
        if (!kondisi.lunas()) {
            throw new StatusTidakValidException("Pesanan belum lunas.");
        }
        pastikanBerubah(statusDao.ambil(idPesanan, LocalDate.now()));
    }

    public void batalkan(int idPesanan)
            throws SQLException, StatusTidakValidException {
        KondisiPesanan kondisi = ambilKondisi(idPesanan);
        if (kondisi.status() != StatusPesanan.DITERIMA || kondisi.lunas()) {
            throw new StatusTidakValidException(
                    "Hanya pesanan DITERIMA dan belum lunas yang bisa dibatalkan.");
        }
        pastikanBerubah(statusDao.batalkan(idPesanan));
    }

    private KondisiPesanan ambilKondisi(int idPesanan)
            throws SQLException, StatusTidakValidException {
        KondisiPesanan kondisi = statusDao.cariKondisi(idPesanan);
        if (kondisi == null) {
            throw new StatusTidakValidException("Pesanan tidak ditemukan.");
        }
        return kondisi;
    }

    private void pastikanBerubah(int jumlahBaris) throws StatusTidakValidException {
        if (jumlahBaris == 0) {
            throw new StatusTidakValidException(
                    "Data pesanan sudah berubah. Muat ulang lalu coba lagi.");
        }
    }
}

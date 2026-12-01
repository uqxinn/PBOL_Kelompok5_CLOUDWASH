package laundry.service;

import java.util.Arrays;
import java.util.List;

import laundry.dao.PelangganDao;
import laundry.exception.ValidasiException;
import laundry.model.Pelanggan;

/**
 * Uji validasi & normalisasi nomor HP tanpa database (DAO palsu).
 * Aturan harus sama dengan constraint chk_pelanggan_no_hp:
 *   no_hp ~ '^[0-9]{10,15}$'
 */
public class PelangganServiceTest {

    private static int jumlahCek = 0;

    public static void main(String[] args) throws Exception {
        menerimaDanMenormalisasiNomorValid();
        menolakNomorTidakValid();
        ubahJugaMenormalisasiNomor();
        pesanKesalahanMenjelaskanFormat();
        pencarianNomorIkutDinormalisasi();
        System.out.println("Semua pengujian PelangganService LULUS ("
                + jumlahCek + " pemeriksaan)");
    }

    private static void menerimaDanMenormalisasiNomorValid() throws Exception {
        periksaNomorValid("0812345678", "0812345678");           // batas 10 digit
        periksaNomorValid("123456789012345", "123456789012345"); // batas 15 digit
        periksaNomorValid("0812-3456 7890", "081234567890");
        periksaNomorValid("+62 812-3456-7890", "081234567890");
        periksaNomorValid("+6281234567890", "081234567890");
        periksaNomorValid("  0812\t3456 7890  ", "081234567890");
    }

    private static void periksaNomorValid(String input, String harapan)
            throws Exception {
        DaoPerekam dao = new DaoPerekam();
        Pelanggan pelanggan = new Pelanggan("Nama", input, "", false);

        new PelangganService(dao).tambah(pelanggan);

        periksa(harapan.equals(pelanggan.getNoHp()),
                "Nomor pada model dinormalisasi: " + input);
        periksa(dao.jumlahSimpan == 1 && harapan.equals(dao.nomorTersimpan),
                "DAO menerima nomor yang dinormalisasi: " + input);
    }

    private static void menolakNomorTidakValid() throws Exception {
        for (String nomor : Arrays.asList(
                "123456789",          // 9 digit
                "1234567890123456",   // 16 digit
                "+62 812 345",        // jadi 0812345 (7 digit)
                "+62",                // jadi "0"
                "0812ABC56789", "+1 1234567890", "0812/3456789",
                "0812.3456.789", "(0812)34567890", "", "   ", null)) {
            DaoPerekam dao = new DaoPerekam();
            Pelanggan pelanggan = new Pelanggan("Nama", nomor, "", false);
            boolean ditolak = false;
            try {
                new PelangganService(dao).tambah(pelanggan);
            } catch (ValidasiException exception) {
                ditolak = true;
            }
            periksa(ditolak, "Nomor tidak valid ditolak: " + nomor);
            periksa(dao.jumlahSimpan == 0,
                    "DAO tidak dipanggil untuk nomor tidak valid: " + nomor);
        }
    }

    private static void ubahJugaMenormalisasiNomor() throws Exception {
        DaoPerekam dao = new DaoPerekam();
        Pelanggan pelanggan =
                new Pelanggan(7, "Nama", "+62 812-0000-0001", "", false);

        new PelangganService(dao).ubah(pelanggan);

        periksa("081200000001".equals(dao.nomorTersimpan),
                "ubah() menyimpan nomor yang dinormalisasi");
    }

    private static void pesanKesalahanMenjelaskanFormat() {
        try {
            new PelangganService(new DaoPerekam())
                    .tambah(new Pelanggan("Nama", "12345", "", false));
            periksa(false, "Nomor 5 digit seharusnya ditolak");
        } catch (Exception exception) {
            periksa(exception instanceof ValidasiException
                    && exception.getMessage().contains("10-15 digit"),
                    "Pesan kesalahan menyebut format 10-15 digit");
        }
        try {
            new PelangganService(new DaoPerekam())
                    .tambah(new Pelanggan("Nama", " ", "", false));
            periksa(false, "Nomor kosong seharusnya ditolak");
        } catch (Exception exception) {
            periksa("Nomor HP wajib diisi".equals(exception.getMessage()),
                    "Nomor kosong memberi pesan wajib diisi");
        }
    }

    private static void pencarianNomorIkutDinormalisasi() throws Exception {
        periksaKataKunci("0812-0000", "08120000");
        periksaKataKunci("+62 812 0000", "08120000");
        periksaKataKunci("  0812 ", "0812");
        // Kata kunci berupa nama tidak boleh diubah.
        periksaKataKunci("Andi Pratama", "Andi Pratama");
        periksaKataKunci("Jl. Merdeka-2", "Jl. Merdeka-2");
        periksaKataKunci(null, "");
    }

    private static void periksaKataKunci(String input, String harapan)
            throws Exception {
        DaoPerekam dao = new DaoPerekam();
        new PelangganService(dao).cari(input);
        periksa(harapan.equals(dao.kataKunci),
                "Kata kunci cari '" + input + "' menjadi '" + harapan
                        + "' (dapat '" + dao.kataKunci + "')");
    }

    private static void periksa(boolean kondisi, String pesan) {
        jumlahCek++;
        if (!kondisi) {
            throw new AssertionError(pesan);
        }
    }

    /** DAO palsu: mencatat panggilan tanpa menyentuh database. */
    private static final class DaoPerekam extends PelangganDao {
        private int jumlahSimpan;
        private String nomorTersimpan;
        private String kataKunci;

        private DaoPerekam() {
            super(null);
        }

        @Override
        public void tambah(Pelanggan pelanggan) {
            jumlahSimpan++;
            nomorTersimpan = pelanggan.getNoHp();
        }

        @Override
        public void ubah(Pelanggan pelanggan) {
            jumlahSimpan++;
            nomorTersimpan = pelanggan.getNoHp();
        }

        @Override
        public Pelanggan cariBerdasarkanId(int id) {
            return null;
        }

        @Override
        public List<Pelanggan> cari(String kataKunci) {
            this.kataKunci = kataKunci;
            return List.of();
        }
    }
}

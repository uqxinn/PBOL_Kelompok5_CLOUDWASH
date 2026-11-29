package laundry.util;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class TestUtil {

    private TestUtil() {
    }

    public static void main(String[] args) throws Exception {
        cek("Rp44.550".equals(FormatUtil.formatRupiah(new BigDecimal("44550"))),
                "Format rupiah");
        cek("28 Nov 2026".equals(FormatUtil.formatTanggal(LocalDate.of(2026, 11, 28))),
                "Format tanggal");

        String[] kolom = {"Nama", "Catatan"};
        Object[][] data = {{"Budi", "Pakaian, putih"}, {"Ani", "Kemeja \"baru\""}};
        File file = new File("uji-laundry.csv");
        CsvExporter.ekspor(kolom, data, file);
        cek(file.isFile(), "Ekspor CSV");
        System.out.println("Semua tes utilitas berhasil.");
    }

    private static void cek(boolean kondisi, String namaTes) {
        if (!kondisi) {
            throw new AssertionError("Gagal: " + namaTes);
        }
        System.out.println("Lulus: " + namaTes);
    }
}

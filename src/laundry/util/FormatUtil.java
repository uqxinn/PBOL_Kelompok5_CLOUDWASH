package laundry.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class FormatUtil {

    private static final String POLA_RUPIAH = "#,##0";
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("d MMM yyyy", new Locale("id", "ID"));

    private FormatUtil() {
    }

    public static String formatRupiah(BigDecimal nilai) {
        if (nilai == null) {
            return "Rp0";
        }
        DecimalFormatSymbols simbol = DecimalFormatSymbols.getInstance(new Locale("id", "ID"));
        simbol.setGroupingSeparator('.');
        DecimalFormat format = new DecimalFormat(POLA_RUPIAH, simbol);
        return "Rp" + format.format(nilai);
    }

    public static String formatTanggal(LocalDate tanggal) {
        return tanggal == null ? "-" : tanggal.format(FORMAT_TANGGAL);
    }
}

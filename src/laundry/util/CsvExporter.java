package laundry.util;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public final class CsvExporter {

    private CsvExporter() {
    }

    public static void ekspor(String[] kolom, Object[][] data, File file)
            throws IOException {
        StringBuilder csv = new StringBuilder();
        tambahBaris(csv, kolom);
        for (Object[] baris : data) {
            tambahBaris(csv, baris);
        }
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(csv.toString());
        }
    }

    private static void tambahBaris(StringBuilder csv, Object[] baris) {
        for (int indeks = 0; indeks < baris.length; indeks++) {
            if (indeks > 0) {
                csv.append(',');
            }
            csv.append(escape(baris[indeks]));
        }
        csv.append(System.lineSeparator());
    }

    private static String escape(Object nilai) {
        if (nilai == null) {
            return "";
        }
        String teks = nilai.toString().replace("\"", "\"\"");
        return "\"" + teks + "\"";
    }
}

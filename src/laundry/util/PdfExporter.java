package laundry.util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Pembuat PDF laporan bertabel dengan font standar PDF. */
public final class PdfExporter {
    private static final float LEBAR_HALAMAN = 842f;
    private static final float TINGGI_HALAMAN = 595f;
    private static final float MARGIN = 36f;
    private static final float LEBAR_TABEL = LEBAR_HALAMAN - MARGIN * 2;
    private static final float TINGGI_HEADER = 30f;
    private static final float TINGGI_GARIS = 11f;
    private static final float PADDING_SEL = 6f;
    private static final float UKURAN_FONT = 7.5f;
    private static final float BATAS_BAWAH = TINGGI_HALAMAN - 38f;
    private static final Charset ENCODING_PDF = Charset.forName("windows-1252");

    private PdfExporter() { }

    public static void ekspor(String judul, String ringkasan, String[] kolom,
            Object[][] data, File file) throws IOException {
        float[] lebarKolom = hitungLebarKolom(kolom, data);
        List<byte[]> isiHalaman = new ArrayList<>();
        ByteArrayOutputStream isi = new ByteArrayOutputStream();
        float posisiY = gambarBagianAtas(isi, judul, ringkasan, 1);
        posisiY = gambarHeaderTabel(isi, kolom, lebarKolom, posisiY);

        for (int indeks = 0; indeks < data.length; indeks++) {
            List<List<String>> sel = bungkusSel(data[indeks], lebarKolom);
            int jumlahGaris = sel.stream().mapToInt(List::size).max().orElse(1);
            float tinggiBaris = Math.max(24f, jumlahGaris * TINGGI_GARIS + PADDING_SEL * 2);
            if (posisiY + tinggiBaris > BATAS_BAWAH) {
                isiHalaman.add(isi.toByteArray());
                isi = new ByteArrayOutputStream();
                posisiY = gambarBagianAtas(isi, judul, ringkasan, isiHalaman.size() + 1);
                posisiY = gambarHeaderTabel(isi, kolom, lebarKolom, posisiY);
            }
            warnaIsi(isi, indeks % 2 == 0 ? "0.976 0.984 0.996" : "1 1 1");
            persegi(isi, MARGIN, posisiY, LEBAR_TABEL, tinggiBaris, true);
            garis(isi, MARGIN, posisiY + tinggiBaris, MARGIN + LEBAR_TABEL, posisiY + tinggiBaris);
            float x = MARGIN;
            for (int kolomIndeks = 0; kolomIndeks < kolom.length; kolomIndeks++) {
                List<String> barisSel = sel.get(kolomIndeks);
                for (int barisSelIndeks = 0; barisSelIndeks < barisSel.size(); barisSelIndeks++) {
                    teks(isi, x + PADDING_SEL,
                            posisiY + PADDING_SEL + UKURAN_FONT + barisSelIndeks * TINGGI_GARIS,
                            barisSel.get(barisSelIndeks), UKURAN_FONT, false, "0.24 0.31 0.42");
                }
                x += lebarKolom[kolomIndeks];
                garis(isi, x, posisiY, x, posisiY + tinggiBaris);
            }
            posisiY += tinggiBaris;
        }
        isiHalaman.add(isi.toByteArray());
        for (int indeks = 0; indeks < isiHalaman.size(); indeks++) {
            ByteArrayOutputStream halaman = new ByteArrayOutputStream();
            halaman.write(isiHalaman.get(indeks));
            teks(halaman, MARGIN, TINGGI_HALAMAN - 22f,
                    "Halaman " + (indeks + 1) + " dari " + isiHalaman.size(),
                    7f, false, "0.52 0.58 0.66");
            isiHalaman.set(indeks, halaman.toByteArray());
        }
        tulisPdf(isiHalaman, file);
    }

    private static float gambarBagianAtas(ByteArrayOutputStream isi, String judul,
            String ringkasan, int nomorHalaman) {
        warnaIsi(isi, "0.66 0.79 0.96");
        persegi(isi, 0, 0, LEBAR_HALAMAN, 7f, true);
        teks(isi, MARGIN, 35f, "CLOUDWASH  /  LAPORAN", 8f, true, "0.39 0.48 0.62");
        teks(isi, MARGIN, 61f, judul, 19f, true, "0.20 0.29 0.42");
        teks(isi, MARGIN, 82f, ringkasan == null ? "" : ringkasan, 9f, false, "0.36 0.43 0.54");
        return 96f;
    }

    private static float gambarHeaderTabel(ByteArrayOutputStream isi, String[] kolom,
            float[] lebarKolom, float posisiY) {
        warnaIsi(isi, "0.86 0.85 0.95");
        persegi(isi, MARGIN, posisiY, LEBAR_TABEL, TINGGI_HEADER, true);
        float x = MARGIN;
        for (int indeks = 0; indeks < kolom.length; indeks++) {
            List<String> barisHeader = bungkusTeks(kolom[indeks], kapasitasKarakter(lebarKolom[indeks]));
            for (int baris = 0; baris < barisHeader.size(); baris++) {
                teks(isi, x + PADDING_SEL, posisiY + PADDING_SEL + UKURAN_FONT + baris * TINGGI_GARIS,
                        barisHeader.get(baris), UKURAN_FONT, true, "0.24 0.31 0.42");
            }
            x += lebarKolom[indeks];
            garis(isi, x, posisiY, x, posisiY + TINGGI_HEADER);
        }
        garis(isi, MARGIN, posisiY + TINGGI_HEADER, MARGIN + LEBAR_TABEL, posisiY + TINGGI_HEADER);
        return posisiY + TINGGI_HEADER;
    }

    private static float[] hitungLebarKolom(String[] kolom, Object[][] data) {
        float[] bobot = new float[kolom.length];
        float totalBobot = 0;
        for (int indeks = 0; indeks < kolom.length; indeks++) {
            int panjang = kolom[indeks].length();
            for (Object[] baris : data) {
                if (indeks < baris.length && baris[indeks] != null) {
                    panjang = Math.max(panjang, Math.min(26, baris[indeks].toString().length()));
                }
            }
            bobot[indeks] = Math.max(8, Math.min(26, panjang));
            totalBobot += bobot[indeks];
        }
        float lebarMinimumTotal = kolom.length * 34f;
        float lebarSisa = LEBAR_TABEL - lebarMinimumTotal;
        float[] lebar = new float[kolom.length];
        for (int indeks = 0; indeks < kolom.length; indeks++) {
            lebar[indeks] = 34f + lebarSisa * bobot[indeks] / totalBobot;
        }
        return lebar;
    }

    private static List<List<String>> bungkusSel(Object[] data, float[] lebarKolom) {
        List<List<String>> sel = new ArrayList<>();
        for (int indeks = 0; indeks < lebarKolom.length; indeks++) {
            String nilai = indeks < data.length && data[indeks] != null ? data[indeks].toString() : "";
            sel.add(bungkusTeks(nilai, kapasitasKarakter(lebarKolom[indeks])));
        }
        return sel;
    }

    private static int kapasitasKarakter(float lebar) {
        return Math.max(5, (int) ((lebar - PADDING_SEL * 2) / (UKURAN_FONT * 0.56f)));
    }

    private static List<String> bungkusTeks(String teks, int kapasitas) {
        List<String> baris = new ArrayList<>();
        String sisa = teks == null ? "" : teks.trim();
        if (sisa.isEmpty()) {
            baris.add("");
            return baris;
        }
        while (sisa.length() > kapasitas) {
            int potong = sisa.lastIndexOf(' ', kapasitas);
            if (potong <= 0) potong = kapasitas;
            baris.add(sisa.substring(0, potong));
            sisa = sisa.substring(potong).trim();
        }
        baris.add(sisa);
        return baris;
    }

    private static void warnaIsi(ByteArrayOutputStream isi, String rgb) {
        tulis(isi, rgb + " rg\n");
    }

    private static void persegi(ByteArrayOutputStream isi, float x, float yAtas,
            float lebar, float tinggi, boolean isiPenuh) {
        float yBawah = TINGGI_HALAMAN - yAtas - tinggi;
        tulis(isi, String.format(Locale.ROOT, "%.2f %.2f %.2f %.2f re %s\n",
                x, yBawah, lebar, tinggi, isiPenuh ? "f" : "S"));
    }

    private static void garis(ByteArrayOutputStream isi, float x1, float y1Atas,
            float x2, float y2Atas) {
        tulis(isi, "0.78 0.82 0.88 RG 0.45 w\n");
        tulis(isi, String.format(Locale.ROOT, "%.2f %.2f m %.2f %.2f l S\n",
                x1, TINGGI_HALAMAN - y1Atas, x2, TINGGI_HALAMAN - y2Atas));
    }

    private static void teks(ByteArrayOutputStream isi, float x, float yAtas,
            String nilai, float ukuran, boolean tebal, String warna) {
        float y = TINGGI_HALAMAN - yAtas;
        tulis(isi, warna + " rg BT /" + (tebal ? "F2" : "F1") + " "
                + ukuran + " Tf 1 0 0 1 " + x + " " + y + " Tm ("
                + escape(nilai) + ") Tj ET\n");
    }

    private static String escape(String nilai) {
        byte[] bytes = (nilai == null ? "" : nilai.replace('\n', ' ').replace('\r', ' ')).getBytes(ENCODING_PDF);
        StringBuilder aman = new StringBuilder();
        for (byte nilaiByte : bytes) {
            int karakter = nilaiByte & 0xff;
            if (karakter == '(' || karakter == ')' || karakter == '\\') {
                aman.append('\\').append((char) karakter);
            } else if (karakter < 32 || karakter > 126) {
                aman.append('\\').append((char) ('0' + ((karakter >> 6) & 7)))
                        .append((char) ('0' + ((karakter >> 3) & 7)))
                        .append((char) ('0' + (karakter & 7)));
            } else {
                aman.append((char) karakter);
            }
        }
        return aman.toString();
    }

    private static void tulisPdf(List<byte[]> isiHalaman, File file) throws IOException {
        List<byte[]> objek = new ArrayList<>();
        objek.add(ascii("<< /Type /Catalog /Pages 2 0 R >>"));
        StringBuilder halaman = new StringBuilder("<< /Type /Pages /Kids [");
        for (int indeks = 0; indeks < isiHalaman.size(); indeks++) halaman.append(4 + indeks * 2).append(" 0 R ");
        objek.add(ascii(halaman.append("] /Count ").append(isiHalaman.size()).append(" >>").toString()));
        objek.add(ascii("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>"));
        objek.add(ascii("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>"));
        for (int indeks = 0; indeks < isiHalaman.size(); indeks++) {
            int nomorHalaman = 4 + indeks * 2;
            int nomorIsi = nomorHalaman + 1;
            objek.add(ascii("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 842 595] "
                    + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + nomorIsi + " 0 R >>"));
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            stream.write(ascii("<< /Length " + isiHalaman.get(indeks).length + " >>\nstream\n"));
            stream.write(isiHalaman.get(indeks));
            stream.write(ascii("endstream"));
            objek.add(stream.toByteArray());
        }
        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        pdf.write(ascii("%PDF-1.4\n"));
        List<Integer> offset = new ArrayList<>();
        for (int indeks = 0; indeks < objek.size(); indeks++) {
            offset.add(pdf.size());
            pdf.write(ascii((indeks + 1) + " 0 obj\n"));
            pdf.write(objek.get(indeks));
            pdf.write(ascii("\nendobj\n"));
        }
        int posisiXref = pdf.size();
        pdf.write(ascii("xref\n0 " + (objek.size() + 1) + "\n0000000000 65535 f \n"));
        for (int posisi : offset) pdf.write(ascii(String.format(Locale.ROOT, "%010d 00000 n \n", posisi)));
        pdf.write(ascii("trailer\n<< /Size " + (objek.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + posisiXref + "\n%%EOF"));
        try (FileOutputStream output = new FileOutputStream(file)) { pdf.writeTo(output); }
    }

    private static byte[] ascii(String teks) { return teks.getBytes(StandardCharsets.US_ASCII); }
    private static void tulis(ByteArrayOutputStream output, String teks) { output.writeBytes(ascii(teks)); }
}

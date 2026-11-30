package laundry.util;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Locale;

/** Hash SHA-256 hex, sama dengan PostgreSQL encode(sha256(convert_to(teks, 'UTF8')), 'hex'). */
public final class PasswordHasher {

    private static final String ALGORITMA = "SHA-256";

    private PasswordHasher() {
    }

    public static String hash(char[] password) {
        byte[] bytePassword = keByteUtf8(password);
        try {
            byte[] hasil = MessageDigest.getInstance(ALGORITMA).digest(bytePassword);
            return HexFormat.of().formatHex(hasil);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("Algoritma " + ALGORITMA + " tidak tersedia", exception);
        } finally {
            Arrays.fill(bytePassword, (byte) 0);
        }
    }

    /** Membandingkan dua hash hex tanpa membedakan huruf besar/kecil, waktu konstan. */
    public static boolean cocok(String hashA, String hashB) {
        if (hashA == null || hashB == null) {
            return false;
        }
        byte[] a = hashA.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.US_ASCII);
        byte[] b = hashB.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.US_ASCII);
        return MessageDigest.isEqual(a, b);
    }

    /** Mengubah char[] ke byte UTF-8 tanpa membuat String agar password tidak tertinggal. */
    private static byte[] keByteUtf8(char[] password) {
        ByteBuffer buffer = StandardCharsets.UTF_8.encode(CharBuffer.wrap(password));
        byte[] hasil = new byte[buffer.remaining()];
        buffer.get(hasil);
        if (buffer.hasArray()) {
            Arrays.fill(buffer.array(), (byte) 0);
        }
        return hasil;
    }
}

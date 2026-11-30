package laundry.dao;

import java.sql.SQLException;

/**
 * Mengenali jenis error constraint dari PostgreSQL maupun MySQL,
 * sehingga DAO tetap berjalan di kedua database.
 */
final class SqlErrorUtil {

    // PostgreSQL memakai SQLState, MySQL memakai kode error vendor.
    private static final String PG_DATA_GANDA = "23505";
    private static final String PG_DATA_MASIH_DIPAKAI = "23503";
    private static final int MYSQL_DATA_GANDA = 1062;
    private static final int MYSQL_DATA_MASIH_DIPAKAI = 1451;

    private SqlErrorUtil() {
    }

    static boolean isDataGanda(SQLException exception) {
        return PG_DATA_GANDA.equals(exception.getSQLState())
                || exception.getErrorCode() == MYSQL_DATA_GANDA;
    }

    static boolean isDataMasihDipakai(SQLException exception) {
        return PG_DATA_MASIH_DIPAKAI.equals(exception.getSQLState())
                || exception.getErrorCode() == MYSQL_DATA_MASIH_DIPAKAI;
    }
}

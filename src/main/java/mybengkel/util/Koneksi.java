package mybengkel.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Satu-satunya class yang membuka koneksi JDBC (F5, D2).
 * Konfigurasi dibaca dari db.properties: file di folder kerja diutamakan,
 * bila tidak ada dipakai yang ada di classpath.
 */
public final class Koneksi {

    private static Properties props;

    private Koneksi() {
    }

    private static synchronized Properties muat() throws SQLException {
        if (props != null) {
            return props;
        }
        Properties p = new Properties();
        Path lokal = Path.of("db.properties");
        try {
            if (Files.exists(lokal)) {
                try (InputStream in = Files.newInputStream(lokal)) {
                    p.load(in);
                }
            } else {
                try (InputStream in = Koneksi.class.getResourceAsStream("/db.properties")) {
                    if (in == null) {
                        throw new SQLException("File db.properties tidak ditemukan.");
                    }
                    p.load(in);
                }
            }
        } catch (IOException e) {
            throw new SQLException("Gagal membaca db.properties: " + e.getMessage(), e);
        }
        // properti sistem (-Ddb.url=...) menimpa file; berguna untuk pengujian
        for (String kunci : new String[]{"db.url", "db.user", "db.password"}) {
            String nilai = System.getProperty(kunci);
            if (nilai != null) {
                p.setProperty(kunci, nilai);
            }
        }
        props = p;
        return props;
    }

    /** Mengambil pesan paling dalam dari rantai exception (penyebab asli dari driver). */
    private static String penyebab(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null) {
            t = t.getCause();
        }
        String pesan = e.getMessage() == null ? t.getMessage() : e.getMessage();
        return pesan == null ? t.getClass().getSimpleName() : pesan.replace("\r", " ").replace("\n", " ");
    }

    /** Membuka koneksi baru; pemanggil wajib menutupnya (try-with-resources). */
    public static Connection getConnection() throws SQLException {
        Properties p = muat();
        String url = p.getProperty("db.url");
        try {
            return DriverManager.getConnection(url, p.getProperty("db.user"), p.getProperty("db.password", ""));
        } catch (SQLException e) {
            throw new SQLException("Tidak dapat terhubung ke database. Pastikan SQL Server berjalan (TCP/IP aktif), "
                    + "database 'sibengkel' sudah dibuat, dan db.properties (url, user, password) benar.\nDetail: " + penyebab(e), e.getSQLState(), e.getErrorCode(), e);
        }
    }
}

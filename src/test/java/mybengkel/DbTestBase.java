package mybengkel;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;


/**
 * Dasar pengujian integrasi: membuat ulang database sibengkel_test dari script SQL (SQL Server atau MySQL,
 * sesuai db.url) sebelum setiap test. Test dilewati (bukan gagal) bila database tidak dapat dihubungi.
 */
public abstract class DbTestBase {

    @BeforeEach
    void resetDatabase() throws Exception {
        String uji = System.getProperty("db.url", null);
        if (uji == null) {
            uji = bacaUrlDariClasspath();
        }
        String user = System.getProperty("db.user", "sa");
        String pass = System.getProperty("db.password", "");
        boolean sqlServer = uji.startsWith("jdbc:sqlserver");
        // koneksi administrasi: SQL Server -> database master; MySQL/MariaDB -> tanpa nama database
        String adminUrl = sqlServer
                ? uji.replace("databaseName=sibengkel_test", "databaseName=master")
                : uji.replaceFirst("/sibengkel_test", "/");
        String berkas = sqlServer ? "sibengkel_sqlserver.sql" : "sibengkel_mysql.sql";
        try (Connection c = DriverManager.getConnection(adminUrl, user, pass);
             Statement st = c.createStatement()) {
            String skrip = Files.readString(Path.of("sql", berkas)).replace("sibengkel", "sibengkel_test");
            // SQL Server: batch dipisah baris GO; MySQL: dipisah titik koma di akhir baris
            String pemisah = sqlServer ? "(?im)^\\s*GO\\s*$" : ";\\s*\\r?\\n";
            for (String perintah : skrip.split(pemisah)) {
                String p = perintah.replaceAll("(?m)^--.*$", "").trim();
                if (!p.isEmpty()) {
                    st.execute(p);
                }
            }
        } catch (SQLException e) {
            Assumptions.assumeTrue(false, "Database tidak tersedia, test integrasi dilewati: " + e.getMessage());
        }
    }

    private static String bacaUrlDariClasspath() throws Exception {
        java.util.Properties p = new java.util.Properties();
        try (var in = DbTestBase.class.getResourceAsStream("/db.properties")) {
            p.load(in);
        }
        return p.getProperty("db.url");
    }
}

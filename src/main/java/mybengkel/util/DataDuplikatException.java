package mybengkel.util;

/** Dilempar DAO bila kode/nomor unik sudah dipakai data lain. */
public class DataDuplikatException extends Exception {
    public DataDuplikatException(String pesan) {
        super(pesan);
    }
}

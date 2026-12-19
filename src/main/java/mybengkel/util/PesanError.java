package mybengkel.util;

import java.sql.SQLException;

/** Mengubah exception teknis menjadi pesan yang ramah bagi pengguna (Q1). */
public final class PesanError {

    private PesanError() {
    }

    public static String ramah(Exception e) {
        if (e instanceof SQLException) {
            SQLException s = (SQLException) e;
            int kode = s.getErrorCode();
            // 1451 = MySQL FK; 547 = SQL Server FK/CHECK
            if (kode == 1451 || kode == 547) {
                return "Data tidak dapat dihapus/diubah karena masih dipakai data lain (transaksi servis).";
            }
            // 1062 = MySQL duplikat; 2627 / 2601 = SQL Server duplikat
            if (kode == 1062 || kode == 2627 || kode == 2601) {
                return "Data duplikat: kode/nomor tersebut sudah dipakai.";
            }
            return "Kesalahan database: " + s.getMessage();
        }
        if (e instanceof NumberFormatException) {
            return "Input angka tidak valid. Isi dengan angka bulat tanpa huruf.";
        }
        return e.getMessage() == null ? "Terjadi kesalahan: " + e.getClass().getSimpleName() : e.getMessage();
    }
}

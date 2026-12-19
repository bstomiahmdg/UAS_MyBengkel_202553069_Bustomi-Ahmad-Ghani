package mybengkel.util;

/** Dilempar service bila aturan bisnis dilanggar (batas item, stok kurang, status salah). */
public class AturanBisnisException extends Exception {
    public AturanBisnisException(String pesan) {
        super(pesan);
    }
}

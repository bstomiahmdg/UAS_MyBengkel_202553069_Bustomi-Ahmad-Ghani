package mybengkel.util;

import java.text.NumberFormat;
import java.util.Locale;

/** Format angka rupiah: 1234567 -> "Rp1.234.567". */
public final class Rupiah {

    private static final Locale ID = Locale.forLanguageTag("id-ID");

    private Rupiah() {
    }

    public static String format(long nilai) {
        return "Rp" + NumberFormat.getIntegerInstance(ID).format(nilai);
    }
}

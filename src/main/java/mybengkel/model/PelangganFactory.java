package mybengkel.model;

/** Pabrik objek Pelanggan: satu tempat memilih subclass berdasarkan jenis (dipakai DAO dan form). */
public final class PelangganFactory {

    private PelangganFactory() {
    }

    /**
     * @param jenis   "REGULER" atau "MEMBER"
     * @param khusus  alamat (REGULER) atau no. member (MEMBER)
     */
    public static Pelanggan buat(String jenis, int id, String nama, String noHp, String khusus) {
        if ("MEMBER".equals(jenis)) {
            return new Member(id, nama, noHp, khusus);
        }
        if ("REGULER".equals(jenis)) {
            return new Reguler(id, nama, noHp, khusus);
        }
        throw new IllegalArgumentException("Jenis pelanggan tidak dikenal: " + jenis);
    }
}

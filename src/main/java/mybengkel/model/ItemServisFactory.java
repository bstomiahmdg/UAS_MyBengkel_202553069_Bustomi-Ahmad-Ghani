package mybengkel.model;

/** Pabrik objek ItemServis berdasarkan jenis. */
public final class ItemServisFactory {

    private ItemServisFactory() {
    }

    /**
     * @param khusus estimasi menit (JASA) atau merk (SPAREPART); boleh kosong
     */
    public static ItemServis buat(String jenis, int id, String kode, String nama,
                                  long harga, int stok, String khusus) {
        if ("JASA".equals(jenis)) {
            Integer menit = (khusus == null || khusus.isBlank()) ? null : Integer.valueOf(khusus.trim());
            return new Jasa(id, kode, nama, harga, menit);
        }
        if ("SPAREPART".equals(jenis)) {
            return new Sparepart(id, kode, nama, harga, stok, khusus);
        }
        throw new IllegalArgumentException("Jenis item tidak dikenal: " + jenis);
    }
}

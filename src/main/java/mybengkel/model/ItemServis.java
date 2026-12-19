package mybengkel.model;

/**
 * Superclass abstract untuk jasa dan sparepart (hierarki objek, F3).
 * Biaya dihitung lewat method abstract hitungBiaya() yang di-override (F4).
 */
public abstract class ItemServis {

    private int id;
    private String kode;
    private String nama;
    private long harga;
    private int stok;

    protected ItemServis() {
    }

    protected ItemServis(int id, String kode, String nama, long harga, int stok) {
        setId(id);
        setKode(kode);
        setNama(nama);
        setHarga(harga);
        setStok(stok);
    }

    // ---------- aturan bisnis: di-override subclass (F4) ----------

    public abstract String getJenis();

    /** Biaya untuk sejumlah unit (jasa: tarif x kali; sparepart: harga + ongkos pasang). */
    public abstract long hitungBiaya(int jumlah);

    /** True bila item mengurangi stok saat servis dibuat. */
    public abstract boolean isMemakaiStok();

    /** Masa garansi (hari) yang dicetak di nota. */
    public abstract int getGaransiHari();

    /** Overloading (F1): biaya setelah diskon persen. */
    public final long hitungBiaya(int jumlah, int persenDiskon) {
        if (persenDiskon < 0 || persenDiskon > 100) {
            throw new IllegalArgumentException("Diskon harus 0-100 persen.");
        }
        return hitungBiaya(jumlah) * (100 - persenDiskon) / 100;
    }

    // ---------- kolom khusus subclass (hook, default null) ----------

    public String getMerk() {
        return null;
    }

    public Integer getEstimasiMenit() {
        return null;
    }

    // ---------- getter / setter (F2) ----------

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID tidak boleh negatif.");
        }
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException("Kode item tidak boleh kosong.");
        }
        if (!kode.trim().matches("[A-Za-z0-9-]{2,20}")) {
            throw new IllegalArgumentException("Kode item hanya huruf, angka, dan '-' (2-20 karakter).");
        }
        this.kode = kode.trim().toUpperCase();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama item tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public long getHarga() {
        return harga;
    }

    public void setHarga(long harga) {
        if (harga <= 0) {
            throw new IllegalArgumentException("Harga harus lebih dari 0.");
        }
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}

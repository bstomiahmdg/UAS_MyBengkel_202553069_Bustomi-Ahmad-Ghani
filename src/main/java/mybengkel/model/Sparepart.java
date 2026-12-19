package mybengkel.model;

/** Sparepart: memakai stok, ada ongkos pasang Rp5.000 per unit, garansi 30 hari. */
public class Sparepart extends ItemServis {

    public static final long ONGKOS_PASANG = 5_000L;

    private String merk;

    public Sparepart() {
        super();
    }

    public Sparepart(int id, String kode, String nama, long harga, int stok, String merk) {
        super(id, kode, nama, harga, stok);
        setMerk(merk);
    }

    @Override
    public String getJenis() {
        return "SPAREPART";
    }

    @Override
    public long hitungBiaya(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
        return (getHarga() + ONGKOS_PASANG) * jumlah;
    }

    @Override
    public boolean isMemakaiStok() {
        return true;
    }

    @Override
    public int getGaransiHari() {
        return 30;
    }

    @Override
    public String getMerk() {
        return merk;
    }

    public void setMerk(String merk) {
        this.merk = (merk == null || merk.isBlank()) ? null : merk.trim();
    }
}

package mybengkel.model;

/**
 * Baris item pada nota servis.
 * COMPOSITION: konstruktor package-private, hanya Servis yang dapat membuatnya,
 * sehingga DetailServis tidak dapat hidup tanpa Servis.
 */
public class DetailServis {

    private int id;
    private final ItemServis item;     // referensi bertipe superclass (upcasting)
    private final int jumlah;
    private final long hargaSatuan;    // snapshot harga saat transaksi
    private final long subtotal;       // hasil item.hitungBiaya(jumlah)

    /** Dibuat baru: subtotal dihitung polimorfis oleh item. */
    DetailServis(ItemServis item, int jumlah) {
        if (item == null) {
            throw new IllegalArgumentException("Item wajib dipilih.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
        this.item = item;
        this.jumlah = jumlah;
        this.hargaSatuan = item.getHarga();
        this.subtotal = item.hitungBiaya(jumlah);   // dynamic binding
    }

    /** Dimuat dari database: nilai tersimpan dipakai apa adanya. */
    DetailServis(int id, ItemServis item, int jumlah, long hargaSatuan, long subtotal) {
        this.id = id;
        this.item = item;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
        this.subtotal = subtotal;
    }

    public int getId() {
        return id;
    }

    public ItemServis getItem() {
        return item;
    }

    public int getJumlah() {
        return jumlah;
    }

    public long getHargaSatuan() {
        return hargaSatuan;
    }

    public long getSubtotal() {
        return subtotal;
    }
}

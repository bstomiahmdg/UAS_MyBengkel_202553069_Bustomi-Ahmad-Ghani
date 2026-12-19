package mybengkel.model;

/**
 * Superclass abstract untuk semua pelanggan bengkel (hierarki aktor, F3).
 * Seluruh atribut private (F2); setter menolak nilai tidak sah dengan
 * IllegalArgumentException.
 */
public abstract class Pelanggan {

    private int id;
    private String nama;
    private String noHp;

    /** Constructor kosong (dipakai DAO saat mengisi objek dari ResultSet). */
    protected Pelanggan() {
    }

    /** Constructor berparameter (F1). */
    protected Pelanggan(int id, String nama, String noHp) {
        setId(id);
        setNama(nama);
        setNoHp(noHp);
    }

    // ---------- aturan bisnis: wajib di-override subclass (F4) ----------

    /** Kode jenis pelanggan sesuai kolom pelanggan.jenis. */
    public abstract String getJenis();

    /** Persentase diskon dari total biaya servis. */
    public abstract int getPersenDiskon();

    /** Batas total unit item (jasa + sparepart) dalam satu nota servis. */
    public abstract int getBatasItem();

    // ---------- kolom khusus subclass (hook, default null) ----------

    public String getAlamat() {
        return null;
    }

    public String getNoMember() {
        return null;
    }

    // ---------- getter / setter (encapsulation, F2) ----------

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID tidak boleh negatif.");
        }
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama pelanggan tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        if (noHp == null || !noHp.trim().matches("\\+?[0-9]{8,15}")) {
            throw new IllegalArgumentException("No. HP harus berupa angka 8-15 digit.");
        }
        this.noHp = noHp.trim();
    }

    @Override
    public String toString() {
        return nama + " (" + getJenis() + ")";
    }
}

package mybengkel.model;

/** Pelanggan biasa: tanpa diskon, batas 5 unit per nota. */
public class Reguler extends Pelanggan {

    private String alamat;

    public Reguler() {
        super();
    }

    public Reguler(int id, String nama, String noHp, String alamat) {
        super(id, nama, noHp);          // super(...) -> F3
        setAlamat(alamat);
    }

    @Override
    public String getJenis() {
        return "REGULER";
    }

    @Override
    public int getPersenDiskon() {
        return 0;
    }

    @Override
    public int getBatasItem() {
        return 5;
    }

    @Override
    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        // alamat boleh kosong; disimpan null agar kolom DB bersih
        this.alamat = (alamat == null || alamat.isBlank()) ? null : alamat.trim();
    }
}

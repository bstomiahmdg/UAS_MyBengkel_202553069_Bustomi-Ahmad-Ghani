package mybengkel.model;

/** Jasa servis: tidak memakai stok, garansi 7 hari. */
public class Jasa extends ItemServis {

    private Integer estimasiMenit;

    public Jasa() {
        super();
    }

    public Jasa(int id, String kode, String nama, long harga, Integer estimasiMenit) {
        super(id, kode, nama, harga, 0);   // jasa tidak punya stok
        setEstimasiMenit(estimasiMenit);
    }

    @Override
    public String getJenis() {
        return "JASA";
    }

    @Override
    public long hitungBiaya(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
        return getHarga() * jumlah;
    }

    @Override
    public boolean isMemakaiStok() {
        return false;
    }

    @Override
    public int getGaransiHari() {
        return 7;
    }

    @Override
    public Integer getEstimasiMenit() {
        return estimasiMenit;
    }

    public void setEstimasiMenit(Integer estimasiMenit) {
        if (estimasiMenit != null && estimasiMenit <= 0) {
            throw new IllegalArgumentException("Estimasi menit harus lebih dari 0.");
        }
        this.estimasiMenit = estimasiMenit;
    }
}

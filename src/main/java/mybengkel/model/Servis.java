package mybengkel.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Header transaksi servis.
 * - Association  : petugas (Petugas mencatat banyak Servis)
 * - Aggregation  : pelanggan (Pelanggan tetap ada walau Servis dihapus)
 * - Composition  : daftar DetailServis (dibuat dan dimiliki Servis)
 */
public class Servis {

    private int id;
    private String noServis;
    private LocalDate tanggal;
    private Pelanggan pelanggan;
    private Petugas petugas;
    private String noPolisi;
    private String keluhan;
    private StatusServis status = StatusServis.DIPROSES;
    private LocalDate tglSelesai;
    private final List<DetailServis> details = new ArrayList<>();

    public Servis() {
    }

    public Servis(LocalDate tanggal, Pelanggan pelanggan, Petugas petugas, String noPolisi, String keluhan) {
        setTanggal(tanggal);
        setPelanggan(pelanggan);
        setPetugas(petugas);
        setNoPolisi(noPolisi);
        setKeluhan(keluhan);
    }

    // ---------- composition: pembuatan detail ----------

    /** Tambah item baru; subtotal dihitung polimorfis. Item yang sama tidak boleh dua kali. */
    public DetailServis tambahDetail(ItemServis item, int jumlah) {
        cekBelumAda(item);
        DetailServis d = new DetailServis(item, jumlah);
        details.add(d);
        return d;
    }

    /** Overloading (F1): dipakai DAO untuk memuat detail tersimpan dari database. */
    public DetailServis tambahDetail(int idDetail, ItemServis item, int jumlah, long hargaSatuan, long subtotal) {
        DetailServis d = new DetailServis(idDetail, item, jumlah, hargaSatuan, subtotal);
        details.add(d);
        return d;
    }

    public void hapusDetail(ItemServis item) {
        details.removeIf(d -> d.getItem().getId() == item.getId());
    }

    private void cekBelumAda(ItemServis item) {
        if (item == null) {
            throw new IllegalArgumentException("Item wajib dipilih.");
        }
        for (DetailServis d : details) {
            if (d.getItem().getId() == item.getId()) {
                throw new IllegalArgumentException("Item '" + item.getNama() + "' sudah ada di nota ini.");
            }
        }
    }

    // ---------- perhitungan ----------

    /** Total biaya: loop atas detail, tiap detail dihitung oleh subclass ItemServis-nya. */
    public long getTotalBiaya() {
        long total = 0;
        for (DetailServis d : details) {
            total += d.getSubtotal();
        }
        return total;
    }

    /** Diskon ditentukan subclass Pelanggan lewat getPersenDiskon() (dynamic binding). */
    public long getDiskon() {
        return pelanggan == null ? 0 : getTotalBiaya() * pelanggan.getPersenDiskon() / 100;
    }

    public long getTotalBayar() {
        return getTotalBiaya() - getDiskon();
    }

    /** Total unit seluruh baris (dibandingkan dengan batas item pelanggan). */
    public int getTotalUnit() {
        int unit = 0;
        for (DetailServis d : details) {
            unit += d.getJumlah();
        }
        return unit;
    }

    // ---------- perubahan status ----------

    public void selesaikan(LocalDate tglSelesai) {
        if (status != StatusServis.DIPROSES) {
            throw new IllegalStateException("Hanya servis berstatus DIPROSES yang dapat diselesaikan.");
        }
        this.status = StatusServis.SELESAI;
        this.tglSelesai = tglSelesai;
    }

    public void batalkan() {
        if (status != StatusServis.DIPROSES) {
            throw new IllegalStateException("Hanya servis berstatus DIPROSES yang dapat dibatalkan.");
        }
        this.status = StatusServis.BATAL;
    }

    // ---------- getter / setter (F2) ----------

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNoServis() {
        return noServis;
    }

    public void setNoServis(String noServis) {
        this.noServis = noServis;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal servis wajib diisi.");
        }
        this.tanggal = tanggal;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan wajib dipilih.");
        }
        this.pelanggan = pelanggan;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public void setPetugas(Petugas petugas) {
        if (petugas == null) {
            throw new IllegalArgumentException("Petugas wajib ada.");
        }
        this.petugas = petugas;
    }

    public String getNoPolisi() {
        return noPolisi;
    }

    public void setNoPolisi(String noPolisi) {
        if (noPolisi == null || noPolisi.isBlank()) {
            throw new IllegalArgumentException("Nomor polisi tidak boleh kosong.");
        }
        String np = noPolisi.trim().toUpperCase().replaceAll("\\s+", " ");
        if (!np.matches("[A-Z]{1,2} ?[0-9]{1,4} ?[A-Z]{0,3}")) {
            throw new IllegalArgumentException("Format nomor polisi tidak valid (contoh: K 1234 AB).");
        }
        this.noPolisi = np;
    }

    public String getKeluhan() {
        return keluhan;
    }

    public void setKeluhan(String keluhan) {
        this.keluhan = (keluhan == null || keluhan.isBlank()) ? null : keluhan.trim();
    }

    public StatusServis getStatus() {
        return status;
    }

    public void setStatus(StatusServis status) {
        this.status = status;
    }

    public LocalDate getTglSelesai() {
        return tglSelesai;
    }

    public void setTglSelesai(LocalDate tglSelesai) {
        this.tglSelesai = tglSelesai;
    }

    public List<DetailServis> getDetails() {
        return Collections.unmodifiableList(details);
    }
}

package mybengkel.service;

import java.sql.SQLException;
import java.time.LocalDate;

import mybengkel.dao.ItemServisDao;
import mybengkel.dao.ServisDao;
import mybengkel.model.DetailServis;
import mybengkel.model.ItemServis;
import mybengkel.model.Servis;
import mybengkel.util.AturanBisnisException;

/**
 * Aturan bisnis transaksi servis (D4). Form hanya memanggil class ini;
 * penyimpanan atomik dilakukan ServisDao.
 */
public class ServisService {

    private final ServisDao servisDao;
    private final ItemServisDao itemDao;

    public ServisService() {
        this(new ServisDao(), new ItemServisDao());
    }

    public ServisService(ServisDao servisDao, ItemServisDao itemDao) {
        this.servisDao = servisDao;
        this.itemDao = itemDao;
    }

    /**
     * Memeriksa aturan lalu menyimpan nota baru.
     * Aturan: minimal 1 item; total unit tidak melebihi batas pelanggan; stok sparepart cukup.
     */
    public Servis simpanServis(Servis s) throws AturanBisnisException, SQLException {
        if (s.getDetails().isEmpty()) {
            throw new AturanBisnisException("Nota harus berisi minimal satu item.");
        }
        int batas = s.getPelanggan().getBatasItem();               // dynamic binding
        if (s.getTotalUnit() > batas) {
            throw new AturanBisnisException("Total unit item (" + s.getTotalUnit() + ") melebihi batas "
                    + batas + " unit untuk pelanggan " + s.getPelanggan().getJenis() + ".");
        }
        for (DetailServis d : s.getDetails()) {
            if (d.getItem().isMemakaiStok()) {                      // dynamic binding, tanpa if jenis
                ItemServis terbaru = itemDao.cariById(d.getItem().getId());
                if (terbaru == null) {
                    throw new AturanBisnisException("Item '" + d.getItem().getNama() + "' tidak ditemukan.");
                }
                if (terbaru.getStok() < d.getJumlah()) {
                    throw new AturanBisnisException("Stok '" + terbaru.getNama() + "' tidak cukup (tersisa "
                            + terbaru.getStok() + ", diminta " + d.getJumlah() + ").");
                }
            }
        }
        servisDao.simpan(s);
        return s;
    }

    /** Menandai nota SELESAI pada tanggal tertentu. */
    public Servis selesaikanServis(int servisId, LocalDate tanggal) throws AturanBisnisException, SQLException {
        Servis s = muatAtauGagal(servisId);
        try {
            s.selesaikan(tanggal);
        } catch (IllegalStateException e) {
            throw new AturanBisnisException(e.getMessage());
        }
        servisDao.perbaruiStatus(s);
        return s;
    }

    /** Membatalkan nota dan mengembalikan stok sparepart. */
    public Servis batalkanServis(int servisId) throws AturanBisnisException, SQLException {
        Servis s = muatAtauGagal(servisId);
        try {
            s.batalkan();
        } catch (IllegalStateException e) {
            throw new AturanBisnisException(e.getMessage());
        }
        servisDao.perbaruiStatus(s);
        return s;
    }

    private Servis muatAtauGagal(int id) throws AturanBisnisException, SQLException {
        Servis s = servisDao.cariById(id);
        if (s == null) {
            throw new AturanBisnisException("Nota servis tidak ditemukan.");
        }
        return s;
    }
}

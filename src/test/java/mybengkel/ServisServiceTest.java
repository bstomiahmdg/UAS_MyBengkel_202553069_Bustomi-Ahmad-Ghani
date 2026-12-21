package mybengkel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import mybengkel.dao.ItemServisDao;
import mybengkel.dao.PelangganDao;
import mybengkel.dao.ServisDao;
import mybengkel.model.ItemServis;
import mybengkel.model.Petugas;
import mybengkel.model.Servis;
import mybengkel.model.Sparepart;
import mybengkel.model.StatusServis;
import mybengkel.service.ServisService;
import mybengkel.util.AturanBisnisException;
import mybengkel.util.Koneksi;

class ServisServiceTest extends DbTestBase {

    private final ServisService service = new ServisService();
    private final ServisDao servisDao = new ServisDao();
    private final ItemServisDao itemDao = new ItemServisDao();
    private final PelangganDao pelangganDao = new PelangganDao();
    private final Petugas admin = new Petugas(1, "admin", null, "Admin Bengkel");

    private ItemServis item(String kode) throws SQLException {
        return itemDao.cari(kode).get(0);
    }

    private int stok(String kode) throws SQLException {
        return item(kode).getStok();
    }

    @Test
    void simpanMenyimpanHeaderDetailDanMengurangiStok() throws Exception {
        int stokAwal = stok("SP-001");
        Servis s = new Servis(LocalDate.of(2026, 12, 10), pelangganDao.cariById(1), admin, "K 1111 AA", "Ganti oli");
        s.tambahDetail(item("JS-001"), 1);
        s.tambahDetail(item("SP-001"), 2);
        service.simpanServis(s);

        Servis dbS = servisDao.cariByNo("SRV-20261210-001");
        assertEquals(2, dbS.getDetails().size());
        assertEquals(20_000 + 2 * 60_000, dbS.getTotalBiaya());
        assertEquals(stokAwal - 2, stok("SP-001"));
        assertEquals(StatusServis.DIPROSES, dbS.getStatus());
    }

    @Test
    void memberMendapatDiskonSepuluhPersen() throws Exception {
        Servis s = new Servis(LocalDate.of(2026, 12, 11), pelangganDao.cariById(4), admin, "K 2222 BB", null);
        s.tambahDetail(item("JS-003"), 1);            // 80.000
        service.simpanServis(s);
        Servis dbS = servisDao.cariById(s.getId());
        assertEquals(8_000, dbS.getDiskon());
        assertEquals(72_000, dbS.getTotalBayar());
    }

    @Test
    void melebihiBatasItemRegulerDitolak() throws Exception {
        Servis s = new Servis(LocalDate.of(2026, 12, 12), pelangganDao.cariById(1), admin, "K 3333 CC", null);
        s.tambahDetail(item("SP-003"), 6);            // reguler maksimal 5 unit
        AturanBisnisException e = assertThrows(AturanBisnisException.class, () -> service.simpanServis(s));
        assertTrue(e.getMessage().contains("melebihi batas 5"));
    }

    @Test
    void memberBolehSampaiSepuluhUnit() throws Exception {
        Servis s = new Servis(LocalDate.of(2026, 12, 12), pelangganDao.cariById(4), admin, "K 3333 CC", null);
        s.tambahDetail(item("SP-003"), 10);
        service.simpanServis(s);
        assertEquals(30 - 2 - 10, stok("SP-003"));
    }

    @Test
    void stokTidakCukupDitolakDanStokTetap() throws Exception {
        Servis s2 = new Servis(LocalDate.of(2026, 12, 12), pelangganDao.cariById(4), admin, "K 4444 DD", null);
        ItemServis habis = item("SP-005");
        habis.setStok(2);                                  // stok hanya 2, diminta 3
        itemDao.ubah(habis);
        s2.tambahDetail(item("SP-005"), 3);
        AturanBisnisException e = assertThrows(AturanBisnisException.class, () -> service.simpanServis(s2));
        assertTrue(e.getMessage().contains("tidak cukup"));
        assertEquals(2, stok("SP-005"));
    }

    @Test
    void kegagalanDiTengahTransaksiMelakukanRollback() throws Exception {
        int stokAwal = stok("SP-001");
        Servis s = new Servis(LocalDate.of(2026, 12, 13), pelangganDao.cariById(4), admin, "K 5555 EE", null);
        s.tambahDetail(item("SP-001"), 1);                                 // sukses, stok berkurang dulu
        s.tambahDetail(new Sparepart(9999, "SP-XXX", "Tidak ada", 1000, 5, null), 1);   // FK gagal
        assertThrows(SQLException.class, () -> servisDao.simpan(s));       // lewati service agar sampai DB
        assertEquals(stokAwal, stok("SP-001"));
        assertEquals(null, servisDao.cariByNo("SRV-20261213-001"));
        try (var c = Koneksi.getConnection(); var rs = c.createStatement().executeQuery("SELECT COUNT(*) FROM servis")) {
            rs.next();
            assertEquals(3, rs.getInt(1));
        }
    }

    @Test
    void batalkanMengembalikanStok() throws Exception {
        int awal = stok("SP-003");
        service.batalkanServis(3);                         // servis contoh 3 (DIPROSES) memakai 2x SP-003
        assertEquals(awal + 2, stok("SP-003"));
        assertEquals(StatusServis.BATAL, servisDao.cariById(3).getStatus());
    }

    @Test
    void selesaikanDanStatusTidakBisaDiulang() throws Exception {
        service.selesaikanServis(3, LocalDate.of(2026, 12, 6));
        Servis s = servisDao.cariById(3);
        assertEquals(StatusServis.SELESAI, s.getStatus());
        assertEquals(LocalDate.of(2026, 12, 6), s.getTglSelesai());
        assertThrows(AturanBisnisException.class, () -> service.selesaikanServis(3, LocalDate.now()));
        assertThrows(AturanBisnisException.class, () -> service.batalkanServis(3));
    }

    @Test
    void filterGabunganStatusDanTanggal() throws Exception {
        assertEquals(3, servisDao.cariSemua().size());
        assertEquals(1, servisDao.cari("", "DIPROSES", null, null).size());
        assertEquals(2, servisDao.cari("", "SELESAI", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 4)).size());
        assertEquals(1, servisDao.cari("Siti", "SEMUA", null, null).size());
    }
}

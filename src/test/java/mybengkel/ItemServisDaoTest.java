package mybengkel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import mybengkel.dao.ItemServisDao;
import mybengkel.model.ItemServis;
import mybengkel.model.Jasa;
import mybengkel.model.Sparepart;
import mybengkel.util.DataDuplikatException;

class ItemServisDaoTest extends DbTestBase {

    private final ItemServisDao dao = new ItemServisDao();

    @Test
    void simpanSparepartDanJasa() throws Exception {
        Sparepart s = new Sparepart(0, "sp-100", "Kabel gas", 30_000, 12, "Honda");
        dao.simpan(s);
        assertTrue(s.getId() > 0);
        assertEquals("SP-100", dao.cariById(s.getId()).getKode());   // kode dinormalkan huruf besar
        Jasa j = new Jasa(0, "JS-100", "Cuci motor", 15_000, null);
        dao.simpan(j);
        assertEquals(0, dao.cariById(j.getId()).getStok());
    }

    @Test
    void kodeDuplikatDitolak() {
        Sparepart s = new Sparepart(0, "SP-001", "Duplikat", 10_000, 1, null);
        assertThrows(DataDuplikatException.class, () -> dao.simpan(s));
    }

    @Test
    void pencarianKodeNamaDanJenis() throws Exception {
        assertEquals(1, dao.cari("busi").size());
        assertEquals(5, dao.cari("", "JASA").size());
        assertEquals(5, dao.cari("", "SPAREPART").size());
        assertEquals(10, dao.cariSemua().size());
    }

    @Test
    void ubahDanHapus() throws Exception {
        ItemServis i = dao.cari("SP-003").get(0);
        i.setHarga(27_000);
        dao.ubah(i);
        assertEquals(27_000, dao.cariById(i.getId()).getHarga());
        Sparepart baru = new Sparepart(0, "SP-999", "Sementara", 1_000, 1, null);
        dao.simpan(baru);
        dao.hapus(baru.getId());
        assertEquals(null, dao.cariById(baru.getId()));
    }
}

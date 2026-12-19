package mybengkel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;

import mybengkel.dao.PelangganDao;
import mybengkel.model.Member;
import mybengkel.model.Pelanggan;
import mybengkel.model.Reguler;
import mybengkel.util.DataDuplikatException;

class PelangganDaoTest extends DbTestBase {

    private final PelangganDao dao = new PelangganDao();

    @Test
    void simpanDanCariPelanggan() throws Exception {
        Reguler baru = new Reguler(0, "Tono Wijaya", "081200000001", "Demak");
        dao.simpan(baru);
        assertTrue(baru.getId() > 0);
        List<Pelanggan> hasil = dao.cari("Tono Wijaya");
        assertEquals(1, hasil.size());
        assertEquals("REGULER", hasil.get(0).getJenis());
    }

    @Test
    void cariOverloadingDenganFilterJenis() throws Exception {
        assertEquals(3, dao.cari("", "MEMBER").size());
        assertEquals(3, dao.cari("", "REGULER").size());
        assertEquals(6, dao.cari("").size());
    }

    @Test
    void noHpDuplikatDitolak() {
        Reguler dobel = new Reguler(0, "Orang Lain", "081234567890", null);
        assertThrows(DataDuplikatException.class, () -> dao.simpan(dobel));
    }

    @Test
    void ubahDanHapus() throws Exception {
        Member m = new Member(0, "Member Baru", "081200000002", "MBR-010");
        dao.simpan(m);
        m.setNama("Member Diubah");
        dao.ubah(m);
        assertEquals("Member Diubah", dao.cariById(m.getId()).getNama());
        dao.hapus(m.getId());
        assertEquals(null, dao.cariById(m.getId()));
    }

    @Test
    void hapusPelangganYangPunyaServisGagalDenganFk() {
        SQLException e = assertThrows(SQLException.class, () -> dao.hapus(1));
        assertTrue(e.getErrorCode() == 1451 || e.getErrorCode() == 547);   // FK: MySQL 1451 / SQL Server 547
    }
}

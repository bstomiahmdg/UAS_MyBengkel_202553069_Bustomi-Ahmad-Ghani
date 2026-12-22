package mybengkel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import mybengkel.model.ItemServis;
import mybengkel.model.Jasa;
import mybengkel.model.Member;
import mybengkel.model.Pelanggan;
import mybengkel.model.Petugas;
import mybengkel.model.Reguler;
import mybengkel.model.Servis;
import mybengkel.model.Sparepart;
import mybengkel.model.StatusServis;

/** Uji unit tanpa database: F1-F4 (constructor, overloading, encapsulation, polymorphism). */
class ModelTest {

    private final Petugas petugas = new Petugas(1, "admin", null, "Admin");

    @Test
    void constructorKosongDanBerparameter() {
        Reguler kosong = new Reguler();
        assertEquals(0, kosong.getId());
        Reguler isi = new Reguler(1, "Budi", "081234567890", "Kudus");
        assertEquals("Budi", isi.getNama());
    }

    @Test
    void setterMenolakNilaiTidakSah() {
        Reguler p = new Reguler();
        assertThrows(IllegalArgumentException.class, () -> p.setNama("  "));
        assertThrows(IllegalArgumentException.class, () -> p.setNoHp("abc"));
        Sparepart s = new Sparepart();
        assertThrows(IllegalArgumentException.class, () -> s.setStok(-1));
        assertThrows(IllegalArgumentException.class, () -> s.setHarga(0));
        assertThrows(IllegalArgumentException.class, () -> s.setKode(""));
        assertThrows(IllegalArgumentException.class, () -> new Member(1, "A", "081234567890", "XYZ"));
    }

    @Test
    void overridingAturanPelanggan() {
        List<Pelanggan> daftar = List.of(new Reguler(1, "A", "081234567890", null),
                new Member(2, "B", "081234567891", "MBR-001"));
        assertEquals(0, daftar.get(0).getPersenDiskon());
        assertEquals(5, daftar.get(0).getBatasItem());
        assertEquals(10, daftar.get(1).getPersenDiskon());
        assertEquals(10, daftar.get(1).getBatasItem());
    }

    @Test
    void overridingBiayaItemDanOverloading() {
        ItemServis jasa = new Jasa(1, "JS-001", "Ganti oli", 20_000, 15);
        ItemServis spare = new Sparepart(2, "SP-001", "Oli", 55_000, 10, "Yamalube");
        assertEquals(40_000, jasa.hitungBiaya(2));
        assertEquals(120_000, spare.hitungBiaya(2));               // (55.000 + 5.000) x 2
        assertEquals(108_000, spare.hitungBiaya(2, 10));           // overloading dengan diskon 10%
        assertFalse(jasa.isMemakaiStok());
        assertTrue(spare.isMemakaiStok());
        assertThrows(IllegalArgumentException.class, () -> jasa.hitungBiaya(0));
    }

    @Test
    void totalServisMemakaiPolimorfisme() {
        Servis s = new Servis(LocalDate.of(2026, 12, 1), new Member(1, "B", "081234567891", "MBR-001"),
                petugas, "k 1234 ab", null);
        s.tambahDetail(new Jasa(1, "JS-001", "Ganti oli", 20_000, null), 1);
        s.tambahDetail(new Sparepart(2, "SP-001", "Oli", 55_000, 10, null), 1);
        assertEquals("K 1234 AB", s.getNoPolisi());
        assertEquals(80_000, s.getTotalBiaya());
        assertEquals(8_000, s.getDiskon());
        assertEquals(72_000, s.getTotalBayar());
        assertEquals(2, s.getTotalUnit());
    }

    @Test
    void itemSamaTidakBolehDuaKaliDanStatusTerkunci() {
        Servis s = new Servis(LocalDate.now(), new Reguler(1, "A", "081234567890", null), petugas, "K 1 A", null);
        ItemServis jasa = new Jasa(1, "JS-001", "Ganti oli", 20_000, null);
        s.tambahDetail(jasa, 1);
        assertThrows(IllegalArgumentException.class, () -> s.tambahDetail(jasa, 1));
        s.selesaikan(LocalDate.now());
        assertEquals(StatusServis.SELESAI, s.getStatus());
        assertThrows(IllegalStateException.class, s::batalkan);
    }

    @Test
    void nomorPolisiTidakValidDitolak() {
        Servis s = new Servis();
        assertThrows(IllegalArgumentException.class, () -> s.setNoPolisi("1234"));
        assertThrows(IllegalArgumentException.class, () -> s.setNoPolisi(""));
    }
}

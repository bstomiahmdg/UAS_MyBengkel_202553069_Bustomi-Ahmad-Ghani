package mybengkel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

import mybengkel.dao.LaporanDao;
import mybengkel.dao.ServisDao;
import mybengkel.report.PdfLaporan;
import mybengkel.report.RekapPelanggan;

class LaporanTest extends DbTestBase {

    private final LaporanDao laporanDao = new LaporanDao();

    @Test
    void rekapPeriodeMenjumlahPerPelanggan() throws Exception {
        List<RekapPelanggan> r = laporanDao.rekapPeriode(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));
        assertEquals(3, r.size());
        RekapPelanggan agus = r.get(0);                 // urut total biaya terbesar
        assertEquals("Agus Prasetyo", agus.nama());
        assertEquals(160_000, agus.totalBiaya());
        assertEquals(16_000, agus.totalDiskon());
        assertEquals(144_000, agus.totalBayar());
        assertEquals(4, agus.jumlahItem());
    }

    @Test
    void rekapMengikutiFilterTanggal() throws Exception {
        assertEquals(1, laporanDao.rekapPeriode(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 2)).size());
        assertEquals(0, laporanDao.rekapPeriode(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31)).size());
    }

    @Test
    void pdfNotaBerisiDataTransaksi() throws Exception {
        byte[] pdf = PdfLaporan.notaServis(new ServisDao().cariByNo("SRV-20261203-001"));
        try (PDDocument doc = PDDocument.load(pdf)) {
            String teks = new PDFTextStripper().getText(doc);
            assertTrue(teks.contains("SRV-20261203-001"));
            assertTrue(teks.contains("Siti Aminah"));
            assertTrue(teks.contains("112.500"));        // total bayar setelah diskon 10%
        }
    }

    @Test
    void pdfRekapBerisiTotal() throws Exception {
        LocalDate a = LocalDate.of(2026, 12, 1);
        LocalDate b = LocalDate.of(2026, 12, 31);
        byte[] pdf = PdfLaporan.rekap(laporanDao.rekapPeriode(a, b), a, b);
        try (PDDocument doc = PDDocument.load(pdf)) {
            String teks = new PDFTextStripper().getText(doc);
            assertTrue(teks.contains("REKAP SERVIS PER PERIODE"));
            assertTrue(teks.contains("365.000"));         // 80.000 + 125.000 + 160.000
        }
    }
}

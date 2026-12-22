package mybengkel.report;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import mybengkel.model.DetailServis;
import mybengkel.model.Servis;
import mybengkel.util.Rupiah;

/** Pembuat PDF laporan memakai OpenPDF: L1 nota servis dan L2 rekap periode. */
public final class PdfLaporan {

    private static final Font JUDUL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15);
    private static final Font TEBAL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
    private static final Font BIASA = FontFactory.getFont(FontFactory.HELVETICA, 10);
    private static final Font KECIL = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8);
    private static final DateTimeFormatter TGL =
            DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("id-ID"));

    private PdfLaporan() {
    }

    /** L1: nota servis (header + detail), hasil berupa byte PDF. */
    public static byte[] notaServis(Servis s) {
        return buat(doc -> {
            kepala(doc, "NOTA SERVIS");

            PdfPTable h = new PdfPTable(new float[]{1.3f, 3f, 1.3f, 3f});
            h.setWidthPercentage(100);
            baris(h, "No. Servis", s.getNoServis(), "Tanggal", s.getTanggal().format(TGL));
            baris(h, "Pelanggan", s.getPelanggan().getNama() + " (" + s.getPelanggan().getJenis() + ")",
                    "No. Polisi", s.getNoPolisi());
            baris(h, "Petugas", s.getPetugas().getNama(), "Status", s.getStatus().name());
            baris(h, "Keluhan", s.getKeluhan() == null ? "-" : s.getKeluhan(), "Selesai",
                    s.getTglSelesai() == null ? "-" : s.getTglSelesai().format(TGL));
            h.setSpacingAfter(10);
            doc.add(h);

            PdfPTable t = new PdfPTable(new float[]{0.6f, 1.3f, 3.2f, 0.8f, 1.7f, 1.8f, 1.2f});
            t.setWidthPercentage(100);
            for (String k : new String[]{"No", "Kode", "Item", "Jml", "Harga satuan", "Subtotal", "Garansi"}) {
                t.addCell(sel(k, TEBAL, Element.ALIGN_CENTER, true));
            }
            int no = 1;
            for (DetailServis d : s.getDetails()) {
                t.addCell(sel(String.valueOf(no++), BIASA, Element.ALIGN_CENTER, false));
                t.addCell(sel(d.getItem().getKode(), BIASA, Element.ALIGN_LEFT, false));
                t.addCell(sel(d.getItem().getNama(), BIASA, Element.ALIGN_LEFT, false));
                t.addCell(sel(String.valueOf(d.getJumlah()), BIASA, Element.ALIGN_CENTER, false));
                t.addCell(sel(Rupiah.format(d.getHargaSatuan()), BIASA, Element.ALIGN_RIGHT, false));
                t.addCell(sel(Rupiah.format(d.getSubtotal()), BIASA, Element.ALIGN_RIGHT, false));
                t.addCell(sel(d.getItem().getGaransiHari() + " hr", BIASA, Element.ALIGN_CENTER, false));
            }
            doc.add(t);

            PdfPTable total = new PdfPTable(new float[]{6f, 2f});
            total.setWidthPercentage(100);
            total.setSpacingBefore(8);
            ringkasan(total, "Total biaya", Rupiah.format(s.getTotalBiaya()), false);
            ringkasan(total, "Diskon " + s.getPelanggan().getPersenDiskon() + "%", "- " + Rupiah.format(s.getDiskon()), false);
            ringkasan(total, "TOTAL BAYAR", Rupiah.format(s.getTotalBayar()), true);
            doc.add(total);

            Paragraph p = new Paragraph("Sparepart dikenai ongkos pasang Rp5.000 per unit. "
                    + "Garansi berlaku sejak tanggal servis selesai.", KECIL);
            p.setSpacingBefore(14);
            doc.add(p);
        });
    }

    /** L2: rekap servis per pelanggan pada periode. */
    public static byte[] rekap(List<RekapPelanggan> data, LocalDate dari, LocalDate sampai) {
        return buat(doc -> {
            kepala(doc, "REKAP SERVIS PER PERIODE");
            Paragraph per = new Paragraph("Periode: " + dari.format(TGL) + " s.d. " + sampai.format(TGL)
                    + "  (nota BATAL tidak dihitung)", BIASA);
            per.setSpacingAfter(8);
            doc.add(per);

            PdfPTable t = new PdfPTable(new float[]{0.6f, 3f, 1.4f, 1.2f, 1.2f, 2f, 1.8f, 2f});
            t.setWidthPercentage(100);
            for (String k : new String[]{"No", "Pelanggan", "Jenis", "Servis", "Item", "Total biaya", "Diskon", "Total bayar"}) {
                t.addCell(sel(k, TEBAL, Element.ALIGN_CENTER, true));
            }
            int no = 1;
            int sumServis = 0;
            int sumItem = 0;
            long sumBiaya = 0;
            long sumDiskon = 0;
            for (RekapPelanggan r : data) {
                t.addCell(sel(String.valueOf(no++), BIASA, Element.ALIGN_CENTER, false));
                t.addCell(sel(r.nama(), BIASA, Element.ALIGN_LEFT, false));
                t.addCell(sel(r.jenis(), BIASA, Element.ALIGN_CENTER, false));
                t.addCell(sel(String.valueOf(r.jumlahServis()), BIASA, Element.ALIGN_CENTER, false));
                t.addCell(sel(String.valueOf(r.jumlahItem()), BIASA, Element.ALIGN_CENTER, false));
                t.addCell(sel(Rupiah.format(r.totalBiaya()), BIASA, Element.ALIGN_RIGHT, false));
                t.addCell(sel(Rupiah.format(r.totalDiskon()), BIASA, Element.ALIGN_RIGHT, false));
                t.addCell(sel(Rupiah.format(r.totalBayar()), BIASA, Element.ALIGN_RIGHT, false));
                sumServis += r.jumlahServis();
                sumItem += r.jumlahItem();
                sumBiaya += r.totalBiaya();
                sumDiskon += r.totalDiskon();
            }
            PdfPCell label = sel("TOTAL", TEBAL, Element.ALIGN_RIGHT, true);
            label.setColspan(3);
            t.addCell(label);
            t.addCell(sel(String.valueOf(sumServis), TEBAL, Element.ALIGN_CENTER, true));
            t.addCell(sel(String.valueOf(sumItem), TEBAL, Element.ALIGN_CENTER, true));
            t.addCell(sel(Rupiah.format(sumBiaya), TEBAL, Element.ALIGN_RIGHT, true));
            t.addCell(sel(Rupiah.format(sumDiskon), TEBAL, Element.ALIGN_RIGHT, true));
            t.addCell(sel(Rupiah.format(sumBiaya - sumDiskon), TEBAL, Element.ALIGN_RIGHT, true));
            doc.add(t);
            if (data.isEmpty()) {
                doc.add(new Paragraph("Tidak ada transaksi pada periode ini.", KECIL));
            }
        });
    }

    // ------------------------------------------------------------------ pembantu

    @FunctionalInterface
    private interface Isi {
        void tulis(Document doc) throws DocumentException;
    }

    private static byte[] buat(Isi isi) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        try {
            PdfWriter.getInstance(doc, out);
            doc.open();
            isi.tulis(doc);
        } catch (DocumentException e) {
            throw new IllegalStateException("Gagal membuat PDF: " + e.getMessage(), e);
        } finally {
            doc.close();
        }
        return out.toByteArray();
    }

    private static void kepala(Document doc, String judul) throws DocumentException {
        Paragraph b = new Paragraph("MyBengkel - Bengkel Servis Motor", TEBAL);
        b.setAlignment(Element.ALIGN_CENTER);
        doc.add(b);
        Paragraph j = new Paragraph(judul, JUDUL);
        j.setAlignment(Element.ALIGN_CENTER);
        j.setSpacingAfter(12);
        doc.add(j);
    }

    private static void baris(PdfPTable t, String k1, String v1, String k2, String v2) {
        t.addCell(polos(k1, TEBAL));
        t.addCell(polos(": " + v1, BIASA));
        t.addCell(polos(k2, TEBAL));
        t.addCell(polos(": " + v2, BIASA));
    }

    private static PdfPCell polos(String teks, Font f) {
        PdfPCell c = new PdfPCell(new Phrase(teks, f));
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(2);
        return c;
    }

    private static PdfPCell sel(String teks, Font f, int rata, boolean abu) {
        PdfPCell c = new PdfPCell(new Phrase(teks, f));
        c.setHorizontalAlignment(rata);
        c.setPadding(4);
        if (abu) {
            c.setBackgroundColor(new java.awt.Color(0xE6, 0xE6, 0xE6));
        }
        return c;
    }

    private static void ringkasan(PdfPTable t, String label, String nilai, boolean tebal) {
        Font f = tebal ? TEBAL : BIASA;
        PdfPCell a = polos(label, f);
        a.setHorizontalAlignment(Element.ALIGN_RIGHT);
        PdfPCell b = polos(nilai, f);
        b.setHorizontalAlignment(Element.ALIGN_RIGHT);
        t.addCell(a);
        t.addCell(b);
    }
}

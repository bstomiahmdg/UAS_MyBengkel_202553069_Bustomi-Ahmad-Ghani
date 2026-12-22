package mybengkel.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import mybengkel.dao.LaporanDao;
import mybengkel.dao.ServisDao;
import mybengkel.model.Servis;
import mybengkel.report.PdfLaporan;
import mybengkel.report.RekapPelanggan;
import mybengkel.util.Rupiah;

/** Laporan L1 (bukti/nota per nomor) dan L2 (rekap per periode). */
public class FormLaporan extends JFrame {

    private final ServisDao servisDao = new ServisDao();
    private final LaporanDao laporanDao = new LaporanDao();

    private final JTextField txtNo = new JTextField(16);
    private final JTextField txtDari = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 9);
    private final JTextField txtSampai = new JTextField(LocalDate.now().toString(), 9);
    private final DefaultTableModel model =
            UiUtil.modelTabel("Pelanggan", "Jenis", "Servis", "Item", "Total biaya", "Diskon", "Total bayar");
    private final JTable tabel = new JTable(model);
    private List<RekapPelanggan> hasil = List.of();
    private LocalDate dari;
    private LocalDate sampai;

    public FormLaporan() {
        super("Laporan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel l1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        l1.setBorder(BorderFactory.createTitledBorder("L1 - Bukti servis per nomor transaksi"));
        l1.add(new JLabel("No. Servis"));
        l1.add(txtNo);
        JButton btnNota = new JButton("Preview / Cetak Nota");
        btnNota.addActionListener(e -> previewNota());
        l1.add(btnNota);

        JPanel l2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        l2.add(new JLabel("Dari (yyyy-MM-dd)"));
        l2.add(txtDari);
        l2.add(new JLabel("Sampai"));
        l2.add(txtSampai);
        JButton btnTampil = new JButton("Tampilkan");
        btnTampil.addActionListener(e -> tampilkanRekap());
        JButton btnPdf = new JButton("Preview / Cetak PDF");
        btnPdf.addActionListener(e -> previewRekap());
        l2.add(btnTampil);
        l2.add(btnPdf);

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setBorder(BorderFactory.createTitledBorder("L2 - Rekap servis per pelanggan (periode)"));
        tengah.add(l2, BorderLayout.NORTH);
        tengah.add(new JScrollPane(tabel), BorderLayout.CENTER);

        add(l1, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        setSize(820, 480);
        setLocationRelativeTo(null);
    }

    private void previewNota() {
        String no = txtNo.getText().trim();
        if (no.isEmpty()) {
            UiUtil.peringatan(this, "Nomor servis wajib diisi.");
            return;
        }
        try {
            Servis s = servisDao.cariByNo(no);
            if (s == null) {
                UiUtil.peringatan(this, "Nota dengan nomor '" + no + "' tidak ditemukan.");
                return;
            }
            tampilNota(this, s);
        } catch (SQLException ex) {
            UiUtil.error(this, ex);
        }
    }

    /** Dipakai juga oleh FormServis. */
    static void tampilNota(java.awt.Component induk, Servis s) {
        java.awt.Frame f = (java.awt.Frame) javax.swing.SwingUtilities.getAncestorOfClass(java.awt.Frame.class, induk);
        byte[] pdf = PdfLaporan.notaServis(s);
        new PreviewDialog(f, "Nota " + s.getNoServis(), pdf, "Nota-" + s.getNoServis() + ".pdf").setVisible(true);
    }

    private boolean bacaPeriode() {
        try {
            dari = LocalDate.parse(txtDari.getText().trim());
            sampai = LocalDate.parse(txtSampai.getText().trim());
        } catch (DateTimeParseException e) {
            UiUtil.peringatan(this, "Tanggal harus berformat yyyy-MM-dd (contoh 2026-12-01).");
            return false;
        }
        if (sampai.isBefore(dari)) {
            UiUtil.peringatan(this, "Tanggal akhir tidak boleh sebelum tanggal awal.");
            return false;
        }
        return true;
    }

    private void tampilkanRekap() {
        if (!bacaPeriode()) {
            return;
        }
        try {
            hasil = laporanDao.rekapPeriode(dari, sampai);
            model.setRowCount(0);
            for (RekapPelanggan r : hasil) {
                model.addRow(new Object[]{r.nama(), r.jenis(), r.jumlahServis(), r.jumlahItem(),
                        Rupiah.format(r.totalBiaya()), Rupiah.format(r.totalDiskon()), Rupiah.format(r.totalBayar())});
            }
        } catch (SQLException ex) {
            UiUtil.error(this, ex);
        }
    }

    private void previewRekap() {
        if (!bacaPeriode()) {
            return;
        }
        tampilkanRekap();
        byte[] pdf = PdfLaporan.rekap(hasil, dari, sampai);
        new PreviewDialog(this, "Rekap " + dari + " s.d. " + sampai, pdf, "Rekap-" + dari + "_" + sampai + ".pdf")
                .setVisible(true);
    }
}

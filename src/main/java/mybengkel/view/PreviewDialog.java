package mybengkel.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.image.BufferedImage;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.printing.PDFPageable;
import org.apache.pdfbox.rendering.PDFRenderer;

/** Preview PDF di dalam aplikasi, dengan tombol simpan/ekspor PDF dan cetak ke printer. */
public class PreviewDialog extends JDialog {

    private final byte[] pdf;
    private final String namaFileDefault;

    public PreviewDialog(Frame induk, String judul, byte[] pdf, String namaFileDefault) {
        super(induk, judul, true);
        this.pdf = pdf;
        this.namaFileDefault = namaFileDefault;

        JPanel halaman = new JPanel();
        halaman.setLayout(new BoxLayout(halaman, BoxLayout.Y_AXIS));
        try (PDDocument doc = PDDocument.load(pdf)) {
            PDFRenderer renderer = new PDFRenderer(doc);
            for (int i = 0; i < doc.getNumberOfPages(); i++) {
                BufferedImage img = renderer.renderImageWithDPI(i, 80);
                JLabel l = new JLabel(new ImageIcon(img));
                l.setAlignmentX(0.5f);
                halaman.add(l);
                halaman.add(Box.createVerticalStrut(8));
            }
        } catch (IOException e) {
            halaman.add(new JLabel("Preview gagal ditampilkan: " + e.getMessage()));
        }

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSimpan = new JButton("Simpan PDF");
        btnSimpan.addActionListener(e -> simpan());
        JButton btnCetak = new JButton("Cetak");
        btnCetak.addActionListener(e -> cetak());
        JButton btnTutup = new JButton("Tutup");
        btnTutup.addActionListener(e -> dispose());
        tombol.add(btnSimpan);
        tombol.add(btnCetak);
        tombol.add(btnTutup);

        add(new JScrollPane(halaman), BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
        setSize(720, 760);
        setLocationRelativeTo(induk);
    }

    private void simpan() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(namaFileDefault));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            Files.write(fc.getSelectedFile().toPath(), pdf);
            UiUtil.info(this, "PDF tersimpan di " + fc.getSelectedFile().getAbsolutePath());
        } catch (IOException ex) {
            UiUtil.error(this, ex);
        }
    }

    private void cetak() {
        try (PDDocument doc = PDDocument.load(pdf)) {
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setPageable(new PDFPageable(doc));
            if (job.printDialog()) {
                job.print();
            }
        } catch (Exception ex) {
            UiUtil.error(this, ex);
        }
    }
}

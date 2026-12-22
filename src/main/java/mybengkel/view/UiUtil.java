package mybengkel.view;

import java.awt.Component;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import mybengkel.util.PesanError;

/** Pembantu tampilan Swing: dialog pesan, pembacaan angka, model tabel read-only. */
final class UiUtil {

    private UiUtil() {
    }

    static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    static void peringatan(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Validasi", JOptionPane.WARNING_MESSAGE);
    }

    static void error(Component induk, Exception e) {
        JOptionPane.showMessageDialog(induk, PesanError.ramah(e), "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    static boolean konfirmasi(Component induk, String pesan) {
        return JOptionPane.showConfirmDialog(induk, pesan, "Konfirmasi", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    /** Membaca angka bulat dari field; pesan jelas bila kosong atau bukan angka. */
    static long bacaAngka(JTextField f, String namaField) {
        String t = f.getText().trim().replace(".", "");
        if (t.isEmpty()) {
            throw new IllegalArgumentException(namaField + " tidak boleh kosong.");
        }
        try {
            return Long.parseLong(t);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaField + " harus berupa angka bulat.");
        }
    }

    /** Tombol dengan aksi; menggantikan method aksi() yang tadinya diduplikasi di tiga form. */
    static JButton tombol(String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> aksi.run());
        return b;
    }

    static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }
}

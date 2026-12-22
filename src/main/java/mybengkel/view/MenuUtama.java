package mybengkel.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

import mybengkel.model.Petugas;

/** Menu utama: pintu masuk ke seluruh form. */
public class MenuUtama extends JFrame {

    private final Petugas petugas;
    private final JPanel panelTombol = new JPanel(new GridLayout(0, 1, 8, 8));

    public MenuUtama(Petugas petugas) {
        super("MyBengkel - Menu Utama");
        this.petugas = petugas;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JLabel sapaan = new JLabel("Selamat datang, " + petugas.getNama(), SwingConstants.CENTER);
        sapaan.setFont(sapaan.getFont().deriveFont(java.awt.Font.BOLD, 15f));
        sapaan.setBorder(BorderFactory.createEmptyBorder(12, 10, 6, 10));

        panelTombol.setBorder(BorderFactory.createEmptyBorder(10, 40, 20, 40));
        tambahTombol("Data Pelanggan", () -> new FormPelanggan().setVisible(true));
        tambahTombol("Data Item Servis", () -> new FormItem().setVisible(true));
        tambahTombol("Transaksi Servis", () -> new FormServis(petugas).setVisible(true));
        tambahTombol("Laporan", () -> new FormLaporan().setVisible(true));
        tambahTombol("Keluar", this::keluar);

        add(sapaan, BorderLayout.NORTH);
        add(panelTombol, BorderLayout.CENTER);
        setSize(360, 380);
        setLocationRelativeTo(null);
    }

    private void tambahTombol(String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> aksi.run());
        panelTombol.add(b);
    }

    private void keluar() {
        dispose();
        new LoginForm().setVisible(true);
    }

    Petugas getPetugas() {
        return petugas;
    }
}

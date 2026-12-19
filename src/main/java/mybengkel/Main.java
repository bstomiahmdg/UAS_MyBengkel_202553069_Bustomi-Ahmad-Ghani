package mybengkel;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import mybengkel.model.ItemServis;
import mybengkel.model.Jasa;
import mybengkel.model.Member;
import mybengkel.model.Pelanggan;
import mybengkel.model.Petugas;
import mybengkel.model.Reguler;
import mybengkel.model.Servis;
import mybengkel.model.Sparepart;
import mybengkel.view.LoginForm;

/**
 * Titik masuk aplikasi MyBengkel.
 * Tanpa argumen: membuka GUI (form login). Argumen --demo: demo polymorphism di konsol (Hari 1).
 */
public class Main {

    private static final Locale ID = Locale.forLanguageTag("id-ID");

    public static void main(String[] args) {
        if (args.length > 0 && "--demo".equals(args[0])) {
            demoPolymorphism();
            return;
        }
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            } catch (Exception e) {
                // pakai tampilan bawaan bila Nimbus tidak tersedia
            }
            new LoginForm().setVisible(true);
        });
    }

    /** Demo F3/F4: upcasting ke superclass dan dynamic binding tanpa instanceof. */
    static void demoPolymorphism() {
        List<Pelanggan> pelanggan = List.of(
                new Reguler(1, "Budi Santoso", "081234567890", "Kudus"),
                new Member(2, "Siti Aminah", "082345678901", "MBR-001"));

        List<ItemServis> item = List.of(
                new Jasa(1, "JS-001", "Ganti oli", 20_000, 15),
                new Sparepart(2, "SP-001", "Oli mesin 1L", 55_000, 40, "Yamalube"),
                new Sparepart(3, "SP-002", "Kampas rem depan", 45_000, 20, "Honda"));

        System.out.println("=== Aturan pelanggan (override Pelanggan) ===");
        for (Pelanggan p : pelanggan) {
            System.out.printf(ID, "%-16s %-8s diskon %2d%%  batas %2d unit%n",
                    p.getNama(), p.getJenis(), p.getPersenDiskon(), p.getBatasItem());
        }

        System.out.println("\n=== Biaya 2 unit tiap item (override ItemServis) ===");
        for (ItemServis i : item) {
            System.out.printf(ID, "%-18s %-9s Rp%,d  garansi %d hari%n",
                    i.getNama(), i.getJenis(), i.hitungBiaya(2), i.getGaransiHari());
        }

        Petugas petugas = new Petugas(1, "admin", "hash", "Admin Bengkel");
        for (Pelanggan p : pelanggan) {
            Servis s = new Servis(LocalDate.now(), p, petugas, "K 1234 AB", "Servis rutin");
            for (ItemServis i : item) {
                s.tambahDetail(i, 1);
            }
            System.out.printf(ID, "%nNota %s: total Rp%,d, diskon Rp%,d, bayar Rp%,d%n",
                    p.getNama(), s.getTotalBiaya(), s.getDiskon(), s.getTotalBayar());
        }
    }
}

package mybengkel.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import mybengkel.dao.ItemServisDao;
import mybengkel.model.ItemServis;
import mybengkel.model.ItemServisFactory;
import mybengkel.util.DataDuplikatException;
import mybengkel.util.Rupiah;

/** Master Item Servis (jasa / sparepart): CRUD, validasi, pencarian. */
public class FormItem extends JFrame {

    private final ItemServisDao dao = new ItemServisDao();
    private final DefaultTableModel model =
            UiUtil.modelTabel("ID", "Kode", "Nama", "Jenis", "Harga", "Stok", "Merk / Estimasi (menit)");
    private final JTable tabel = new JTable(model);

    private final JTextField txtKode = new JTextField(14);
    private final JTextField txtNama = new JTextField(22);
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"JASA", "SPAREPART"});
    private final JTextField txtHarga = new JTextField(14);
    private final JTextField txtStok = new JTextField(14);
    private final JLabel lblKhusus = new JLabel("Estimasi (menit)");
    private final JTextField txtKhusus = new JTextField(14);

    private final JTextField txtCari = new JTextField(14);
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[]{"SEMUA", "JASA", "SPAREPART"});

    private int idTerpilih = 0;

    public FormItem() {
        super("Data Item Servis (Jasa & Sparepart)");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        add(buatPanelInput(), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(buatPanelCari(), BorderLayout.SOUTH);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
        cmbJenis.addActionListener(e -> aturJenis());
        aturJenis();

        setSize(860, 560);
        setLocationRelativeTo(null);
        muatData();
    }

    private void aturJenis() {
        boolean sparepart = "SPAREPART".equals(cmbJenis.getSelectedItem());
        lblKhusus.setText(sparepart ? "Merk" : "Estimasi (menit)");
        txtStok.setEnabled(sparepart);          // jasa tidak memakai stok
        if (!sparepart) {
            txtStok.setText("0");
        }
    }

    private JPanel buatPanelInput() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Form Item"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;
        Object[][] baris = {
            {"Kode", txtKode, "Jenis", cmbJenis},
            {"Nama", txtNama, "Harga (Rp)", txtHarga},
            {"Stok", txtStok, null, txtKhusus}
        };
        for (int r = 0; r < baris.length; r++) {
            g.gridy = r;
            g.gridx = 0; p.add(new JLabel((String) baris[r][0]), g);
            g.gridx = 1; p.add((java.awt.Component) baris[r][1], g);
            g.gridx = 2; p.add(baris[r][2] == null ? lblKhusus : new JLabel((String) baris[r][2]), g);
            g.gridx = 3; p.add((java.awt.Component) baris[r][3], g);
        }
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(aksi("Simpan", this::simpan));
        tombol.add(aksi("Ubah", this::ubah));
        tombol.add(aksi("Hapus", this::hapus));
        tombol.add(aksi("Bersihkan", this::bersihkan));
        g.gridx = 0; g.gridy = 3; g.gridwidth = 4; p.add(tombol, g);
        return p;
    }

    private JPanel buatPanelCari() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(new JLabel("Cari (kode / nama):"));
        p.add(txtCari);
        p.add(new JLabel("Jenis:"));
        p.add(cmbFilter);
        p.add(aksi("Cari", this::muatData));
        return p;
    }

    private JButton aksi(String teks, Runnable r) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> r.run());
        return b;
    }

    private void muatData() {
        try {
            List<ItemServis> data = dao.cari(txtCari.getText(), (String) cmbFilter.getSelectedItem());
            model.setRowCount(0);
            for (ItemServis i : data) {
                String khusus = i.getMerk() != null ? i.getMerk()
                        : (i.getEstimasiMenit() == null ? "-" : i.getEstimasiMenit() + " menit");
                model.addRow(new Object[]{i.getId(), i.getKode(), i.getNama(), i.getJenis(),
                        Rupiah.format(i.getHarga()), i.isMemakaiStok() ? i.getStok() : "-", khusus});
            }
        } catch (SQLException ex) {
            UiUtil.error(this, ex);
        }
    }

    /** Membaca form; angka salah menghasilkan IllegalArgumentException berpesan jelas. */
    private ItemServis bacaForm(int id) {
        long harga = UiUtil.bacaAngka(txtHarga, "Harga");
        int stok = (int) UiUtil.bacaAngka(txtStok, "Stok");
        String khusus = txtKhusus.getText().trim();
        if ("JASA".equals(cmbJenis.getSelectedItem()) && !khusus.isEmpty() && !khusus.matches("[0-9]+")) {
            throw new IllegalArgumentException("Estimasi menit harus berupa angka.");
        }
        return ItemServisFactory.buat((String) cmbJenis.getSelectedItem(), id,
                txtKode.getText(), txtNama.getText(), harga, stok, khusus);
    }

    private void simpan() {
        try {
            dao.simpan(bacaForm(0));
            UiUtil.info(this, "Data item berhasil disimpan.");
            bersihkan();
            muatData();
        } catch (IllegalArgumentException | DataDuplikatException ex) {
            UiUtil.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            UiUtil.error(this, ex);
        }
    }

    private void ubah() {
        if (idTerpilih == 0) {
            UiUtil.peringatan(this, "Pilih data pada tabel terlebih dahulu.");
            return;
        }
        try {
            dao.ubah(bacaForm(idTerpilih));
            UiUtil.info(this, "Data item berhasil diubah.");
            bersihkan();
            muatData();
        } catch (IllegalArgumentException | DataDuplikatException ex) {
            UiUtil.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            UiUtil.error(this, ex);
        }
    }

    private void hapus() {
        if (idTerpilih == 0) {
            UiUtil.peringatan(this, "Pilih data pada tabel terlebih dahulu.");
            return;
        }
        if (!UiUtil.konfirmasi(this, "Hapus item '" + txtNama.getText() + "'?")) {
            return;
        }
        try {
            dao.hapus(idTerpilih);
            bersihkan();
            muatData();
        } catch (SQLException ex) {
            UiUtil.error(this, ex);
        }
    }

    private void bersihkan() {
        idTerpilih = 0;
        txtKode.setText("");
        txtNama.setText("");
        txtHarga.setText("");
        txtKhusus.setText("");
        cmbJenis.setSelectedIndex(0);
        aturJenis();
        tabel.clearSelection();
    }

    private void isiFormDariTabel() {
        int r = tabel.getSelectedRow();
        if (r < 0) {
            return;
        }
        try {
            ItemServis i = dao.cariById((Integer) model.getValueAt(r, 0));
            if (i == null) {
                return;
            }
            idTerpilih = i.getId();
            txtKode.setText(i.getKode());
            txtNama.setText(i.getNama());
            cmbJenis.setSelectedItem(i.getJenis());
            txtHarga.setText(String.valueOf(i.getHarga()));
            txtStok.setText(String.valueOf(i.getStok()));
            txtKhusus.setText(i.getMerk() != null ? i.getMerk()
                    : (i.getEstimasiMenit() == null ? "" : String.valueOf(i.getEstimasiMenit())));
        } catch (SQLException ex) {
            UiUtil.error(this, ex);
        }
    }
}

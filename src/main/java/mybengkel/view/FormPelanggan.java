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

import mybengkel.dao.PelangganDao;
import mybengkel.model.Pelanggan;
import mybengkel.model.PelangganFactory;
import mybengkel.util.DataDuplikatException;

/** Master Pelanggan: CRUD + pencarian. Form tidak berisi SQL (F5). */
public class FormPelanggan extends JFrame {

    private final PelangganDao dao = new PelangganDao();
    private final DefaultTableModel model =
            UiUtil.modelTabel("ID", "Nama", "No. HP", "Jenis", "Alamat / No. Member", "Diskon");
    private final JTable tabel = new JTable(model);

    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtHp = new JTextField(20);
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"REGULER", "MEMBER"});
    private final JLabel lblKhusus = new JLabel("Alamat");
    private final JTextField txtKhusus = new JTextField(20);

    private final JTextField txtCari = new JTextField(14);
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[]{"SEMUA", "REGULER", "MEMBER"});

    private int idTerpilih = 0;

    public FormPelanggan() {
        super("Data Pelanggan");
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
        cmbJenis.addActionListener(e -> lblKhusus.setText("MEMBER".equals(cmbJenis.getSelectedItem())
                ? "No. Member (MBR-001)" : "Alamat"));

        setSize(780, 520);
        setLocationRelativeTo(null);
        muatData();
    }

    private JPanel buatPanelInput() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Form Pelanggan"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;
        String[] label = {"Nama", "No. HP", "Jenis"};
        java.awt.Component[] isi = {txtNama, txtHp, cmbJenis};
        for (int i = 0; i < label.length; i++) {
            g.gridx = 0; g.gridy = i; p.add(new JLabel(label[i]), g);
            g.gridx = 1; p.add(isi[i], g);
        }
        g.gridx = 0; g.gridy = 3; p.add(lblKhusus, g);
        g.gridx = 1; p.add(txtKhusus, g);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(aksi("Simpan", this::simpan));
        tombol.add(aksi("Ubah", this::ubah));
        tombol.add(aksi("Hapus", this::hapus));
        tombol.add(aksi("Bersihkan", this::bersihkan));
        g.gridx = 1; g.gridy = 4; p.add(tombol, g);
        return p;
    }

    private JPanel buatPanelCari() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(new JLabel("Cari (nama / HP / no. member):"));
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
            List<Pelanggan> data = dao.cari(txtCari.getText(), (String) cmbFilter.getSelectedItem());
            model.setRowCount(0);
            for (Pelanggan p : data) {
                String khusus = "MEMBER".equals(p.getJenis()) ? p.getNoMember() : p.getAlamat();
                model.addRow(new Object[]{p.getId(), p.getNama(), p.getNoHp(), p.getJenis(),
                        khusus == null ? "-" : khusus, p.getPersenDiskon() + "%"});
            }
        } catch (SQLException ex) {
            UiUtil.error(this, ex);
        }
    }

    private Pelanggan bacaForm(int id) {
        return PelangganFactory.buat((String) cmbJenis.getSelectedItem(), id,
                txtNama.getText(), txtHp.getText(), txtKhusus.getText());
    }

    private void simpan() {
        try {
            dao.simpan(bacaForm(0));
            UiUtil.info(this, "Data pelanggan berhasil disimpan.");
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
            UiUtil.info(this, "Data pelanggan berhasil diubah.");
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
        if (!UiUtil.konfirmasi(this, "Hapus pelanggan '" + txtNama.getText() + "'?")) {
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
        txtNama.setText("");
        txtHp.setText("");
        txtKhusus.setText("");
        cmbJenis.setSelectedIndex(0);
        tabel.clearSelection();
    }

    private void isiFormDariTabel() {
        int r = tabel.getSelectedRow();
        if (r < 0) {
            return;
        }
        idTerpilih = (Integer) model.getValueAt(r, 0);
        txtNama.setText(String.valueOf(model.getValueAt(r, 1)));
        txtHp.setText(String.valueOf(model.getValueAt(r, 2)));
        cmbJenis.setSelectedItem(model.getValueAt(r, 3));
        String khusus = String.valueOf(model.getValueAt(r, 4));
        txtKhusus.setText("-".equals(khusus) ? "" : khusus);
    }
}

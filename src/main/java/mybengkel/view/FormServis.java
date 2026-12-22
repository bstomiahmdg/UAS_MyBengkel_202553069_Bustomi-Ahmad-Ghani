package mybengkel.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import mybengkel.dao.ItemServisDao;
import mybengkel.dao.PelangganDao;
import mybengkel.dao.ServisDao;
import mybengkel.model.DetailServis;
import mybengkel.model.ItemServis;
import mybengkel.model.Pelanggan;
import mybengkel.model.Petugas;
import mybengkel.model.Servis;
import mybengkel.service.ServisService;
import mybengkel.util.AturanBisnisException;
import mybengkel.util.Rupiah;

/** Transaksi servis master-detail: nota baru dan daftar nota (selesai / batal). */
public class FormServis extends JFrame {

    private final Petugas petugas;
    private final ServisService service = new ServisService();
    private final ServisDao servisDao = new ServisDao();
    private final PelangganDao pelangganDao = new PelangganDao();
    private final ItemServisDao itemDao = new ItemServisDao();

    // ---- tab nota baru ----
    private final JComboBox<Pelanggan> cmbPelanggan = new JComboBox<>();
    private final JTextField txtPolisi = new JTextField(10);
    private final JTextField txtKeluhan = new JTextField(24);
    private final JComboBox<ItemServis> cmbItem = new JComboBox<>();
    private final JSpinner spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private final DefaultTableModel modelKeranjang =
            UiUtil.modelTabel("Kode", "Item", "Jenis", "Jumlah", "Harga satuan", "Subtotal");
    private final JTable tabelKeranjang = new JTable(modelKeranjang);
    private final JLabel lblInfo = new JLabel(" ");
    private final JLabel lblTotal = new JLabel("Total biaya : Rp0");
    private final JLabel lblDiskon = new JLabel("Diskon      : Rp0");
    private final JLabel lblBayar = new JLabel("Total bayar : Rp0");
    private Servis keranjang = new Servis();

    // ---- tab daftar ----
    private final JTextField txtCari = new JTextField(12);
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"SEMUA", "DIPROSES", "SELESAI", "BATAL"});
    private final JTextField txtDari = new JTextField(9);
    private final JTextField txtSampai = new JTextField(9);
    private final DefaultTableModel modelDaftar =
            UiUtil.modelTabel("No. Servis", "Tanggal", "Pelanggan", "No. Polisi", "Status", "Total bayar");
    private final JTable tabelDaftar = new JTable(modelDaftar);
    private final DefaultTableModel modelDetail = UiUtil.modelTabel("Kode", "Item", "Jumlah", "Subtotal");
    private final JTable tabelDetail = new JTable(modelDetail);
    private List<Servis> daftar = List.of();

    public FormServis(Petugas petugas) {
        super("Transaksi Servis");
        this.petugas = petugas;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Nota Servis Baru", buatTabBaru());
        tab.addTab("Daftar Servis", buatTabDaftar());
        add(tab);

        setSize(900, 620);
        setLocationRelativeTo(null);
        muatMaster();
        muatDaftar();
    }

    // =================================================================== tab nota baru

    private JPanel buatTabBaru() {
        JPanel atas = new JPanel(new GridBagLayout());
        atas.setBorder(BorderFactory.createTitledBorder("Header nota"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; g.gridy = 0; atas.add(new JLabel("Pelanggan"), g);
        g.gridx = 1; atas.add(cmbPelanggan, g);
        g.gridx = 2; atas.add(new JLabel("No. Polisi"), g);
        g.gridx = 3; atas.add(txtPolisi, g);
        g.gridx = 0; g.gridy = 1; atas.add(new JLabel("Keluhan"), g);
        g.gridx = 1; g.gridwidth = 3; atas.add(txtKeluhan, g);

        JPanel pilih = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pilih.setBorder(BorderFactory.createTitledBorder("Detail: pilih item"));
        pilih.add(new JLabel("Item"));
        pilih.add(cmbItem);
        pilih.add(new JLabel("Jumlah"));
        pilih.add(spnJumlah);
        pilih.add(UiUtil.tombol("Tambah", this::tambahItem));
        pilih.add(UiUtil.tombol("Hapus baris", this::hapusBaris));

        JPanel kiri = new JPanel(new BorderLayout());
        kiri.add(atas, BorderLayout.NORTH);
        kiri.add(pilih, BorderLayout.SOUTH);

        JPanel bawah = new JPanel(new BorderLayout());
        JPanel ringkas = new JPanel(new java.awt.GridLayout(0, 1));
        ringkas.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        ringkas.add(lblInfo);
        ringkas.add(lblTotal);
        ringkas.add(lblDiskon);
        ringkas.add(lblBayar);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.add(UiUtil.tombol("Simpan Servis", this::simpanServis));
        tombol.add(UiUtil.tombol("Nota Baru", this::resetNota));
        bawah.add(ringkas, BorderLayout.WEST);
        bawah.add(tombol, BorderLayout.SOUTH);

        JPanel p = new JPanel(new BorderLayout());
        JPanel utara = new JPanel(new BorderLayout());
        utara.add(kiri, BorderLayout.CENTER);
        p.add(utara, BorderLayout.NORTH);
        p.add(new JScrollPane(tabelKeranjang), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);
        tabelKeranjang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cmbPelanggan.addActionListener(e -> ganti());
        return p;
    }

    private void muatMaster() {
        try {
            cmbPelanggan.removeAllItems();
            for (Pelanggan p : pelangganDao.cariSemua()) {
                cmbPelanggan.addItem(p);
            }
            cmbItem.removeAllItems();
            for (ItemServis i : itemDao.cariSemua()) {
                cmbItem.addItem(i);
            }
        } catch (SQLException ex) {
            UiUtil.error(this, ex);
        }
    }

    /** Pelanggan diganti: diskon dan batas item ikut berubah (dynamic binding di model). */
    private void ganti() {
        Pelanggan p = (Pelanggan) cmbPelanggan.getSelectedItem();
        if (p != null) {
            keranjang.setPelanggan(p);
        }
        segarkanKeranjang();
    }

    private void tambahItem() {
        ItemServis item = (ItemServis) cmbItem.getSelectedItem();
        if (item == null || keranjang.getPelanggan() == null) {
            UiUtil.peringatan(this, "Pilih pelanggan dan item terlebih dahulu.");
            return;
        }
        try {
            keranjang.tambahDetail(item, (Integer) spnJumlah.getValue());
            segarkanKeranjang();
        } catch (IllegalArgumentException ex) {
            UiUtil.peringatan(this, ex.getMessage());
        }
    }

    private void hapusBaris() {
        int r = tabelKeranjang.getSelectedRow();
        if (r < 0) {
            UiUtil.peringatan(this, "Pilih baris yang akan dihapus.");
            return;
        }
        keranjang.hapusDetail(keranjang.getDetails().get(r).getItem());
        segarkanKeranjang();
    }

    private void segarkanKeranjang() {
        modelKeranjang.setRowCount(0);
        for (DetailServis d : keranjang.getDetails()) {
            ItemServis i = d.getItem();
            modelKeranjang.addRow(new Object[]{i.getKode(), i.getNama(), i.getJenis(), d.getJumlah(),
                    Rupiah.format(d.getHargaSatuan()), Rupiah.format(d.getSubtotal())});
        }
        Pelanggan p = keranjang.getPelanggan();
        if (p != null) {
            lblInfo.setText("Batas " + p.getBatasItem() + " unit | terpakai " + keranjang.getTotalUnit()
                    + " unit | diskon " + p.getPersenDiskon() + "%");
        }
        lblTotal.setText("Total biaya : " + Rupiah.format(keranjang.getTotalBiaya()));
        lblDiskon.setText("Diskon      : " + Rupiah.format(keranjang.getDiskon()));
        lblBayar.setText("Total bayar : " + Rupiah.format(keranjang.getTotalBayar()));
    }

    private void simpanServis() {
        try {
            keranjang.setTanggal(LocalDate.now());
            keranjang.setPetugas(petugas);
            keranjang.setNoPolisi(txtPolisi.getText());
            keranjang.setKeluhan(txtKeluhan.getText());
            service.simpanServis(keranjang);
            UiUtil.info(this, "Servis tersimpan dengan nomor " + keranjang.getNoServis() + ".");
            resetNota();
            muatMaster();                 // stok berubah
            muatDaftar();
        } catch (IllegalArgumentException | AturanBisnisException ex) {
            UiUtil.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            UiUtil.error(this, ex);
        }
    }

    private void resetNota() {
        keranjang = new Servis();
        txtPolisi.setText("");
        txtKeluhan.setText("");
        spnJumlah.setValue(1);
        ganti();
    }

    // =================================================================== tab daftar

    private JPanel buatTabDaftar() {
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.add(new JLabel("Cari:"));
        filter.add(txtCari);
        filter.add(new JLabel("Status:"));
        filter.add(cmbStatus);
        filter.add(new JLabel("Dari (yyyy-MM-dd):"));
        filter.add(txtDari);
        filter.add(new JLabel("Sampai:"));
        filter.add(txtSampai);
        filter.add(UiUtil.tombol("Filter", this::muatDaftar));

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(UiUtil.tombol("Selesaikan", this::selesaikan));
        tombol.add(UiUtil.tombol("Batalkan", this::batalkan));
        tombolTambahan(tombol);

        tabelDaftar.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelDaftar.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilDetail();
            }
        });

        JSplitPane belah = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(tabelDaftar), new JScrollPane(tabelDetail));
        belah.setResizeWeight(0.6);

        JPanel p = new JPanel(new BorderLayout());
        p.add(filter, BorderLayout.NORTH);
        p.add(belah, BorderLayout.CENTER);
        p.add(tombol, BorderLayout.SOUTH);
        return p;
    }

    /** Tombol tambahan pada daftar servis: cetak nota (L1). */
    private void tombolTambahan(JPanel tombol) {
        tombol.add(UiUtil.tombol("Cetak Nota", this::cetakNota));
    }

    private void cetakNota() {
        Servis s = servisTerpilih();
        if (s == null) {
            UiUtil.peringatan(this, "Pilih nota pada tabel terlebih dahulu.");
            return;
        }
        FormLaporan.tampilNota(this, s);
    }

    private LocalDate bacaTanggal(JTextField f, String nama) {
        String t = f.getText().trim();
        if (t.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(t);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Tanggal " + nama + " harus berformat yyyy-MM-dd.");
        }
    }

    private void muatDaftar() {
        try {
            daftar = servisDao.cari(txtCari.getText(), (String) cmbStatus.getSelectedItem(),
                    bacaTanggal(txtDari, "awal"), bacaTanggal(txtSampai, "akhir"));
            modelDaftar.setRowCount(0);
            for (Servis s : daftar) {
                modelDaftar.addRow(new Object[]{s.getNoServis(), s.getTanggal(), s.getPelanggan().getNama(),
                        s.getNoPolisi(), s.getStatus(), Rupiah.format(s.getTotalBayar())});
            }
            modelDetail.setRowCount(0);
        } catch (IllegalArgumentException ex) {
            UiUtil.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            UiUtil.error(this, ex);
        }
    }

    Servis servisTerpilih() {
        int r = tabelDaftar.getSelectedRow();
        return r < 0 || r >= daftar.size() ? null : daftar.get(r);
    }

    private void tampilDetail() {
        modelDetail.setRowCount(0);
        Servis s = servisTerpilih();
        if (s == null) {
            return;
        }
        for (DetailServis d : s.getDetails()) {
            modelDetail.addRow(new Object[]{d.getItem().getKode(), d.getItem().getNama(), d.getJumlah(),
                    Rupiah.format(d.getSubtotal())});
        }
    }

    private void selesaikan() {
        Servis s = servisTerpilih();
        if (s == null) {
            UiUtil.peringatan(this, "Pilih nota pada tabel terlebih dahulu.");
            return;
        }
        try {
            service.selesaikanServis(s.getId(), LocalDate.now());
            UiUtil.info(this, "Nota " + s.getNoServis() + " ditandai SELESAI.");
            muatDaftar();
        } catch (AturanBisnisException ex) {
            UiUtil.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            UiUtil.error(this, ex);
        }
    }

    private void batalkan() {
        Servis s = servisTerpilih();
        if (s == null) {
            UiUtil.peringatan(this, "Pilih nota pada tabel terlebih dahulu.");
            return;
        }
        if (!UiUtil.konfirmasi(this, "Batalkan nota " + s.getNoServis() + "? Stok sparepart akan dikembalikan.")) {
            return;
        }
        try {
            service.batalkanServis(s.getId());
            UiUtil.info(this, "Nota dibatalkan dan stok dikembalikan.");
            muatMaster();
            muatDaftar();
        } catch (AturanBisnisException ex) {
            UiUtil.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            UiUtil.error(this, ex);
        }
    }

}

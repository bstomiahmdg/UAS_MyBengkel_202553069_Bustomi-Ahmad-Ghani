package mybengkel.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import mybengkel.model.DetailServis;
import mybengkel.model.ItemServis;
import mybengkel.model.Pelanggan;
import mybengkel.model.PelangganFactory;
import mybengkel.model.Petugas;
import mybengkel.model.Servis;
import mybengkel.model.StatusServis;
import mybengkel.util.Koneksi;

/**
 * Akses tabel servis + detail_servis.
 * Penyimpanan header, detail, dan pengurangan stok berada dalam SATU transaksi JDBC (D4).
 */
public class ServisDao implements Dao<Servis> {

    private static final String SELECT_HEADER =
            "SELECT s.id, s.no_servis, s.tanggal, s.no_polisi, s.keluhan, s.status, s.tgl_selesai, "
            + "p.id AS p_id, p.nama AS p_nama, p.no_hp AS p_hp, p.jenis AS p_jenis, p.alamat AS p_alamat, "
            + "p.no_member AS p_member, pt.id AS pt_id, pt.username AS pt_user, pt.nama AS pt_nama "
            + "FROM servis s JOIN pelanggan p ON p.id = s.pelanggan_id "
            + "JOIN petugas pt ON pt.id = s.petugas_id ";

    // ------------------------------------------------------------------ simpan

    /**
     * Menyimpan nota baru: nomor dibuat otomatis, header + semua detail disimpan,
     * stok sparepart dikurangi. Bila salah satu langkah gagal seluruhnya di-rollback.
     */
    @Override
    public void simpan(Servis s) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                s.setNoServis(buatNomor(c, s.getTanggal()));
                insertHeader(c, s);
                for (DetailServis d : s.getDetails()) {
                    insertDetail(c, s.getId(), d);
                    if (d.getItem().isMemakaiStok()) {          // polimorfis, tanpa if jenis
                        kurangiStok(c, d.getItem().getId(), d.getJumlah(), d.getItem().getNama());
                    }
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    private String buatNomor(Connection c, LocalDate tgl) throws SQLException {
        String prefix = "SRV-" + tgl.format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        String sql = "SELECT MAX(no_servis) FROM servis WHERE no_servis LIKE ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                String terakhir = rs.next() ? rs.getString(1) : null;   // MAX() selalu 1 baris, bisa NULL
                int urut = terakhir == null ? 1 : Integer.parseInt(terakhir.substring(prefix.length())) + 1;
                return prefix + String.format("%03d", urut);
            }
        }
    }

    private void insertHeader(Connection c, Servis s) throws SQLException {
        String sql = "INSERT INTO servis (no_servis, tanggal, pelanggan_id, petugas_id, no_polisi, keluhan, status, "
                + "tgl_selesai, total_biaya, diskon, total_bayar) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getNoServis());
            ps.setDate(2, Date.valueOf(s.getTanggal()));
            ps.setInt(3, s.getPelanggan().getId());
            ps.setInt(4, s.getPetugas().getId());
            ps.setString(5, s.getNoPolisi());
            ps.setString(6, s.getKeluhan());
            ps.setString(7, s.getStatus().name());
            ps.setDate(8, s.getTglSelesai() == null ? null : Date.valueOf(s.getTglSelesai()));
            ps.setLong(9, s.getTotalBiaya());
            ps.setLong(10, s.getDiskon());
            ps.setLong(11, s.getTotalBayar());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) {
                    s.setId(k.getInt(1));
                }
            }
        }
    }

    private void insertDetail(Connection c, int servisId, DetailServis d) throws SQLException {
        String sql = "INSERT INTO detail_servis (servis_id, item_id, jumlah, harga_satuan, subtotal) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, servisId);
            ps.setInt(2, d.getItem().getId());
            ps.setInt(3, d.getJumlah());
            ps.setLong(4, d.getHargaSatuan());
            ps.setLong(5, d.getSubtotal());
            ps.executeUpdate();
        }
    }

    private void kurangiStok(Connection c, int itemId, int jumlah, String nama) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE item_servis SET stok = stok - ? WHERE id = ? AND stok >= ?")) {
            ps.setInt(1, jumlah);
            ps.setInt(2, itemId);
            ps.setInt(3, jumlah);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Stok '" + nama + "' tidak cukup.", "45000");
            }
        }
    }

    private void tambahStok(Connection c, int itemId, int jumlah) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE item_servis SET stok = stok + ? WHERE id = ?")) {
            ps.setInt(1, jumlah);
            ps.setInt(2, itemId);
            ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------------ status

    /**
     * Menyimpan perubahan status (SELESAI atau BATAL) pada nota yang masih DIPROSES.
     * Untuk BATAL, stok setiap sparepart dikembalikan dalam transaksi yang sama.
     */
    public void perbaruiStatus(Servis s) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                String sql = "UPDATE servis SET status=?, tgl_selesai=? WHERE id=? AND status='DIPROSES'";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, s.getStatus().name());
                    ps.setDate(2, s.getTglSelesai() == null ? null : Date.valueOf(s.getTglSelesai()));
                    ps.setInt(3, s.getId());
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Nota sudah tidak berstatus DIPROSES.", "45000");
                    }
                }
                if (s.getStatus() == StatusServis.BATAL) {
                    for (DetailServis d : s.getDetails()) {
                        if (d.getItem().isMemakaiStok()) {
                            tambahStok(c, d.getItem().getId(), d.getJumlah());
                        }
                    }
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    // ------------------------------------------------------------------ ubah / hapus

    /** Hanya keluhan dan nomor polisi yang boleh diubah; item dan total tidak. */
    @Override
    public void ubah(Servis s) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE servis SET no_polisi=?, keluhan=? WHERE id=?")) {
            ps.setString(1, s.getNoPolisi());
            ps.setString(2, s.getKeluhan());
            ps.setInt(3, s.getId());
            ps.executeUpdate();
        }
    }

    /** Menghapus nota BATAL (detail ikut terhapus lewat ON DELETE CASCADE). */
    @Override
    public void hapus(int id) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM servis WHERE id=? AND status='BATAL'")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------------ baca

    @Override
    public List<Servis> cariSemua() throws SQLException {
        return cari("", null, null, null);
    }

    /**
     * Filter gabungan: kata (no. servis / nama pelanggan / no. polisi), status, rentang tanggal.
     * Parameter null atau kosong berarti tidak difilter. Detail TIDAK dimuat (lihat cariById).
     */
    public List<Servis> cari(String kata, String status, LocalDate dari, LocalDate sampai) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_HEADER)
                .append("WHERE (s.no_servis LIKE ? OR p.nama LIKE ? OR s.no_polisi LIKE ?)");
        boolean adaStatus = status != null && !status.isBlank() && !"SEMUA".equals(status);
        if (adaStatus) {
            sql.append(" AND s.status = ?");
        }
        if (dari != null) {
            sql.append(" AND s.tanggal >= ?");
        }
        if (sampai != null) {
            sql.append(" AND s.tanggal <= ?");
        }
        sql.append(" ORDER BY s.tanggal DESC, s.id DESC");

        String like = "%" + (kata == null ? "" : kata.trim()) + "%";
        List<Servis> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            int i = 1;
            ps.setString(i++, like);
            ps.setString(i++, like);
            ps.setString(i++, like);
            if (adaStatus) {
                ps.setString(i++, status);
            }
            if (dari != null) {
                ps.setDate(i++, Date.valueOf(dari));
            }
            if (sampai != null) {
                ps.setDate(i++, Date.valueOf(sampai));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakanHeader(rs));
                }
            }
        }
        // total tiap nota diambil dari detail (agregasi satu query agar tidak N+1)
        isiTotal(hasil);
        return hasil;
    }

    /** Memuat nota lengkap beserta detail. */
    public Servis cariById(int id) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            return muat(c, SELECT_HEADER + "WHERE s.id = ?", ps -> ps.setInt(1, id));
        }
    }

    public Servis cariByNo(String noServis) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            return muat(c, SELECT_HEADER + "WHERE s.no_servis = ?", ps -> ps.setString(1, noServis));
        }
    }

    @FunctionalInterface
    private interface Pengisi {
        void isi(PreparedStatement ps) throws SQLException;
    }

    private Servis muat(Connection c, String sql, Pengisi pengisi) throws SQLException {
        Servis s;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            pengisi.isi(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                s = petakanHeader(rs);
            }
        }
        try (PreparedStatement ps = c.prepareStatement(SQL_DETAIL_BASE + "WHERE d.servis_id = ? ORDER BY d.id")) {
            ps.setInt(1, s.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    petakanDetail(rs, s);
                }
            }
        }
        return s;
    }

    private Servis petakanHeader(ResultSet rs) throws SQLException {
        String jenis = rs.getString("p_jenis");
        Pelanggan p = PelangganFactory.buat(jenis, rs.getInt("p_id"), rs.getString("p_nama"), rs.getString("p_hp"),
                "MEMBER".equals(jenis) ? rs.getString("p_member") : rs.getString("p_alamat"));
        Petugas pt = new Petugas(rs.getInt("pt_id"), rs.getString("pt_user"), null, rs.getString("pt_nama"));
        Servis s = new Servis(rs.getDate("tanggal").toLocalDate(), p, pt, rs.getString("no_polisi"), rs.getString("keluhan"));
        s.setId(rs.getInt("id"));
        s.setNoServis(rs.getString("no_servis"));
        s.setStatus(StatusServis.valueOf(rs.getString("status")));
        Date selesai = rs.getDate("tgl_selesai");
        s.setTglSelesai(selesai == null ? null : selesai.toLocalDate());
        return s;
    }

    /** Daftar nota butuh total: seluruh detail dimuat dengan SATU query untuk semua nota. */
    private void isiTotal(List<Servis> daftar) throws SQLException {
        if (daftar.isEmpty()) {
            return;
        }
        java.util.Map<Integer, Servis> peta = new java.util.HashMap<>();
        StringBuilder in = new StringBuilder();
        for (Servis s : daftar) {
            peta.put(s.getId(), s);
            in.append(in.length() == 0 ? "?" : ",?");
        }
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_DETAIL_BASE + "WHERE d.servis_id IN (" + in + ") ORDER BY d.id")) {
            int i = 1;
            for (Servis s : daftar) {
                ps.setInt(i++, s.getId());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    petakanDetail(rs, peta.get(rs.getInt("servis_id")));
                }
            }
        }
    }

    private static final String SQL_DETAIL_BASE =
            "SELECT d.id AS d_id, d.servis_id, d.jumlah, d.harga_satuan, d.subtotal, "
            + "i.id, i.kode, i.nama, i.jenis, i.harga, i.stok, i.merk, i.estimasi_menit "
            + "FROM detail_servis d JOIN item_servis i ON i.id = d.item_id ";

    private void petakanDetail(ResultSet rs, Servis s) throws SQLException {
        ItemServis item = ItemServisDao.petakan(rs);
        s.tambahDetail(rs.getInt("d_id"), item, rs.getInt("jumlah"), rs.getLong("harga_satuan"), rs.getLong("subtotal"));
    }
}

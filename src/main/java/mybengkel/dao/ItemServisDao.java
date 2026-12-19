package mybengkel.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import mybengkel.model.ItemServis;
import mybengkel.model.ItemServisFactory;
import mybengkel.util.DataDuplikatException;
import mybengkel.util.Koneksi;

/** Akses tabel item_servis (jasa dan sparepart). */
public class ItemServisDao implements Dao<ItemServis> {

    private static final String KOLOM = "id, kode, nama, jenis, harga, stok, merk, estimasi_menit";

    @Override
    public void simpan(ItemServis item) throws SQLException, DataDuplikatException {
        cekKodeDuplikat(item);
        String sql = "INSERT INTO item_servis (kode, nama, jenis, harga, stok, merk, estimasi_menit) VALUES (?,?,?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isi(ps, item);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) {
                    item.setId(k.getInt(1));
                }
            }
        }
    }

    @Override
    public void ubah(ItemServis item) throws SQLException, DataDuplikatException {
        cekKodeDuplikat(item);
        String sql = "UPDATE item_servis SET kode=?, nama=?, jenis=?, harga=?, stok=?, merk=?, estimasi_menit=? WHERE id=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, item);
            ps.setInt(8, item.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM item_servis WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<ItemServis> cariSemua() throws SQLException {
        return cari("");
    }

    /** Overloading (F1): cari berdasarkan kode atau nama. */
    public List<ItemServis> cari(String kata) throws SQLException {
        return cari(kata, null);
    }

    /** Overloading (F1): cari dengan filter jenis (null/"SEMUA" = semua). */
    public List<ItemServis> cari(String kata, String jenis) throws SQLException {
        boolean semua = jenis == null || jenis.isBlank() || "SEMUA".equals(jenis);
        String sql = "SELECT " + KOLOM + " FROM item_servis WHERE (kode LIKE ? OR nama LIKE ?)"
                + (semua ? "" : " AND jenis = ?") + " ORDER BY kode";
        String like = "%" + (kata == null ? "" : kata.trim()) + "%";
        List<ItemServis> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            if (!semua) {
                ps.setString(3, jenis);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
            }
        }
        return hasil;
    }

    public ItemServis cariById(int id) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            return cariById(c, id);
        }
    }

    /** Versi yang memakai koneksi milik pemanggil (agar ikut transaksi yang sama). */
    ItemServis cariById(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM item_servis WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    static ItemServis petakan(ResultSet rs) throws SQLException {
        String jenis = rs.getString("jenis");
        String khusus = "JASA".equals(jenis) ? rs.getString("estimasi_menit") : rs.getString("merk");
        return ItemServisFactory.buat(jenis, rs.getInt("id"), rs.getString("kode"), rs.getString("nama"),
                rs.getLong("harga"), rs.getInt("stok"), khusus);
    }

    private void isi(PreparedStatement ps, ItemServis i) throws SQLException {
        ps.setString(1, i.getKode());
        ps.setString(2, i.getNama());
        ps.setString(3, i.getJenis());
        ps.setLong(4, i.getHarga());
        ps.setInt(5, i.getStok());
        ps.setString(6, i.getMerk());                 // null untuk JASA
        if (i.getEstimasiMenit() == null) {            // null untuk SPAREPART
            ps.setNull(7, java.sql.Types.INTEGER);
        } else {
            ps.setInt(7, i.getEstimasiMenit());
        }
    }

    private void cekKodeDuplikat(ItemServis i) throws SQLException, DataDuplikatException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM item_servis WHERE kode=? AND id<>?")) {
            ps.setString(1, i.getKode());
            ps.setInt(2, i.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    throw new DataDuplikatException("Kode item '" + i.getKode() + "' sudah dipakai.");
                }
            }
        }
    }
}

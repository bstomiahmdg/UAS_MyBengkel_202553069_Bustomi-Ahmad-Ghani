package mybengkel.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import mybengkel.model.Pelanggan;
import mybengkel.model.PelangganFactory;
import mybengkel.util.DataDuplikatException;
import mybengkel.util.Koneksi;

/** Akses tabel pelanggan. Semua query memakai PreparedStatement dan try-with-resources. */
public class PelangganDao implements Dao<Pelanggan> {

    private static final String KOLOM = "id, nama, no_hp, jenis, alamat, no_member";

    @Override
    public void simpan(Pelanggan p) throws SQLException, DataDuplikatException {
        cekDuplikat(p);
        String sql = "INSERT INTO pelanggan (nama, no_hp, jenis, alamat, no_member) VALUES (?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isi(ps, p);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) {
                    p.setId(k.getInt(1));
                }
            }
        }
    }

    @Override
    public void ubah(Pelanggan p) throws SQLException, DataDuplikatException {
        cekDuplikat(p);
        String sql = "UPDATE pelanggan SET nama=?, no_hp=?, jenis=?, alamat=?, no_member=? WHERE id=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, p);
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pelanggan WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Pelanggan> cariSemua() throws SQLException {
        return cari("");
    }

    /** Overloading (F1): cari berdasarkan nama / no. HP / no. member. */
    public List<Pelanggan> cari(String kata) throws SQLException {
        return cari(kata, null);
    }

    /** Overloading (F1): cari dengan tambahan filter jenis (null/"SEMUA" = semua jenis). */
    public List<Pelanggan> cari(String kata, String jenis) throws SQLException {
        boolean semuaJenis = jenis == null || jenis.isBlank() || "SEMUA".equals(jenis);
        String sql = "SELECT " + KOLOM + " FROM pelanggan "
                + "WHERE (nama LIKE ? OR no_hp LIKE ? OR no_member LIKE ?)"
                + (semuaJenis ? "" : " AND jenis = ?") + " ORDER BY nama";
        String like = "%" + (kata == null ? "" : kata.trim()) + "%";
        List<Pelanggan> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            if (!semuaJenis) {
                ps.setString(4, jenis);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
            }
        }
        return hasil;
    }

    public Pelanggan cariById(int id) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM pelanggan WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    /** Dipakai juga oleh ServisDao yang sudah memegang koneksi sendiri. */
    static Pelanggan petakan(ResultSet rs) throws SQLException {
        String jenis = rs.getString("jenis");
        String khusus = "MEMBER".equals(jenis) ? rs.getString("no_member") : rs.getString("alamat");
        return PelangganFactory.buat(jenis, rs.getInt("id"), rs.getString("nama"), rs.getString("no_hp"), khusus);
    }

    private void isi(PreparedStatement ps, Pelanggan p) throws SQLException {
        ps.setString(1, p.getNama());
        ps.setString(2, p.getNoHp());
        ps.setString(3, p.getJenis());
        ps.setString(4, p.getAlamat());       // null untuk MEMBER
        ps.setString(5, p.getNoMember());     // null untuk REGULER
    }

    private void cekDuplikat(Pelanggan p) throws SQLException, DataDuplikatException {
        String sql = "SELECT no_hp, no_member FROM pelanggan WHERE (no_hp = ? OR (no_member IS NOT NULL AND no_member = ?)) AND id <> ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNoHp());
            ps.setString(2, p.getNoMember());
            ps.setInt(3, p.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    if (p.getNoHp().equals(rs.getString("no_hp"))) {
                        throw new DataDuplikatException("No. HP " + p.getNoHp() + " sudah terdaftar.");
                    }
                    throw new DataDuplikatException("No. member " + p.getNoMember() + " sudah terdaftar.");
                }
            }
        }
    }
}

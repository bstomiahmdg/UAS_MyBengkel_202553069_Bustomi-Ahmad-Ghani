package mybengkel.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import mybengkel.model.Petugas;
import mybengkel.util.HashUtil;
import mybengkel.util.Koneksi;

/** Akses tabel petugas (login). */
public class PetugasDao {

    /** @return Petugas bila username dan password cocok, selain itu null. */
    public Petugas login(String username, String password) throws SQLException {
        String sql = "SELECT id, username, password, nama FROM petugas WHERE username=? AND password=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, HashUtil.sha256(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Petugas(rs.getInt("id"), rs.getString("username"),
                            rs.getString("password"), rs.getString("nama"));
                }
                return null;
            }
        }
    }

    public List<Petugas> cariSemua() throws SQLException {
        List<Petugas> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT id, username, password, nama FROM petugas");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Petugas(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4)));
            }
        }
        return hasil;
    }
}

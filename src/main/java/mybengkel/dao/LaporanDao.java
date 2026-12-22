package mybengkel.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import mybengkel.report.RekapPelanggan;
import mybengkel.util.Koneksi;

/** Query laporan (JOIN + agregasi). */
public class LaporanDao {

    /**
     * L2: rekap per pelanggan pada periode tertentu (nota BATAL tidak dihitung).
     * JOIN 3 tabel (servis, pelanggan, detail_servis) + COUNT/SUM/GROUP BY.
     * Diskon diambil lewat subquery agar tidak terhitung ganda akibat JOIN ke detail.
     */
    public List<RekapPelanggan> rekapPeriode(LocalDate dari, LocalDate sampai) throws SQLException {
        String sql = "SELECT p.nama, p.jenis, COUNT(DISTINCT s.id) AS jml_servis, SUM(d.jumlah) AS jml_item, "
                + "SUM(d.subtotal) AS total_biaya, "
                + "(SELECT COALESCE(SUM(s2.diskon), 0) FROM servis s2 WHERE s2.pelanggan_id = p.id "
                + "   AND s2.tanggal BETWEEN ? AND ? AND s2.status <> 'BATAL') AS total_diskon "
                + "FROM servis s "
                + "JOIN pelanggan p ON p.id = s.pelanggan_id "
                + "JOIN detail_servis d ON d.servis_id = s.id "
                + "WHERE s.tanggal BETWEEN ? AND ? AND s.status <> 'BATAL' "
                + "GROUP BY p.id, p.nama, p.jenis "
                + "ORDER BY total_biaya DESC, p.nama";
        List<RekapPelanggan> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dari));
            ps.setDate(2, Date.valueOf(sampai));
            ps.setDate(3, Date.valueOf(dari));
            ps.setDate(4, Date.valueOf(sampai));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new RekapPelanggan(rs.getString("nama"), rs.getString("jenis"),
                            rs.getInt("jml_servis"), rs.getInt("jml_item"),
                            rs.getLong("total_biaya"), rs.getLong("total_diskon")));
                }
            }
        }
        return hasil;
    }
}

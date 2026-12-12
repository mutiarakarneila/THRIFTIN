package basisdata;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import eksepsi.KesalahanBasisDataException;
import model.Pengguna;
import model.Peran;

/** Penyimpanan akun di tabel pengguna pada MySQL. Seluruh perintah memakai PreparedStatement. */
public class PenggunaDAOMySQL implements PenggunaDAO {

    @Override
    public void simpan(Pengguna p) throws KesalahanBasisDataException {
        String sql = "INSERT INTO pengguna (username, nama, peran, hash_sandi) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = KoneksiDB.getInstance().getKoneksi()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getUsername());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getPeran().name());
            ps.setString(4, p.getHashSandi());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    p.setId(kunci.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal menyimpan akun " + p.getUsername(), e);
        }
    }

    @Override
    public Pengguna cariUsername(String username) throws KesalahanBasisDataException {
        String sql = "SELECT id, username, nama, peran, hash_sandi FROM pengguna WHERE username = ?";
        try (PreparedStatement ps = KoneksiDB.getInstance().getKoneksi().prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Pengguna(rs.getInt("id"), rs.getString("username"),
                        rs.getString("nama"), Peran.valueOf(rs.getString("peran")),
                        rs.getString("hash_sandi"));
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal mencari akun " + username, e);
        }
    }
}

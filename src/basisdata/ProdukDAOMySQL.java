package basisdata;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import eksepsi.KesalahanBasisDataException;
import model.KondisiBarang;
import model.Produk;

/** Penyimpanan produk di tabel produk pada MySQL. Seluruh perintah memakai PreparedStatement. */
public class ProdukDAOMySQL implements ProdukDAO {

    private static final String KOLOM =
            "id, id_penjual, nama, kategori, ukuran, kondisi, harga, stok, deskripsi, foto";

    private Connection koneksi() throws SQLException {
        return KoneksiDB.getInstance().getKoneksi();
    }

    @Override
    public void simpan(Produk p) throws KesalahanBasisDataException {
        String sql = "INSERT INTO produk (id_penjual, nama, kategori, ukuran, kondisi, harga, "
                + "stok, deskripsi, foto) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = koneksi().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getIdPenjual());
            isiNilai(ps, p, 2);
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    p.setId(kunci.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal menyimpan produk " + p.getNama(), e);
        }
    }

    @Override
    public void perbarui(Produk p) throws KesalahanBasisDataException {
        String sql = "UPDATE produk SET nama = ?, kategori = ?, ukuran = ?, kondisi = ?, "
                + "harga = ?, stok = ?, deskripsi = ?, foto = ? WHERE id = ?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            isiNilai(ps, p, 1);
            ps.setInt(9, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal memperbarui produk " + p.getNama(), e);
        }
    }

    @Override
    public void hapus(int id) throws KesalahanBasisDataException {
        try (PreparedStatement ps = koneksi().prepareStatement("DELETE FROM produk WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal menghapus produk nomor " + id, e);
        }
    }

    @Override
    public Produk cariId(int id) throws KesalahanBasisDataException {
        List<Produk> hasil = ambil("SELECT " + KOLOM + " FROM produk WHERE id = ?", id);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    @Override
    public List<Produk> semua() throws KesalahanBasisDataException {
        return ambil("SELECT " + KOLOM + " FROM produk ORDER BY id DESC", null);
    }

    @Override
    public List<Produk> milikPenjual(int idPenjual) throws KesalahanBasisDataException {
        return ambil("SELECT " + KOLOM + " FROM produk WHERE id_penjual = ? ORDER BY id DESC",
                idPenjual);
    }

    // mengisi delapan kolom yang sama untuk INSERT dan UPDATE, mulai dari nomor awal
    private void isiNilai(PreparedStatement ps, Produk p, int awal) throws SQLException {
        ps.setString(awal, p.getNama());
        ps.setString(awal + 1, p.getKategori());
        ps.setString(awal + 2, p.getUkuran());
        ps.setString(awal + 3, p.getKondisi().name());
        ps.setLong(awal + 4, p.getHarga());
        ps.setInt(awal + 5, p.getStok());
        ps.setString(awal + 6, p.getDeskripsi());
        ps.setString(awal + 7, p.getFoto());
    }

    private List<Produk> ambil(String sql, Integer parameter) throws KesalahanBasisDataException {
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            if (parameter != null) {
                ps.setInt(1, parameter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Produk> hasil = new ArrayList<>();
                while (rs.next()) {
                    hasil.add(new Produk(rs.getInt("id"), rs.getInt("id_penjual"),
                            rs.getString("nama"), rs.getString("kategori"),
                            rs.getString("ukuran"),
                            KondisiBarang.valueOf(rs.getString("kondisi")),
                            rs.getLong("harga"), rs.getInt("stok"), rs.getString("deskripsi"),
                            rs.getString("foto")));
                }
                return hasil;
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal membaca produk", e);
        }
    }
}

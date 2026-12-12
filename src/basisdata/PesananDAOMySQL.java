package basisdata;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import eksepsi.KesalahanBasisDataException;
import eksepsi.StokTidakCukupException;
import model.DetailPesanan;
import model.Pesanan;
import model.StatusPesanan;

/**
 * Penyimpanan pesanan di tabel pesanan dan detail_pesanan pada MySQL.
 * Menyimpan pesanan memakai transaksi: pesanan, detail, dan pengurangan stok
 * sukses semuanya atau dibatalkan semuanya (rollback).
 */
public class PesananDAOMySQL implements PesananDAO {

    @Override
    public void simpan(Pesanan pesanan) throws KesalahanBasisDataException, StokTidakCukupException {
        Connection k = null;
        boolean autoCommitAwal = true;
        try {
            k = KoneksiDB.getInstance().getKoneksi();
            autoCommitAwal = k.getAutoCommit();
            k.setAutoCommit(false);

            String sqlPesanan = "INSERT INTO pesanan (id_pembeli, id_penjual, penerima, alamat, tanggal, "
                    + "metode, biaya_tambahan, kurir, berat_gram, ongkir, total, status, no_resi) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = k.prepareStatement(sqlPesanan, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, pesanan.getIdPembeli());
                ps.setInt(2, pesanan.getIdPenjual());
                ps.setString(3, pesanan.getPenerima());
                ps.setString(4, pesanan.getAlamat());
                ps.setTimestamp(5, Timestamp.valueOf(pesanan.getTanggal()));
                ps.setString(6, pesanan.getNamaMetode());
                ps.setLong(7, pesanan.getBiayaTambahan());
                ps.setString(8, pesanan.getKurir());
                ps.setInt(9, pesanan.getBeratGram());
                ps.setLong(10, pesanan.getOngkir());
                ps.setLong(11, pesanan.total());
                ps.setString(12, pesanan.getStatus().name());
                ps.setString(13, pesanan.getNoResi());
                ps.executeUpdate();
                try (ResultSet kunci = ps.getGeneratedKeys()) {
                    if (kunci.next()) {
                        pesanan.setId(kunci.getInt(1));
                    }
                }
            }

            // syarat "stok >= jumlah" ikut di dalam UPDATE, jadi pemeriksaan dan pengurangan
            // terjadi sekaligus dan tidak bisa disalip pembeli lain di antara keduanya
            String sqlStok = "UPDATE produk SET stok = stok - ? WHERE id = ? AND stok >= ?";
            String sqlDetail = "INSERT INTO detail_pesanan (id_pesanan, id_produk, nama_produk, "
                    + "jumlah, harga_satuan) VALUES (?, ?, ?, ?, ?)";
            for (DetailPesanan d : pesanan.getDetail()) {
                try (PreparedStatement ps = k.prepareStatement(sqlStok)) {
                    ps.setInt(1, d.getJumlah());
                    ps.setInt(2, d.getIdProduk());
                    ps.setInt(3, d.getJumlah());
                    if (ps.executeUpdate() == 0) {
                        k.rollback();
                        throw new StokTidakCukupException(d.getNamaProduk(), stokSaatIni(k, d.getIdProduk()));
                    }
                }
                try (PreparedStatement ps = k.prepareStatement(sqlDetail)) {
                    ps.setInt(1, pesanan.getId());
                    ps.setInt(2, d.getIdProduk());
                    ps.setString(3, d.getNamaProduk());
                    ps.setInt(4, d.getJumlah());
                    ps.setLong(5, d.getHargaSatuan());
                    ps.executeUpdate();
                }
            }
            k.commit();
        } catch (SQLException e) {
            batalkan(k);
            throw new KesalahanBasisDataException("Gagal menyimpan pesanan", e);
        } finally {
            kembalikanAutoCommit(k, autoCommitAwal);
        }
    }

    @Override
    public List<Pesanan> riwayat(int idPembeli) throws KesalahanBasisDataException {
        return ambil("WHERE id_pembeli = ?", idPembeli);
    }

    @Override
    public List<Pesanan> masuk(int idPenjual) throws KesalahanBasisDataException {
        return ambil("WHERE id_penjual = ?", idPenjual);
    }

    @Override
    public void perbarui(Pesanan pesanan) throws KesalahanBasisDataException {
        String sql = "UPDATE pesanan SET status = ?, no_resi = ? WHERE id = ?";
        try (PreparedStatement ps = KoneksiDB.getInstance().getKoneksi().prepareStatement(sql)) {
            ps.setString(1, pesanan.getStatus().name());
            ps.setString(2, pesanan.getNoResi());
            ps.setInt(3, pesanan.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal memperbarui pesanan nomor " + pesanan.getId(), e);
        }
    }

    // membaca pesanan beserta detailnya; syarat WHERE dipilih pemanggil (pembeli atau penjual)
    private List<Pesanan> ambil(String syarat, int parameter) throws KesalahanBasisDataException {
        String sql = "SELECT id, id_pembeli, id_penjual, penerima, alamat, tanggal, metode, "
                + "biaya_tambahan, kurir, berat_gram, ongkir, status, no_resi FROM pesanan " + syarat
                + " ORDER BY tanggal DESC, id DESC";
        String sqlDetail = "SELECT id_produk, nama_produk, jumlah, harga_satuan "
                + "FROM detail_pesanan WHERE id_pesanan = ?";
        List<Pesanan> hasil = new ArrayList<>();
        try {
            Connection k = KoneksiDB.getInstance().getKoneksi();
            try (PreparedStatement ps = k.prepareStatement(sql)) {
                ps.setInt(1, parameter);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        hasil.add(new Pesanan(rs.getInt("id"), rs.getInt("id_pembeli"),
                                rs.getInt("id_penjual"), rs.getString("penerima"),
                                rs.getString("alamat"), rs.getTimestamp("tanggal").toLocalDateTime(),
                                rs.getString("metode"), rs.getLong("biaya_tambahan"),
                                rs.getString("kurir"), rs.getInt("berat_gram"), rs.getLong("ongkir"),
                                StatusPesanan.dariNama(rs.getString("status")),
                                rs.getString("no_resi")));
                    }
                }
            }
            for (Pesanan p : hasil) {
                try (PreparedStatement ps = k.prepareStatement(sqlDetail)) {
                    ps.setInt(1, p.getId());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            p.tambahDetail(new DetailPesanan(rs.getInt("id_produk"),
                                    rs.getString("nama_produk"), rs.getInt("jumlah"),
                                    rs.getLong("harga_satuan")));
                        }
                    }
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal membaca pesanan", e);
        }
    }

    private int stokSaatIni(Connection k, int idProduk) throws SQLException {
        try (PreparedStatement ps = k.prepareStatement("SELECT stok FROM produk WHERE id = ?")) {
            ps.setInt(1, idProduk);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private void batalkan(Connection k) {
        if (k != null) {
            try {
                k.rollback();
            } catch (SQLException e) {
                System.err.println("Rollback gagal: " + e.getMessage());
            }
        }
    }

    private void kembalikanAutoCommit(Connection k, boolean awal) {
        if (k != null) {
            try {
                k.setAutoCommit(awal);
            } catch (SQLException e) {
                System.err.println("Gagal mengembalikan auto-commit: " + e.getMessage());
            }
        }
    }
}

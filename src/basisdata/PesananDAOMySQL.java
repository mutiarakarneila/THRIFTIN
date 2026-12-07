package basisdata;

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

            String sqlPesanan = "INSERT INTO pesanan (id_pembeli, tanggal, metode, biaya_tambahan, "
                    + "total) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = k.prepareStatement(sqlPesanan, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, pesanan.getIdPembeli());
                ps.setTimestamp(2, Timestamp.valueOf(pesanan.getTanggal()));
                ps.setString(3, pesanan.getNamaMetode());
                ps.setLong(4, pesanan.getBiayaTambahan());
                ps.setLong(5, pesanan.total());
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
        String sql = "SELECT id, tanggal, metode, biaya_tambahan FROM pesanan "
                + "WHERE id_pembeli = ? ORDER BY tanggal DESC, id DESC";
        String sqlDetail = "SELECT id_produk, nama_produk, jumlah, harga_satuan "
                + "FROM detail_pesanan WHERE id_pesanan = ?";
        List<Pesanan> hasil = new ArrayList<>();
        try {
            Connection k = KoneksiDB.getInstance().getKoneksi();
            try (PreparedStatement ps = k.prepareStatement(sql)) {
                ps.setInt(1, idPembeli);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        hasil.add(new Pesanan(rs.getInt("id"), idPembeli,
                                rs.getTimestamp("tanggal").toLocalDateTime(),
                                rs.getString("metode"), rs.getLong("biaya_tambahan")));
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
            throw new KesalahanBasisDataException("Gagal membaca riwayat pesanan", e);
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

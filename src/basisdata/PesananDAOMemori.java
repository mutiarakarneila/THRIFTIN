package basisdata;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import eksepsi.StokTidakCukupException;
import model.DetailPesanan;
import model.Pesanan;
import model.Produk;

/**
 * Penyimpanan pesanan di memori. Memakai ProdukDAO yang sama dengan layanan lain agar
 * pengurangan stok terlihat di katalog, sama seperti ketika memakai MySQL.
 */
public class PesananDAOMemori implements PesananDAO {
    private final ProdukDAO produkDAO;
    private final List<Pesanan> data = new ArrayList<>();
    private int idBerikut = 1;

    public PesananDAOMemori(ProdukDAO produkDAO) {
        this.produkDAO = produkDAO;
    }

    @Override
    public synchronized void simpan(Pesanan pesanan)
            throws eksepsi.KesalahanBasisDataException, StokTidakCukupException {
        // tahap 1: periksa semua stok lebih dulu, tanpa mengubah apa pun
        for (DetailPesanan d : pesanan.getDetail()) {
            Produk p = produkDAO.cariId(d.getIdProduk());
            if (p == null || p.getStok() < d.getJumlah()) {
                throw new StokTidakCukupException(d.getNamaProduk(), p == null ? 0 : p.getStok());
            }
        }
        // tahap 2: baru kurangi stok dan simpan pesanan
        for (DetailPesanan d : pesanan.getDetail()) {
            Produk p = produkDAO.cariId(d.getIdProduk());
            p.setStok(p.getStok() - d.getJumlah());
            produkDAO.perbarui(p);
        }
        pesanan.setId(idBerikut++);
        data.add(pesanan);
    }

    @Override
    public synchronized List<Pesanan> riwayat(int idPembeli) {
        List<Pesanan> hasil = new ArrayList<>();
        for (Pesanan p : data) {
            if (p.getIdPembeli() == idPembeli) {
                hasil.add(p);
            }
        }
        hasil.sort(Comparator.comparing(Pesanan::getTanggal).reversed());
        return hasil;
    }

    @Override
    public synchronized List<Pesanan> masuk(int idPenjual) {
        List<Pesanan> hasil = new ArrayList<>();
        for (Pesanan p : data) {
            if (p.getIdPenjual() == idPenjual) {
                hasil.add(p);
            }
        }
        hasil.sort(Comparator.comparing(Pesanan::getTanggal).reversed());
        return hasil;
    }

    // objek yang sama sudah tersimpan di daftar ini, jadi tidak ada yang perlu disalin ulang
    @Override
    public synchronized void perbarui(Pesanan pesanan) {
        for (int i = 0; i < data.size(); i++) {
            if (data.get(i).getId() == pesanan.getId()) {
                data.set(i, pesanan);
            }
        }
    }
}

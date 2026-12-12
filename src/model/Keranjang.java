package model;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import eksepsi.DataTidakValidException;
import eksepsi.StokTidakCukupException;

/** Keranjang belanja milik satu pembeli selama aplikasi terbuka. Tidak disimpan ke basis data. */
public class Keranjang {
    private final List<ItemKeranjang> item = new ArrayList<>();

    /**
     * Menambah produk ke keranjang. Bila produk sudah ada, jumlahnya ditambah.
     *
     * Total jumlah produk di keranjang tidak boleh melebihi stok yang ada saat ini.
     *
     * @throws DataTidakValidException bila jumlah nol atau negatif
     * @throws StokTidakCukupException bila jumlah akhir melebihi stok
     */
    public void tambah(Produk produk, int jumlah)
            throws DataTidakValidException, StokTidakCukupException {
        if (jumlah <= 0) {
            throw new DataTidakValidException("Jumlah", "Jumlah harus lebih dari nol.");
        }
        ItemKeranjang ada = cari(produk.getId());
        int jumlahAkhir = jumlah + (ada == null ? 0 : ada.getJumlah());
        if (jumlahAkhir > produk.getStok()) {
            throw new StokTidakCukupException(produk.getNama(), produk.getStok());
        }
        if (ada == null) {
            item.add(new ItemKeranjang(produk, jumlah));
        } else {
            ada.setJumlah(jumlahAkhir);
        }
    }

    public void hapus(int idProduk) {
        item.removeIf(i -> i.getProduk().getId() == idProduk);
    }

    public void kosongkan() {
        item.clear();
    }

    public boolean kosong() {
        return item.isEmpty();
    }

    public List<ItemKeranjang> daftar() {
        return Collections.unmodifiableList(item);
    }

    public long subtotal() {
        long total = 0;
        for (ItemKeranjang i : item) {
            total += i.subtotal();
        }
        return total;
    }

    public int totalBarang() {
        int total = 0;
        for (ItemKeranjang i : item) {
            total += i.getJumlah();
        }
        return total;
    }

    private ItemKeranjang cari(int idProduk) {
        for (ItemKeranjang i : item) {
            if (i.getProduk().getId() == idProduk) {
                return i;
            }
        }
        return null;
    }
}

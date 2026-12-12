package basisdata;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.util.List;
import eksepsi.KesalahanBasisDataException;
import eksepsi.StokTidakCukupException;
import model.Pesanan;

/** Pola DAO: kontrak penyimpanan pesanan. */
public interface PesananDAO {

    /**
     * Menyimpan pesanan sekaligus mengurangi stok setiap produk di dalamnya.
     *
     * Kedua langkah itu harus berhasil bersama atau gagal bersama. Bila salah satu produk
     * stoknya sudah tidak cukup, tidak ada stok yang berkurang dan pesanan tidak tersimpan.
     *
     * @throws StokTidakCukupException bila ada produk yang stoknya tidak mencukupi
     */
    void simpan(Pesanan pesanan) throws KesalahanBasisDataException, StokTidakCukupException;

    /** @return pesanan milik satu pembeli, yang terbaru di urutan pertama */
    List<Pesanan> riwayat(int idPembeli) throws KesalahanBasisDataException;

    /** @return pesanan yang masuk ke satu penjual, yang terbaru di urutan pertama */
    List<Pesanan> masuk(int idPenjual) throws KesalahanBasisDataException;

    /** Menyimpan perubahan status dan nomor resi sebuah pesanan yang sudah ada. */
    void perbarui(Pesanan pesanan) throws KesalahanBasisDataException;
}

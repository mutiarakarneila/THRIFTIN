package layanan;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import eksepsi.DataTidakValidException;
import model.Produk;

/** Memeriksa data produk sebelum disimpan. Berhenti pada kesalahan pertama. */
public class ValidatorProduk {
    public static final long HARGA_MINIMAL = 1000;

    /**
     * Aturan: nama dan kategori tidak boleh kosong, ukuran wajib diisi (tulis "All" bila
     * tidak berlaku), harga minimal Rp1.000, dan stok tidak boleh negatif. Stok nol boleh,
     * artinya barang sudah habis tetapi masih tercatat.
     *
     * @throws DataTidakValidException bila ada aturan yang dilanggar; eksepsi menyebut isian yang salah
     */
    public void periksa(Produk p) throws DataTidakValidException {
        if (p.getNama() == null || p.getNama().isBlank()) {
            throw new DataTidakValidException("Nama", "Nama barang tidak boleh kosong.");
        }
        if (p.getKategori() == null || p.getKategori().isBlank()) {
            throw new DataTidakValidException("Kategori", "Kategori harus dipilih.");
        }
        if (p.getUkuran() == null || p.getUkuran().isBlank()) {
            throw new DataTidakValidException("Ukuran", "Ukuran tidak boleh kosong, tulis All bila tidak berlaku.");
        }
        if (p.getHarga() < HARGA_MINIMAL) {
            throw new DataTidakValidException("Harga", "Harga minimal Rp1.000.");
        }
        if (p.getStok() < 0) {
            throw new DataTidakValidException("Stok", "Stok tidak boleh negatif.");
        }
    }
}

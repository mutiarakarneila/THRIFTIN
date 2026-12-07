package layanan;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.time.LocalDateTime;
import java.util.List;
import basisdata.PesananDAO;
import basisdata.ProdukDAO;
import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import eksepsi.StokTidakCukupException;
import model.DetailPesanan;
import model.ItemKeranjang;
import model.Keranjang;
import model.Pengguna;
import model.Pesanan;
import model.Produk;
import pembayaran.MetodePembayaran;

/** Proses checkout: mengubah isi keranjang menjadi pesanan dan mengurangi stok. */
public class LayananBelanja {
    private final ProdukDAO produkDAO;
    private final PesananDAO pesananDAO;

    public LayananBelanja(ProdukDAO produkDAO, PesananDAO pesananDAO) {
        this.produkDAO = produkDAO;
        this.pesananDAO = pesananDAO;
    }

    /**
     * Membayar isi keranjang.
     *
     * Urutannya: periksa siapa yang membeli, baca ulang stok terbaru dari basis data (stok
     * di keranjang bisa sudah basi bila pembeli lain lebih dulu membeli), hitung biaya
     * lewat metode pembayaran yang dipilih, lalu simpan pesanan. Keranjang hanya dikosongkan
     * bila penyimpanan berhasil, sehingga pembeli tidak kehilangan isi keranjangnya saat gagal.
     *
     * @return pesanan yang sudah tersimpan, lengkap dengan nomornya
     * @throws DataTidakValidException bila yang membeli bukan pembeli, keranjang kosong,
     *         atau pembeli mencoba membeli barangnya sendiri
     * @throws StokTidakCukupException bila ada barang yang sudah habis atau stoknya kurang
     */
    public Pesanan bayar(Pengguna pembeli, Keranjang keranjang, MetodePembayaran metode)
            throws DataTidakValidException, StokTidakCukupException, KesalahanBasisDataException {
        if (pembeli.adalahPenjual()) {
            throw new DataTidakValidException("Akun", "Akun penjual tidak dapat berbelanja.");
        }
        if (keranjang.kosong()) {
            throw new DataTidakValidException("Keranjang", "Keranjang masih kosong.");
        }
        long subtotal = 0;
        for (ItemKeranjang item : keranjang.daftar()) {
            Produk terbaru = produkDAO.cariId(item.getProduk().getId());
            if (terbaru == null) {
                throw new StokTidakCukupException(item.getProduk().getNama(), 0);
            }
            if (terbaru.getIdPenjual() == pembeli.getId()) {
                throw new DataTidakValidException("Keranjang", "Tidak dapat membeli barang sendiri.");
            }
            if (terbaru.getStok() < item.getJumlah()) {
                throw new StokTidakCukupException(terbaru.getNama(), terbaru.getStok());
            }
            subtotal += terbaru.getHarga() * item.getJumlah();
        }

        Pesanan pesanan = new Pesanan(0, pembeli.getId(), LocalDateTime.now(), metode.nama(),
                metode.biayaTambahan(subtotal));
        for (ItemKeranjang item : keranjang.daftar()) {
            Produk p = item.getProduk();
            pesanan.tambahDetail(new DetailPesanan(p.getId(), p.getNama(), item.getJumlah(), p.getHarga()));
        }
        pesananDAO.simpan(pesanan);
        keranjang.kosongkan();
        return pesanan;
    }

    public List<Pesanan> riwayat(Pengguna pembeli) throws KesalahanBasisDataException {
        return pesananDAO.riwayat(pembeli.getId());
    }
}

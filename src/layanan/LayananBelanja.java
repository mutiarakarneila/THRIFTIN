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
import pengiriman.BeratBarang;
import pengiriman.JasaPengiriman;

/** Proses checkout: mengubah isi keranjang menjadi pesanan dan mengurangi stok. */
public class LayananBelanja {
    public static final int ALAMAT_MINIMAL = 10;
    public static final int ALAMAT_MAKSIMAL = 255;
    public static final int RESI_MINIMAL = 6;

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
     * Satu pesanan hanya boleh berisi barang dari satu penjual, karena penjual itulah yang
     * mengirimkannya. Alamat pengiriman dan jasa pengiriman wajib diisi. Ongkos kirim dihitung
     * oleh jasa yang dipilih dari perkiraan berat barang (BeratBarang); biaya metode pembayaran
     * tetap dihitung dari harga barang saja, tanpa ongkos kirim.
     *
     * @throws DataTidakValidException bila yang membeli bukan pembeli, keranjang kosong,
     *         jasa pengiriman belum dipilih, alamat terlalu pendek, barangnya dari beberapa
     *         penjual, atau pembeli mencoba membeli barangnya sendiri
     * @throws StokTidakCukupException bila ada barang yang sudah habis atau stoknya kurang
     */
    public Pesanan bayar(Pengguna pembeli, Keranjang keranjang, MetodePembayaran metode,
                         JasaPengiriman jasa, String alamat)
            throws DataTidakValidException, StokTidakCukupException, KesalahanBasisDataException {
        if (pembeli.adalahPenjual()) {
            throw new DataTidakValidException("Akun", "Akun penjual tidak dapat berbelanja.");
        }
        if (keranjang.kosong()) {
            throw new DataTidakValidException("Keranjang", "Keranjang masih kosong.");
        }
        if (jasa == null) {
            throw new DataTidakValidException("Pengiriman", "Pilih jasa pengiriman.");
        }
        String alamatBersih = alamat == null ? "" : alamat.trim();
        if (alamatBersih.length() < ALAMAT_MINIMAL || alamatBersih.length() > ALAMAT_MAKSIMAL) {
            throw new DataTidakValidException("Alamat", "Alamat pengiriman harus " + ALAMAT_MINIMAL
                    + " sampai " + ALAMAT_MAKSIMAL + " karakter (jalan, nomor, kota).");
        }
        long subtotal = 0;
        int beratGram = 0;
        int idPenjual = -1;
        for (ItemKeranjang item : keranjang.daftar()) {
            Produk terbaru = produkDAO.cariId(item.getProduk().getId());
            if (terbaru == null) {
                throw new StokTidakCukupException(item.getProduk().getNama(), 0);
            }
            if (terbaru.getIdPenjual() == pembeli.getId()) {
                throw new DataTidakValidException("Keranjang", "Tidak dapat membeli barang sendiri.");
            }
            if (idPenjual != -1 && terbaru.getIdPenjual() != idPenjual) {
                throw new DataTidakValidException("Keranjang", "Satu pesanan hanya boleh berisi "
                        + "barang dari satu penjual. Bayar barang dari penjual lain secara terpisah.");
            }
            idPenjual = terbaru.getIdPenjual();
            if (terbaru.getStok() < item.getJumlah()) {
                throw new StokTidakCukupException(terbaru.getNama(), terbaru.getStok());
            }
            subtotal += terbaru.getHarga() * item.getJumlah();
            beratGram += BeratBarang.gram(terbaru.getKategori()) * item.getJumlah();
        }

        Pesanan pesanan = new Pesanan(0, pembeli.getId(), idPenjual, pembeli.getNama(), alamatBersih,
                LocalDateTime.now(), metode.nama(), metode.biayaTambahan(subtotal),
                jasa.nama(), beratGram, jasa.tarif(beratGram));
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

    /** Pesanan yang masuk ke toko seorang penjual. */
    public List<Pesanan> pesananMasuk(Pengguna penjual) throws KesalahanBasisDataException {
        return pesananDAO.masuk(penjual.getId());
    }

    /**
     * Penjual mengirim pesanan lewat kurir yang dipilih pembeli: mencatat nomor resi, lalu
     * status menjadi DIKIRIM.
     *
     * @throws DataTidakValidException bila pesanan bukan milik penjual itu, nomor resi terlalu
     *         pendek atau berspasi, atau pesanan sudah pernah dikirim
     */
    public void kirim(Pengguna penjual, Pesanan pesanan, String noResi)
            throws DataTidakValidException, KesalahanBasisDataException {
        if (pesanan.getIdPenjual() != penjual.getId()) {
            throw new DataTidakValidException("Pesanan", "Pesanan ini bukan milik toko Anda.");
        }
        String resi = noResi == null ? "" : noResi.trim();
        if (resi.length() < RESI_MINIMAL || resi.contains(" ")) {
            throw new DataTidakValidException("Resi", "Nomor resi minimal " + RESI_MINIMAL
                    + " karakter dan tanpa spasi.");
        }
        try {
            pesanan.kirim(resi);
        } catch (IllegalStateException e) {
            throw new DataTidakValidException("Status", e.getMessage());
        }
        pesananDAO.perbarui(pesanan);
    }

    /**
     * Pembeli menandai pesanannya sudah diterima, sehingga status menjadi SELESAI.
     *
     * @throws DataTidakValidException bila pesanan bukan milik pembeli itu atau belum dikirim
     */
    public void terima(Pengguna pembeli, Pesanan pesanan)
            throws DataTidakValidException, KesalahanBasisDataException {
        if (pesanan.getIdPembeli() != pembeli.getId()) {
            throw new DataTidakValidException("Pesanan", "Pesanan ini bukan milik Anda.");
        }
        try {
            pesanan.terima();
        } catch (IllegalStateException e) {
            throw new DataTidakValidException("Status", e.getMessage());
        }
        pesananDAO.perbarui(pesanan);
    }
}

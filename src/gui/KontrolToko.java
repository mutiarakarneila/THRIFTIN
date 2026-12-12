package gui;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import basisdata.DAOFactory;
import basisdata.ProdukDAO;
import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import eksepsi.LoginGagalException;
import eksepsi.StokTidakCukupException;
import layanan.LayananAkun;
import layanan.LayananBelanja;
import layanan.ValidatorProduk;
import model.KondisiBarang;
import model.Keranjang;
import model.Pengguna;
import model.Peran;
import model.Pesanan;
import model.Produk;
import pembayaran.MetodePembayaran;
import pengiriman.JasaPengiriman;

/**
 * Controller (MVC): perantara antara tampilan Swing dan layanan.
 * Kelas ini tidak menyebut satu pun komponen Swing. Kesalahan isian dari form dilempar sebagai
 * IllegalArgumentException atau eksepsi Thriftin, dan tampilanlah yang menampilkannya.
 */
public class KontrolToko {

    /** Pilihan urutan katalog. Tiap pilihan membawa Comparator-nya sendiri. */
    public enum Urutan {
        TERBARU("Terbaru", Comparator.comparingInt(Produk::getId).reversed()),
        HARGA_TERENDAH("Harga terendah", Comparator.comparingLong(Produk::getHarga)),
        HARGA_TERTINGGI("Harga tertinggi", Comparator.comparingLong(Produk::getHarga).reversed());

        private final String label;
        private final Comparator<Produk> pembanding;

        Urutan(String label, Comparator<Produk> pembanding) {
            this.label = label;
            this.pembanding = pembanding;
        }

        public Comparator<Produk> getPembanding() {
            return pembanding;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public static final String SEMUA_KATEGORI = "Semua kategori";
    public static final List<String> KATEGORI =
            List.of("Atasan", "Bawahan", "Jaket", "Sepatu", "Tas", "Aksesori");

    private final LayananAkun akun;
    private final LayananBelanja belanja;
    private final ProdukDAO produkDAO;
    private final ValidatorProduk validator = new ValidatorProduk();
    private final Keranjang keranjang = new Keranjang();
    private Pengguna aktif;

    public KontrolToko(DAOFactory.Kumpulan dao) {
        this.akun = new LayananAkun(dao.pengguna());
        this.belanja = new LayananBelanja(dao.produk(), dao.pesanan());
        this.produkDAO = dao.produk();
    }

    // ---------- akun ----------

    public Pengguna masuk(String username, String sandi)
            throws LoginGagalException, KesalahanBasisDataException {
        aktif = akun.masuk(username, sandi);
        keranjang.kosongkan();
        return aktif;
    }

    public Pengguna daftar(String username, String nama, String sandi, Peran peran)
            throws DataTidakValidException, KesalahanBasisDataException {
        return akun.daftar(username, nama, sandi, peran);
    }

    public void keluar() {
        aktif = null;
        keranjang.kosongkan();
    }

    public Pengguna getAktif() {
        return aktif;
    }

    // ---------- katalog (pembeli) ----------

    /**
     * Mengambil barang yang bisa dibeli.
     *
     * Barang yang stoknya habis tidak ditampilkan. Kata kunci dicocokkan dengan nama, kategori,
     * dan deskripsi tanpa membedakan huruf besar dan kecil.
     *
     * @param kategori salah satu dari KATEGORI, atau SEMUA_KATEGORI
     */
    public List<Produk> katalog(String kata, String kategori, Urutan urutan)
            throws KesalahanBasisDataException {
        String kunci = kata == null ? "" : kata.trim().toLowerCase();
        List<Produk> hasil = new ArrayList<>();
        for (Produk p : produkDAO.semua()) {
            if (!p.tersedia()) {
                continue;
            }
            if (!SEMUA_KATEGORI.equals(kategori) && !p.getKategori().equals(kategori)) {
                continue;
            }
            String teks = (p.getNama() + " " + p.getKategori() + " " + p.getDeskripsi()).toLowerCase();
            if (kunci.isEmpty() || teks.contains(kunci)) {
                hasil.add(p);
            }
        }
        hasil.sort(urutan.getPembanding());
        return hasil;
    }

    // ---------- keranjang dan checkout (pembeli) ----------

    public Keranjang getKeranjang() {
        return keranjang;
    }

    public void tambahKeKeranjang(Produk produk, int jumlah)
            throws DataTidakValidException, StokTidakCukupException {
        keranjang.tambah(produk, jumlah);
    }

    public void hapusDariKeranjang(int idProduk) {
        keranjang.hapus(idProduk);
    }

    public Pesanan bayar(MetodePembayaran metode, JasaPengiriman jasa, String alamat)
            throws DataTidakValidException, StokTidakCukupException, KesalahanBasisDataException {
        return belanja.bayar(aktif, keranjang, metode, jasa, alamat);
    }

    public List<Pesanan> riwayatPesanan() throws KesalahanBasisDataException {
        return belanja.riwayat(aktif);
    }

    /** Pembeli menandai pesanan yang sudah dikirim sebagai diterima. */
    public void terimaPesanan(Pesanan pesanan)
            throws DataTidakValidException, KesalahanBasisDataException {
        belanja.terima(aktif, pesanan);
    }

    // ---------- pesanan masuk (penjual) ----------

    public List<Pesanan> pesananMasuk() throws KesalahanBasisDataException {
        return belanja.pesananMasuk(aktif);
    }

    /** Penjual mengirim pesanan lewat kurir yang sudah dipilih pembeli. */
    public void kirimPesanan(Pesanan pesanan, String noResi)
            throws DataTidakValidException, KesalahanBasisDataException {
        belanja.kirim(aktif, pesanan, noResi);
    }

    // ---------- kelola produk (penjual) ----------

    public List<Produk> produkSaya() throws KesalahanBasisDataException {
        return produkDAO.milikPenjual(aktif.getId());
    }

    /**
     * Membentuk Produk dari isian form.
     *
     * Bila awal tidak null (mode ubah), id dan pemiliknya dipertahankan. Harga dan stok yang bukan
     * angka bulat ditolak. Aturan lain (harga minimal, nama kosong) diperiksa oleh ValidatorProduk
     * ketika disimpan.
     *
     * @throws IllegalArgumentException bila harga atau stok bukan angka bulat, atau kondisi tidak dikenal
     */
    public Produk bentukProduk(String nama, String kategori, String ukuran, String kondisiLabel,
                               String hargaTeks, String stokTeks, String deskripsi, Produk awal) {
        return bentukProduk(nama, kategori, ukuran, kondisiLabel, hargaTeks, stokTeks, deskripsi,
                awal == null ? "" : awal.getFoto(), awal);
    }

    /** Sama seperti di atas, dengan nama berkas foto yang sudah disalin ke folder foto/. */
    public Produk bentukProduk(String nama, String kategori, String ukuran, String kondisiLabel,
                               String hargaTeks, String stokTeks, String deskripsi, String foto,
                               Produk awal) {
        long harga = bacaAngka(hargaTeks, "Harga");
        int stok = (int) bacaAngka(stokTeks, "Stok");
        KondisiBarang kondisi = KondisiBarang.dariLabel(kondisiLabel);
        int id = awal == null ? 0 : awal.getId();
        int idPenjual = awal == null ? aktif.getId() : awal.getIdPenjual();
        return new Produk(id, idPenjual, nama.trim(), kategori, ukuran.trim(), kondisi, harga,
                stok, deskripsi.trim(), foto);
    }

    /** Memeriksa aturan produk tanpa menyimpannya. */
    public void periksaProduk(Produk produk) throws DataTidakValidException {
        validator.periksa(produk);
    }

    public void simpanProduk(Produk produk)
            throws DataTidakValidException, KesalahanBasisDataException {
        validator.periksa(produk);
        if (produk.getId() == 0) {
            produkDAO.simpan(produk);
        } else {
            produkDAO.perbarui(produk);
        }
    }

    public void hapusProduk(Produk produk) throws KesalahanBasisDataException {
        produkDAO.hapus(produk.getId());
        keranjang.hapus(produk.getId());
    }

    private long bacaAngka(String teks, String namaIsian) {
        try {
            return Long.parseLong(teks.trim().replace(".", ""));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaIsian + " harus berupa angka bulat.", e);
        }
    }
}

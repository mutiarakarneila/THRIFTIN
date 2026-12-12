package gui;
// Atribusi AI: kelas uji ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Before;
import org.junit.Test;
import basisdata.DAOFactory;
import layanan.DataContoh;
import model.Produk;
import model.Peran;

public class KontrolTokoTest {
    private KontrolToko kontrol;

    @Before
    public void siapkan() throws Exception {
        DAOFactory.Kumpulan dao = DAOFactory.buat(DAOFactory.Sumber.MEMORI);
        DataContoh.isi(dao);
        kontrol = new KontrolToko(dao);
    }

    @Test
    public void katalogTanpaSaringanMenampilkanSemuaYangAdaStok() throws Exception {
        kontrol.masuk("budi", "123456");
        List<Produk> hasil = kontrol.katalog("", KontrolToko.SEMUA_KATEGORI, KontrolToko.Urutan.TERBARU);
        assertEquals(10, hasil.size());
    }

    @Test
    public void katalogDisaringBerdasarkanKategori() throws Exception {
        List<Produk> hasil = kontrol.katalog("", "Jaket", KontrolToko.Urutan.TERBARU);
        assertEquals(2, hasil.size());
        for (Produk p : hasil) {
            assertEquals("Jaket", p.getKategori());
        }
    }

    @Test
    public void pencarianTidakMembedakanHurufBesarKecil() throws Exception {
        List<Produk> hasil = kontrol.katalog("DENIM", KontrolToko.SEMUA_KATEGORI, KontrolToko.Urutan.TERBARU);
        assertEquals(1, hasil.size());
    }

    @Test
    public void urutanHargaTerendahDanTertinggi() throws Exception {
        List<Produk> murah = kontrol.katalog("", KontrolToko.SEMUA_KATEGORI, KontrolToko.Urutan.HARGA_TERENDAH);
        List<Produk> mahal = kontrol.katalog("", KontrolToko.SEMUA_KATEGORI, KontrolToko.Urutan.HARGA_TERTINGGI);
        assertEquals(35000, murah.get(0).getHarga());
        assertEquals(210000, mahal.get(0).getHarga());
    }

    @Test
    public void barangStokHabisTidakMunculDiKatalog() throws Exception {
        kontrol.masuk("lala_thrift", "123456");
        Produk p = kontrol.produkSaya().get(0);
        Produk habis = kontrol.bentukProduk(p.getNama(), p.getKategori(), p.getUkuran(),
                p.getKondisi().getLabel(), String.valueOf(p.getHarga()), "0", p.getDeskripsi(), p);
        kontrol.simpanProduk(habis);
        assertEquals(9, kontrol.katalog("", KontrolToko.SEMUA_KATEGORI, KontrolToko.Urutan.TERBARU).size());
    }

    @Test
    public void bentukProdukMenerimaTitikRibuanPadaHarga() throws Exception {
        kontrol.masuk("lala_thrift", "123456");
        Produk p = kontrol.bentukProduk("Kemeja", "Atasan", "M", "Baik", "65.000", "1", "", null);
        assertEquals(65000, p.getHarga());
        assertEquals(kontrol.getAktif().getId(), p.getIdPenjual());
    }

    @Test(expected = IllegalArgumentException.class)
    public void hargaBukanAngkaDitolak() throws Exception {
        kontrol.masuk("lala_thrift", "123456");
        kontrol.bentukProduk("Kemeja", "Atasan", "M", "Baik", "murah", "1", "", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void kondisiTidakDikenalDitolak() throws Exception {
        kontrol.masuk("lala_thrift", "123456");
        kontrol.bentukProduk("Kemeja", "Atasan", "M", "Mulus banget", "65000", "1", "", null);
    }

    @Test
    public void alurLengkapPembeliSampaiRiwayat() throws Exception {
        kontrol.masuk("budi", "123456");
        Produk topi = kontrol.katalog("topi", KontrolToko.SEMUA_KATEGORI, KontrolToko.Urutan.TERBARU).get(0);
        kontrol.tambahKeKeranjang(topi, 2);
        kontrol.bayar(new pembayaran.TransferBank(), new pengiriman.SiCepat(), "Jl. Merdeka No. 5, Medan");
        assertTrue(kontrol.getKeranjang().kosong());
        assertEquals(1, kontrol.riwayatPesanan().size());
        // 2 topi = 400 g -> 1 kg SiCepat = Rp8.000; subtotal 2 x 35.000
        assertEquals(8000, kontrol.riwayatPesanan().get(0).getOngkir());
        assertEquals(70000 + 8000, kontrol.riwayatPesanan().get(0).total());
        assertEquals(1, kontrol.katalog("topi", KontrolToko.SEMUA_KATEGORI, KontrolToko.Urutan.TERBARU).get(0).getStok());
    }

    @Test
    public void keluarMengosongkanKeranjangDanSesi() throws Exception {
        kontrol.masuk("budi", "123456");
        kontrol.tambahKeKeranjang(kontrol.katalog("", KontrolToko.SEMUA_KATEGORI, KontrolToko.Urutan.TERBARU).get(0), 1);
        kontrol.keluar();
        assertTrue(kontrol.getKeranjang().kosong());
        assertFalse(kontrol.getAktif() != null);
    }

    @Test
    public void daftarPenjualBaruBisaLangsungMasuk() throws Exception {
        kontrol.daftar("toko_baru", "Toko Baru", "abcdef", Peran.PENJUAL);
        assertTrue(kontrol.masuk("toko_baru", "abcdef").adalahPenjual());
    }
}

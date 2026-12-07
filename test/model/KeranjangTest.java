package model;
// Atribusi AI: kelas uji ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import eksepsi.DataTidakValidException;
import eksepsi.StokTidakCukupException;

public class KeranjangTest {
    private Keranjang keranjang;
    private Produk jaket;
    private Produk topi;

    @Before
    public void siapkan() {
        keranjang = new Keranjang();
        jaket = new Produk(1, 9, "Jaket denim", "Jaket", "L", KondisiBarang.BAIK, 185000, 1, "");
        topi = new Produk(2, 9, "Topi hitam", "Aksesori", "All", KondisiBarang.BAIK, 35000, 3, "");
    }

    @Test
    public void subtotalMenjumlahkanSemuaBarang() throws Exception {
        keranjang.tambah(jaket, 1);
        keranjang.tambah(topi, 2);
        assertEquals(185000 + 70000, keranjang.subtotal());
        assertEquals(3, keranjang.totalBarang());
    }

    @Test
    public void produkSamaDigabungBukanDobel() throws Exception {
        keranjang.tambah(topi, 1);
        keranjang.tambah(topi, 2);
        assertEquals(1, keranjang.daftar().size());
        assertEquals(3, keranjang.daftar().get(0).getJumlah());
    }

    @Test(expected = StokTidakCukupException.class)
    public void jumlahMelebihiStokDitolak() throws Exception {
        keranjang.tambah(jaket, 2);
    }

    @Test(expected = StokTidakCukupException.class)
    public void penambahanKeduaYangMelebihiStokDitolak() throws Exception {
        keranjang.tambah(topi, 2);
        keranjang.tambah(topi, 2);
    }

    @Test
    public void batasStokTepatDiperbolehkan() throws Exception {
        keranjang.tambah(topi, 3);
        assertEquals(3, keranjang.totalBarang());
    }

    @Test(expected = DataTidakValidException.class)
    public void jumlahNolDitolak() throws Exception {
        keranjang.tambah(topi, 0);
    }

    @Test
    public void hapusDanKosongkan() throws Exception {
        keranjang.tambah(jaket, 1);
        keranjang.tambah(topi, 1);
        keranjang.hapus(1);
        assertEquals(1, keranjang.daftar().size());
        keranjang.kosongkan();
        assertTrue(keranjang.kosong());
    }
}

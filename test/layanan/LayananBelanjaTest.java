package layanan;
// Atribusi AI: kelas uji ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import basisdata.DAOFactory;
import eksepsi.DataTidakValidException;
import eksepsi.StokTidakCukupException;
import model.Keranjang;
import model.KondisiBarang;
import model.Pengguna;
import model.Peran;
import model.Pesanan;
import model.Produk;
import pembayaran.BayarDiTempat;
import pembayaran.DompetDigital;
import pembayaran.TransferBank;

public class LayananBelanjaTest {
    private DAOFactory.Kumpulan dao;
    private LayananBelanja belanja;
    private Pengguna penjual;
    private Pengguna pembeli;
    private Produk jaket;
    private Produk topi;

    @Before
    public void siapkan() throws Exception {
        dao = DAOFactory.buat(DAOFactory.Sumber.MEMORI);
        belanja = new LayananBelanja(dao.produk(), dao.pesanan());
        LayananAkun akun = new LayananAkun(dao.pengguna());
        penjual = akun.daftar("lala", "Lala", "123456", Peran.PENJUAL);
        pembeli = akun.daftar("budi", "Budi", "123456", Peran.PEMBELI);
        jaket = new Produk(0, penjual.getId(), "Jaket denim", "Jaket", "L", KondisiBarang.BAIK, 185000, 1, "");
        topi = new Produk(0, penjual.getId(), "Topi hitam", "Aksesori", "All", KondisiBarang.BAIK, 35000, 3, "");
        dao.produk().simpan(jaket);
        dao.produk().simpan(topi);
    }

    @Test
    public void bayarMengurangiStokDanMengosongkanKeranjang() throws Exception {
        Keranjang k = new Keranjang();
        k.tambah(topi, 2);
        Pesanan p = belanja.bayar(pembeli, k, new TransferBank());
        assertEquals(1, dao.produk().cariId(topi.getId()).getStok());
        assertTrue(k.kosong());
        assertTrue(p.getId() > 0);
        assertEquals(70000, p.total());
    }

    @Test
    public void totalMemakaiBiayaDariMetodeYangDipilih() throws Exception {
        Keranjang k = new Keranjang();
        k.tambah(jaket, 1);
        assertEquals(185000, belanja.bayar(pembeli, k, new TransferBank()).total());

        Keranjang k2 = new Keranjang();
        k2.tambah(topi, 1);
        assertEquals(35000 + 5000, belanja.bayar(pembeli, k2, new BayarDiTempat()).total());

        Keranjang k3 = new Keranjang();
        k3.tambah(topi, 1);
        // 1,5% dari 35.000 = 525
        assertEquals(35000 + 525, belanja.bayar(pembeli, k3, new DompetDigital()).total());
    }

    @Test
    public void riwayatMencatatPesananPembeli() throws Exception {
        Keranjang k = new Keranjang();
        k.tambah(topi, 1);
        belanja.bayar(pembeli, k, new TransferBank());
        assertEquals(1, belanja.riwayat(pembeli).size());
        assertEquals(0, belanja.riwayat(penjual).size());
    }

    @Test
    public void stokYangSudahDiambilPembeliLainMembatalkanPesanan() throws Exception {
        Keranjang k = new Keranjang();
        k.tambah(jaket, 1);
        // pembeli lain lebih dulu menghabiskan stok jaket
        Produk terbaru = dao.produk().cariId(jaket.getId());
        terbaru.setStok(0);
        dao.produk().perbarui(terbaru);
        try {
            belanja.bayar(pembeli, k, new TransferBank());
            org.junit.Assert.fail("Seharusnya StokTidakCukupException");
        } catch (StokTidakCukupException e) {
            assertEquals(0, e.getStokTersisa());
        }
        assertEquals("keranjang tidak boleh hilang saat gagal", 1, k.daftar().size());
        assertEquals(0, belanja.riwayat(pembeli).size());
    }

    @Test(expected = DataTidakValidException.class)
    public void keranjangKosongDitolak() throws Exception {
        belanja.bayar(pembeli, new Keranjang(), new TransferBank());
    }

    @Test(expected = DataTidakValidException.class)
    public void akunPenjualTidakBolehBerbelanja() throws Exception {
        Keranjang k = new Keranjang();
        k.tambah(topi, 1);
        belanja.bayar(penjual, k, new TransferBank());
    }
}

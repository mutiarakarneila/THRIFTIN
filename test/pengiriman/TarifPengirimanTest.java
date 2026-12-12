package pengiriman;
// Atribusi AI: kelas uji ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import model.Keranjang;
import model.KondisiBarang;
import model.Produk;

public class TarifPengirimanTest {

    @Test
    public void kiloPertamaLaluKiloBerikutnya() {
        JasaPengiriman jne = new JNE();
        assertEquals(10000, jne.tarif(1));
        assertEquals(10000, jne.tarif(1000));
        assertEquals(17000, jne.tarif(1001));   // 1.001 g dibulatkan ke atas jadi 2 kg
        assertEquals(10000 + 4 * 7000, jne.tarif(5000));
    }

    @Test
    public void beratNolAtauNegatifTidakDikenaiOngkir() {
        for (JasaPengiriman j : DaftarJasaPengiriman.semua()) {
            assertEquals(j.nama(), 0, j.tarif(0));
            assertEquals(j.nama(), 0, j.tarif(-100));
        }
    }

    @Test
    public void tarifTiapKurirUntukDuaKilo() {
        assertEquals(17000, new JNE().tarif(2000));
        assertEquals(15000, new JnT().tarif(2000));
        assertEquals(13000, new SiCepat().tarif(2000));
        assertEquals(11000, new PosIndonesia().tarif(2000));
        assertEquals(15000, new GoSend().tarif(2000));
    }

    @Test
    public void goSendTarifTetapSampaiBatasLaluNaikPerKilo() {
        GoSend g = new GoSend();
        assertEquals(15000, g.tarif(200));
        assertEquals(15000, g.tarif(5000));
        assertEquals(18000, g.tarif(5001));     // kelebihan 1 g ditagih 1 kg
        assertEquals(15000 + 3 * 3000, g.tarif(8000));
    }

    @Test
    public void tarifTidakPernahTurunKetikaBeratBertambah() {
        for (JasaPengiriman j : DaftarJasaPengiriman.semua()) {
            long sebelumnya = 0;
            for (int gram = 0; gram <= 12000; gram += 250) {
                long sekarang = j.tarif(gram);
                assertTrue(j.nama() + " pada " + gram + " g", sekarang >= sebelumnya);
                sebelumnya = sekarang;
            }
        }
    }

    @Test
    public void daftarBerisiLimaKurirDenganNamaUnik() {
        assertEquals(5, DaftarJasaPengiriman.semua().size());
        assertEquals("J&T", DaftarJasaPengiriman.cari("J&T").nama());
        assertEquals(5, DaftarJasaPengiriman.semua().stream().map(JasaPengiriman::nama).distinct().count());
    }

    @Test(expected = IllegalArgumentException.class)
    public void kurirTidakDikenalDitolak() {
        DaftarJasaPengiriman.cari("Kurir Fiktif");
    }

    @Test
    public void keteranganMenyebutTarifDenganTitikRibuan() {
        assertEquals("Rp10.000 kilo pertama, Rp7.000 tiap kilo berikutnya. Estimasi 2-4 hari.",
                new JNE().keterangan());
    }

    @Test
    public void beratDiperkirakanDariKategoriDanJumlah() {
        assertEquals(800, BeratBarang.gram("Jaket"));
        assertEquals(BeratBarang.BERAT_BAWAAN, BeratBarang.gram("Tidak ada"));
        Keranjang k = new Keranjang();
        Produk jaket = new Produk(1, 9, "Jaket", "Jaket", "L", KondisiBarang.BAIK, 100000, 5, "");
        Produk topi = new Produk(2, 9, "Topi", "Aksesori", "All", KondisiBarang.BAIK, 30000, 5, "");
        try {
            k.tambah(jaket, 1);
            k.tambah(topi, 3);
        } catch (Exception e) {
            throw new AssertionError(e);
        }
        assertEquals(800 + 3 * 200, BeratBarang.total(k));
    }
}

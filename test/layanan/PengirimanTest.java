package layanan;
// Atribusi AI: kelas uji ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import basisdata.DAOFactory;
import eksepsi.DataTidakValidException;
import java.util.List;
import model.Keranjang;
import model.KondisiBarang;
import model.Pengguna;
import model.Peran;
import model.Pesanan;
import model.Produk;
import model.StatusPesanan;
import org.junit.Before;
import org.junit.Test;
import pembayaran.TransferBank;
import pengiriman.GoSend;
import pengiriman.JNE;

public class PengirimanTest {
    private static final String ALAMAT = "Jl. Merdeka No. 5, Medan";
    private DAOFactory.Kumpulan dao;
    private LayananBelanja belanja;
    private Pengguna lala;
    private Pengguna rina;
    private Pengguna budi;
    private Produk jaket;
    private Produk rok;

    @Before
    public void siapkan() throws Exception {
        dao = DAOFactory.buat(DAOFactory.Sumber.MEMORI);
        belanja = new LayananBelanja(dao.produk(), dao.pesanan());
        LayananAkun akun = new LayananAkun(dao.pengguna());
        lala = akun.daftar("lala", "Lala", "123456", Peran.PENJUAL);
        rina = akun.daftar("rina", "Rina", "123456", Peran.PENJUAL);
        budi = akun.daftar("budi", "Budi", "123456", Peran.PEMBELI);
        jaket = new Produk(0, lala.getId(), "Jaket denim", "Jaket", "L", KondisiBarang.BAIK, 185000, 2, "");
        rok = new Produk(0, rina.getId(), "Rok plisket", "Bawahan", "S", KondisiBarang.BAIK, 70000, 1, "");
        dao.produk().simpan(jaket);
        dao.produk().simpan(rok);
    }

    private Pesanan pesanJaket() throws Exception {
        Keranjang k = new Keranjang();
        k.tambah(jaket, 1);
        return belanja.bayar(budi, k, new TransferBank(), new JNE(), ALAMAT);
    }

    @Test
    public void pesananBaruBerstatusDiprosesDenganAlamatDanPenerima() throws Exception {
        Pesanan p = pesanJaket();
        assertEquals(StatusPesanan.DIPROSES, p.getStatus());
        assertEquals(ALAMAT, p.getAlamat());
        assertEquals("Budi", p.getPenerima());
        assertEquals("JNE", p.getKurir());
        assertEquals("", p.getNoResi());
        assertEquals(lala.getId(), p.getIdPenjual());
    }

    @Test
    public void alamatTerlaluPendekDitolakDanKeranjangTetap() throws Exception {
        Keranjang k = new Keranjang();
        k.tambah(jaket, 1);
        try {
            belanja.bayar(budi, k, new TransferBank(), new JNE(), "Medan");
            fail("alamat pendek seharusnya ditolak");
        } catch (DataTidakValidException e) {
            assertEquals("Alamat", e.getNamaIsian());
        }
        assertEquals(1, k.daftar().size());
    }

    @Test
    public void barangDariDuaPenjualDalamSatuPesananDitolak() throws Exception {
        Keranjang k = new Keranjang();
        k.tambah(jaket, 1);
        k.tambah(rok, 1);
        try {
            belanja.bayar(budi, k, new TransferBank(), new JNE(), ALAMAT);
            fail("dua penjual seharusnya ditolak");
        } catch (DataTidakValidException e) {
            assertEquals("Keranjang", e.getNamaIsian());
        }
        assertEquals(2, dao.produk().cariId(jaket.getId()).getStok());
    }

    @Test
    public void penjualHanyaMelihatPesananUntukTokonya() throws Exception {
        pesanJaket();
        assertEquals(1, belanja.pesananMasuk(lala).size());
        assertEquals(0, belanja.pesananMasuk(rina).size());
    }

    @Test
    public void alurKirimLaluTerimaMengubahStatus() throws Exception {
        Pesanan p = pesanJaket();
        belanja.kirim(lala, p, "JNE123456");
        Pesanan masuk = belanja.pesananMasuk(lala).get(0);
        assertEquals(StatusPesanan.DIKIRIM, masuk.getStatus());
        assertEquals("JNE", masuk.getKurir());
        assertEquals("JNE123456", masuk.getNoResi());
        belanja.terima(budi, p);
        assertEquals(StatusPesanan.SELESAI, belanja.riwayat(budi).get(0).getStatus());
    }

    @Test
    public void penjualLainTidakBolehMengirimPesananBukanMiliknya() throws Exception {
        Pesanan p = pesanJaket();
        try {
            belanja.kirim(rina, p, "JNE123456");
            fail("seharusnya ditolak");
        } catch (DataTidakValidException e) {
            assertEquals("Pesanan", e.getNamaIsian());
        }
        assertEquals(StatusPesanan.DIPROSES, p.getStatus());
    }

    @Test
    public void resiTerlaluPendekAtauBerspasiDitolak() throws Exception {
        Pesanan p = pesanJaket();
        for (String resi : List.of("123", "ABC 12345", "")) {
            try {
                belanja.kirim(lala, p, resi);
                fail("resi '" + resi + "' seharusnya ditolak");
            } catch (DataTidakValidException e) {
                assertEquals("Resi", e.getNamaIsian());
            }
        }
        assertEquals(StatusPesanan.DIPROSES, p.getStatus());
    }

    @Test
    public void pesananTidakBisaDikirimDuaKali() throws Exception {
        Pesanan p = pesanJaket();
        belanja.kirim(lala, p, "JNE123456");
        try {
            belanja.kirim(lala, p, "JT7654321");
            fail("seharusnya ditolak");
        } catch (DataTidakValidException e) {
            assertEquals("Status", e.getNamaIsian());
        }
        assertEquals("JNE", p.getKurir());
        assertEquals("JNE123456", p.getNoResi());
    }

    @Test
    public void penjualTidakBisaMenggantiKurirPilihanPembeli() throws Exception {
        Keranjang k = new Keranjang();
        k.tambah(jaket, 1);
        Pesanan p = belanja.bayar(budi, k, new TransferBank(), new GoSend(), ALAMAT);
        belanja.kirim(lala, p, "GOSEND001");
        assertEquals("GoSend", belanja.pesananMasuk(lala).get(0).getKurir());
    }

    @Test
    public void pembeliTidakBisaMenerimaPesananYangBelumDikirim() throws Exception {
        Pesanan p = pesanJaket();
        try {
            belanja.terima(budi, p);
            fail("seharusnya ditolak");
        } catch (DataTidakValidException e) {
            assertEquals("Status", e.getNamaIsian());
        }
        assertTrue(p.getStatus() == StatusPesanan.DIPROSES);
    }
}

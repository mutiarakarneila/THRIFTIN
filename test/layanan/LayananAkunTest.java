package layanan;
// Atribusi AI: kelas uji ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import basisdata.PenggunaDAOMemori;
import eksepsi.DataTidakValidException;
import eksepsi.LoginGagalException;
import model.Pengguna;
import model.Peran;

public class LayananAkunTest {
    private LayananAkun akun;

    @Before
    public void siapkan() {
        akun = new LayananAkun(new PenggunaDAOMemori());
    }

    @Test
    public void hashPanjangnyaEnamPuluhEmpatDanKonsisten() {
        String h = LayananAkun.hash("123456");
        assertEquals(64, h.length());
        assertEquals(h, LayananAkun.hash("123456"));
        assertNotEquals(h, LayananAkun.hash("123457"));
    }

    @Test
    public void hashSandi123456SesuaiNilaiDiSkripSql() {
        // nilai ini sama dengan SHA2('123456', 256) di sql/thriftin.sql
        assertEquals("8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92",
                LayananAkun.hash("123456"));
    }

    @Test
    public void daftarLaluMasukBerhasil() throws Exception {
        akun.daftar("sinta", "Sinta Dewi", "rahasia1", Peran.PEMBELI);
        Pengguna p = akun.masuk("sinta", "rahasia1");
        assertEquals("Sinta Dewi", p.getNama());
        assertTrue(p.getId() > 0);
    }

    @Test
    public void sandiTidakDisimpanSebagaiTeksAsli() throws Exception {
        Pengguna p = akun.daftar("sinta", "Sinta Dewi", "rahasia1", Peran.PEMBELI);
        assertNotEquals("rahasia1", p.getHashSandi());
    }

    @Test(expected = LoginGagalException.class)
    public void sandiSalahDitolak() throws Exception {
        akun.daftar("sinta", "Sinta Dewi", "rahasia1", Peran.PEMBELI);
        akun.masuk("sinta", "salah");
    }

    @Test(expected = LoginGagalException.class)
    public void usernameTidakAdaDitolak() throws Exception {
        akun.masuk("hantu", "apapun");
    }

    @Test(expected = DataTidakValidException.class)
    public void usernameKembarDitolakTanpaMembedakanHuruf() throws Exception {
        akun.daftar("sinta", "Sinta", "rahasia1", Peran.PEMBELI);
        akun.daftar("SINTA", "Sinta Lain", "rahasia2", Peran.PENJUAL);
    }

    @Test(expected = DataTidakValidException.class)
    public void sandiLimaKarakterDitolak() throws Exception {
        akun.daftar("sinta", "Sinta", "12345", Peran.PEMBELI);
    }

    @Test
    public void sandiEnamKarakterTepatDiterima() throws Exception {
        akun.daftar("sinta", "Sinta", "123456", Peran.PEMBELI);
    }

    @Test(expected = DataTidakValidException.class)
    public void usernameTigaKarakterDitolak() throws Exception {
        akun.daftar("abc", "Abc", "123456", Peran.PEMBELI);
    }

    @Test(expected = DataTidakValidException.class)
    public void usernameBerspasiDitolak() throws Exception {
        akun.daftar("si nta", "Sinta", "123456", Peran.PEMBELI);
    }
}

package layanan;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import eksepsi.DataTidakValidException;
import java.io.File;
import java.nio.file.Files;
import org.junit.Before;
import org.junit.Test;

public class PenyimpanFotoTest {
    private File folder;
    private PenyimpanFoto penyimpan;

    @Before
    public void siapkan() throws Exception {
        folder = Files.createTempDirectory("foto_uji").toFile();
        penyimpan = new PenyimpanFoto(new File(folder, "foto"));
    }

    private File buat(String nama, int ukuran) throws Exception {
        File f = new File(folder, nama);
        Files.write(f.toPath(), new byte[ukuran]);
        return f;
    }

    @Test
    public void salinMenghasilkanNamaBaruDenganEkstensiSama() throws Exception {
        String nama = penyimpan.salin(buat("jaket.PNG", 10));
        assertTrue(nama.endsWith(".png"));
        assertNotNull(penyimpan.berkas(nama));
    }

    @Test
    public void duaSalinanBerkasSamaMendapatNamaBerbeda() throws Exception {
        File f = buat("a.jpg", 10);
        assertTrue(!penyimpan.salin(f).equals(penyimpan.salin(f)));
    }

    @Test
    public void formatSelainGambarDitolak() throws Exception {
        try {
            penyimpan.salin(buat("catatan.txt", 10));
            fail("seharusnya ditolak");
        } catch (DataTidakValidException e) {
            assertEquals("foto", e.getNamaIsian());
        }
    }

    @Test
    public void berkasTerlaluBesarDitolak() throws Exception {
        try {
            penyimpan.salin(buat("besar.jpg", (int) PenyimpanFoto.UKURAN_MAKS + 1));
            fail("seharusnya ditolak");
        } catch (DataTidakValidException e) {
            assertEquals("foto", e.getNamaIsian());
        }
    }

    @Test
    public void berkasTidakAdaDitolak() {
        try {
            penyimpan.salin(new File(folder, "tidak_ada.jpg"));
            fail("seharusnya ditolak");
        } catch (DataTidakValidException e) {
            assertEquals("foto", e.getNamaIsian());
        }
    }

    @Test
    public void berkasMengembalikanNullBilaNamaKosongAtauHilang() {
        assertNull(penyimpan.berkas(""));
        assertNull(penyimpan.berkas(null));
        assertNull(penyimpan.berkas("hilang.png"));
    }
}

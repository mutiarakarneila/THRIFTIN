package pembayaran;
// Atribusi AI: kelas uji ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MetodePembayaranTest {

    @Test
    public void transferBankTidakAdaBiayaTambahan() {
        assertEquals(0, new TransferBank().biayaTambahan(185000));
    }

    @Test
    public void codBiayaTetapLimaRibu() {
        assertEquals(5000, new BayarDiTempat().biayaTambahan(185000));
        assertEquals(5000, new BayarDiTempat().biayaTambahan(1000));
    }

    @Test
    public void codTanpaBarangTidakDikenaiBiaya() {
        assertEquals(0, new BayarDiTempat().biayaTambahan(0));
    }

    @Test
    public void dompetDigitalSatuKomaLimaPersen() {
        // 1,5% dari 200.000 = 3.000 tepat
        assertEquals(3000, new DompetDigital().biayaTambahan(200000));
    }

    @Test
    public void dompetDigitalDibulatkanKeAtas() {
        // 1,5% dari 65.000 = 975, tepat. 1,5% dari 65.100 = 976,5 menjadi 977
        assertEquals(975, new DompetDigital().biayaTambahan(65000));
        assertEquals(977, new DompetDigital().biayaTambahan(65100));
    }

    @Test
    public void dompetDigitalSubtotalNolBiayaNol() {
        assertEquals(0, new DompetDigital().biayaTambahan(0));
    }

    @Test
    public void daftarMetodeBisaDicariDariNama() {
        assertTrue(DaftarMetode.cari("Dompet digital") instanceof DompetDigital);
        assertEquals(3, DaftarMetode.semua().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void metodeTidakDikenalDitolak() {
        DaftarMetode.cari("Kartu kredit");
    }
}

package layanan;
// Atribusi AI: kelas uji ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import org.junit.Test;
import eksepsi.DataTidakValidException;
import model.KondisiBarang;
import model.Produk;

public class ValidatorProdukTest {
    private final ValidatorProduk validator = new ValidatorProduk();

    private Produk buat(String nama, String kategori, String ukuran, long harga, int stok) {
        return new Produk(0, 1, nama, kategori, ukuran, KondisiBarang.BAIK, harga, stok, "");
    }

    @Test
    public void produkValidLolos() throws Exception {
        validator.periksa(buat("Kemeja", "Atasan", "M", 65000, 1));
    }

    @Test
    public void hargaBatasBawahSeribuDiterima() throws Exception {
        validator.periksa(buat("Kemeja", "Atasan", "M", ValidatorProduk.HARGA_MINIMAL, 1));
    }

    @Test(expected = DataTidakValidException.class)
    public void hargaDiBawahSeribuDitolak() throws Exception {
        validator.periksa(buat("Kemeja", "Atasan", "M", 999, 1));
    }

    @Test
    public void stokNolDiperbolehkan() throws Exception {
        validator.periksa(buat("Kemeja", "Atasan", "M", 65000, 0));
    }

    @Test(expected = DataTidakValidException.class)
    public void stokNegatifDitolak() throws Exception {
        validator.periksa(buat("Kemeja", "Atasan", "M", 65000, -1));
    }

    @Test(expected = DataTidakValidException.class)
    public void namaKosongDitolak() throws Exception {
        validator.periksa(buat("   ", "Atasan", "M", 65000, 1));
    }

    @Test(expected = DataTidakValidException.class)
    public void ukuranKosongDitolak() throws Exception {
        validator.periksa(buat("Kemeja", "Atasan", " ", 65000, 1));
    }
}

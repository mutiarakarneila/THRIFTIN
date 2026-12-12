package pengiriman;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.util.Map;
import model.ItemKeranjang;
import model.Keranjang;

/**
 * Perkiraan berat barang dari kategorinya. Produk belum punya isian berat, jadi tiap kategori
 * dianggap seberat rata-rata pakaian atau barang thrift sejenis (sudah termasuk bungkusnya).
 */
public final class BeratBarang {
    public static final int BERAT_BAWAAN = 500;
    private static final Map<String, Integer> GRAM_PER_KATEGORI = Map.of(
            "Atasan", 300,
            "Bawahan", 500,
            "Jaket", 800,
            "Sepatu", 1000,
            "Tas", 600,
            "Aksesori", 200);

    private BeratBarang() { }

    /** Perkiraan berat satu barang dalam gram; kategori yang tidak dikenal dianggap BERAT_BAWAAN. */
    public static int gram(String kategori) {
        return GRAM_PER_KATEGORI.getOrDefault(kategori, BERAT_BAWAAN);
    }

    /** Perkiraan berat seluruh isi keranjang dalam gram. */
    public static int total(Keranjang keranjang) {
        int total = 0;
        for (ItemKeranjang i : keranjang.daftar()) {
            total += gram(i.getProduk().getKategori()) * i.getJumlah();
        }
        return total;
    }
}

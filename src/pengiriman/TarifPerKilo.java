package pengiriman;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.util.Locale;

/**
 * Dasar untuk kurir reguler: kilo pertama satu harga, setiap kilo berikutnya harga lain.
 * Berat dibulatkan ke atas ke kilo penuh (1.200 gram dihitung 2 kg), minimal 1 kg.
 */
public abstract class TarifPerKilo implements JasaPengiriman {
    private final String nama;
    private final String estimasi;
    private final long kiloPertama;
    private final long kiloBerikutnya;

    protected TarifPerKilo(String nama, String estimasi, long kiloPertama, long kiloBerikutnya) {
        this.nama = nama;
        this.estimasi = estimasi;
        this.kiloPertama = kiloPertama;
        this.kiloBerikutnya = kiloBerikutnya;
    }

    /** Pembulatan ke atas ke kilo penuh, dengan bilangan bulat agar tidak ada selisih pecahan. */
    static int kiloDitagih(int beratGram) {
        return beratGram <= 0 ? 0 : (beratGram + 999) / 1000;
    }

    @Override
    public long tarif(int beratGram) {
        int kilo = kiloDitagih(beratGram);
        if (kilo == 0) {
            return 0;
        }
        return kiloPertama + (long) (kilo - 1) * kiloBerikutnya;
    }

    @Override
    public String nama() {
        return nama;
    }

    @Override
    public String estimasi() {
        return estimasi;
    }

    @Override
    public String keterangan() {
        return String.format(Locale.forLanguageTag("id-ID"),
                "Rp%,d kilo pertama, Rp%,d tiap kilo berikutnya. Estimasi %s.",
                kiloPertama, kiloBerikutnya, estimasi);
    }
}

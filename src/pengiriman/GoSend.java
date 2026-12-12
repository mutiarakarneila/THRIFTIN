package pengiriman;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

/** GoSend: kurir instan dengan tarif tetap sampai batas berat, lalu ditambah per kilo di atasnya. */
public class GoSend implements JasaPengiriman {
    public static final long TARIF_TETAP = 15000;
    public static final int BATAS_GRAM = 5000;
    public static final long PER_KILO_LEBIH = 3000;

    @Override
    public long tarif(int beratGram) {
        if (beratGram <= 0) {
            return 0;
        }
        if (beratGram <= BATAS_GRAM) {
            return TARIF_TETAP;
        }
        return TARIF_TETAP + (long) TarifPerKilo.kiloDitagih(beratGram - BATAS_GRAM) * PER_KILO_LEBIH;
    }

    @Override
    public String nama() {
        return "GoSend";
    }

    @Override
    public String estimasi() {
        return "hari yang sama";
    }

    @Override
    public String keterangan() {
        return "Instan, tarif tetap Rp15.000 sampai 5 kg, lalu Rp3.000 tiap kilo di atasnya.";
    }
}

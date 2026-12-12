package pengiriman;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.util.List;

/** Tempat satu-satunya daftar jasa pengiriman yang tersedia. Menambah kurir baru cukup di sini. */
public final class DaftarJasaPengiriman {
    private static final List<JasaPengiriman> SEMUA =
            List.of(new JNE(), new JnT(), new SiCepat(), new PosIndonesia(), new GoSend());

    private DaftarJasaPengiriman() { }

    public static List<JasaPengiriman> semua() {
        return SEMUA;
    }

    /**
     * Mencari jasa pengiriman dari namanya.
     *
     * @throws IllegalArgumentException bila tidak ada jasa dengan nama itu
     */
    public static JasaPengiriman cari(String nama) {
        for (JasaPengiriman j : SEMUA) {
            if (j.nama().equals(nama)) {
                return j;
            }
        }
        throw new IllegalArgumentException("Jasa pengiriman tidak dikenal: " + nama);
    }
}

package pembayaran;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.util.List;

/** Tempat satu-satunya daftar metode pembayaran yang tersedia. Menambah metode baru cukup di sini. */
public final class DaftarMetode {
    private static final List<MetodePembayaran> SEMUA =
            List.of(new TransferBank(), new BayarDiTempat(), new DompetDigital());

    private DaftarMetode() { }

    public static List<MetodePembayaran> semua() {
        return SEMUA;
    }

    /**
     * Mencari metode dari namanya.
     *
     * @throws IllegalArgumentException bila tidak ada metode dengan nama itu
     */
    public static MetodePembayaran cari(String nama) {
        for (MetodePembayaran m : SEMUA) {
            if (m.nama().equals(nama)) {
                return m;
            }
        }
        throw new IllegalArgumentException("Metode pembayaran tidak dikenal: " + nama);
    }
}

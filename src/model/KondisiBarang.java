package model;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

/** Kondisi barang bekas. Inilah yang membedakan katalog thrift dari toko biasa. */
public enum KondisiBarang {
    BARU_DENGAN_LABEL("Baru dengan label"),
    SANGAT_BAIK("Sangat baik"),
    BAIK("Baik"),
    CUKUP("Cukup, ada cacat kecil");

    private final String label;

    KondisiBarang(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * Mencari kondisi dari teks label.
     *
     * @throws IllegalArgumentException bila tidak ada kondisi dengan label tersebut
     */
    public static KondisiBarang dariLabel(String teks) {
        for (KondisiBarang k : values()) {
            if (k.label.equalsIgnoreCase(teks.trim())) {
                return k;
            }
        }
        throw new IllegalArgumentException("Kondisi barang tidak dikenal: " + teks);
    }

    @Override
    public String toString() {
        return label;
    }
}

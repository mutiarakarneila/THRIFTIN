package model;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

/** Tahap pesanan: diproses penjual, dikirim, lalu selesai ketika pembeli menerima barangnya. */
public enum StatusPesanan {
    DIPROSES("Diproses"),
    DIKIRIM("Dikirim"),
    SELESAI("Selesai");

    private final String label;

    StatusPesanan(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** Mengubah nilai dari basis data kembali menjadi status. */
    public static StatusPesanan dariNama(String nama) {
        return valueOf(nama);
    }
}

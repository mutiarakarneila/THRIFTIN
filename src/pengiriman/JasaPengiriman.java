package pengiriman;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

/**
 * Pola Strategy: setiap jasa pengiriman (kurir) menghitung sendiri tarifnya dari berat paket.
 * Layanan belanja hanya memanggil tarif() tanpa perlu tahu rumus kurir yang dipilih, sehingga
 * kurir baru cukup ditambahkan sebagai kelas baru dan didaftarkan di DaftarJasaPengiriman.
 */
public interface JasaPengiriman {

    /**
     * Menghitung ongkos kirim.
     *
     * @param beratGram berat paket dalam gram
     * @return ongkos kirim dalam rupiah, tidak pernah negatif; 0 bila beratnya nol
     */
    long tarif(int beratGram);

    /** Nama yang ditampilkan di daftar pilihan dan tersimpan pada pesanan. */
    String nama();

    /** Perkiraan lama pengiriman, misalnya "2-4 hari". */
    String estimasi();

    /** Penjelasan singkat aturan tarifnya, ditampilkan kepada pembeli. */
    String keterangan();
}

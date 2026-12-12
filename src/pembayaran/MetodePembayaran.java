package pembayaran;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

/**
 * Pola Strategy: setiap metode pembayaran menentukan sendiri biaya tambahannya.
 * Layanan belanja hanya memanggil biayaTambahan() tanpa perlu tahu metode apa yang dipilih,
 * sehingga metode baru cukup ditambahkan sebagai kelas baru tanpa mengubah kode yang sudah ada.
 */
public interface MetodePembayaran {

    /**
     * Menghitung biaya tambahan di atas harga barang.
     *
     * @param subtotal jumlah harga barang sebelum biaya tambahan, dalam rupiah
     * @return biaya tambahan dalam rupiah, tidak pernah negatif
     */
    long biayaTambahan(long subtotal);

    /** Nama yang ditampilkan di daftar pilihan dan tersimpan pada pesanan. */
    String nama();

    /** Penjelasan singkat aturan biayanya, ditampilkan kepada pembeli. */
    String keterangan();
}

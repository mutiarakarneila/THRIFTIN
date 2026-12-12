package pembayaran;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

/** Dompet digital: biaya layanan 1,5 persen dari subtotal, selalu dibulatkan ke atas ke rupiah penuh. */
public class DompetDigital implements MetodePembayaran {
    // 15 per seribu = 1,5 persen. Dihitung dengan bilangan bulat agar tidak ada selisih pecahan.
    private static final long PER_SERIBU = 15;

    @Override
    public long biayaTambahan(long subtotal) {
        if (subtotal <= 0) {
            return 0;
        }
        return (subtotal * PER_SERIBU + 999) / 1000;
    }

    @Override
    public String nama() {
        return "Dompet digital";
    }

    @Override
    public String keterangan() {
        return "Biaya layanan 1,5% dari harga barang.";
    }
}

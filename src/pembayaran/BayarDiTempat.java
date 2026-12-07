package pembayaran;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

/** Bayar di tempat (COD): biaya tetap untuk penanganan uang tunai oleh kurir. */
public class BayarDiTempat implements MetodePembayaran {
    public static final long BIAYA_TETAP = 5000;

    @Override
    public long biayaTambahan(long subtotal) {
        return subtotal > 0 ? BIAYA_TETAP : 0;
    }

    @Override
    public String nama() {
        return "Bayar di tempat (COD)";
    }

    @Override
    public String keterangan() {
        return "Biaya tetap Rp5.000 per pesanan.";
    }
}

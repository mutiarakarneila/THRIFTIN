package pembayaran;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

/** Transfer bank tanpa biaya tambahan. */
public class TransferBank implements MetodePembayaran {

    @Override
    public long biayaTambahan(long subtotal) {
        return 0;
    }

    @Override
    public String nama() {
        return "Transfer bank";
    }

    @Override
    public String keterangan() {
        return "Tanpa biaya tambahan.";
    }
}

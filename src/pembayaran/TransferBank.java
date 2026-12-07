package pembayaran;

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

package eksepsi;

/** Dilempar ketika jumlah yang diminta melebihi stok barang yang tersisa. */
public class StokTidakCukupException extends ThriftinException {
    private static final long serialVersionUID = 1L;
    private final String namaProduk;
    private final int stokTersisa;

    public StokTidakCukupException(String namaProduk, int stokTersisa) {
        super("Stok \"" + namaProduk + "\" tidak cukup, tersisa " + stokTersisa + ".");
        this.namaProduk = namaProduk;
        this.stokTersisa = stokTersisa;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public int getStokTersisa() {
        return stokTersisa;
    }
}

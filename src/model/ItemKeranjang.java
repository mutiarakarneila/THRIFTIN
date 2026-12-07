package model;

/** Satu baris di keranjang: sebuah produk beserta jumlah yang ingin dibeli. */
public class ItemKeranjang {
    private final Produk produk;
    private int jumlah;

    public ItemKeranjang(Produk produk, int jumlah) {
        this.produk = produk;
        this.jumlah = jumlah;
    }

    public Produk getProduk() {
        return produk;
    }

    public int getJumlah() {
        return jumlah;
    }

    void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public long subtotal() {
        return produk.getHarga() * jumlah;
    }
}

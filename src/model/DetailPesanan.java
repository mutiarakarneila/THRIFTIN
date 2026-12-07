package model;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

/**
 * Satu baris pesanan. Nama dan harga disalin saat pembelian, supaya riwayat tidak berubah
 * walaupun penjual kemudian mengubah atau menghapus produknya.
 */
public class DetailPesanan {
    private final int idProduk;
    private final String namaProduk;
    private final int jumlah;
    private final long hargaSatuan;

    public DetailPesanan(int idProduk, String namaProduk, int jumlah, long hargaSatuan) {
        this.idProduk = idProduk;
        this.namaProduk = namaProduk;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
    }

    public int getIdProduk() {
        return idProduk;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public int getJumlah() {
        return jumlah;
    }

    public long getHargaSatuan() {
        return hargaSatuan;
    }

    public long subtotal() {
        return hargaSatuan * jumlah;
    }
}

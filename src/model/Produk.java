package model;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

/** Satu barang thrift yang dijual. Barang bekas biasanya hanya satu buah, jadi stok umumnya 1. */
public class Produk {
    private int id;
    private final int idPenjual;
    private final String nama;
    private final String kategori;
    private final String ukuran;
    private final KondisiBarang kondisi;
    private final long harga;
    private int stok;
    private final String deskripsi;
    private final String foto;

    /** Produk tanpa foto. */
    public Produk(int id, int idPenjual, String nama, String kategori, String ukuran,
                  KondisiBarang kondisi, long harga, int stok, String deskripsi) {
        this(id, idPenjual, nama, kategori, ukuran, kondisi, harga, stok, deskripsi, "");
    }

    /** foto adalah nama berkas di folder foto/ (bukan path penuh); string kosong berarti belum ada foto. */
    public Produk(int id, int idPenjual, String nama, String kategori, String ukuran,
                  KondisiBarang kondisi, long harga, int stok, String deskripsi, String foto) {
        this.id = id;
        this.idPenjual = idPenjual;
        this.nama = nama;
        this.kategori = kategori;
        this.ukuran = ukuran;
        this.kondisi = kondisi;
        this.harga = harga;
        this.stok = stok;
        this.deskripsi = deskripsi;
        this.foto = foto == null ? "" : foto;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdPenjual() {
        return idPenjual;
    }

    public String getNama() {
        return nama;
    }

    public String getKategori() {
        return kategori;
    }

    public String getUkuran() {
        return ukuran;
    }

    public KondisiBarang getKondisi() {
        return kondisi;
    }

    public long getHarga() {
        return harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public String getFoto() {
        return foto;
    }

    public boolean punyaFoto() {
        return !foto.isEmpty();
    }

    /** Barang masih bisa dibeli selama stoknya belum habis. */
    public boolean tersedia() {
        return stok > 0;
    }
}

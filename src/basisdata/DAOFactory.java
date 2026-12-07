package basisdata;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

/**
 * Pola Factory Method: tempat tunggal yang memutuskan DAO mana yang dipakai.
 * Kelas lain meminta "satu set DAO" tanpa tahu apakah isinya MySQL atau memori,
 * sehingga mengganti sumber data cukup mengubah satu argumen.
 */
public final class DAOFactory {

    public enum Sumber { MYSQL, MEMORI }

    /** Tiga DAO yang selalu dipakai bersama. */
    public record Kumpulan(PenggunaDAO pengguna, ProdukDAO produk, PesananDAO pesanan) { }

    private DAOFactory() { }

    public static Kumpulan buat(Sumber sumber) {
        return switch (sumber) {
            case MYSQL -> new Kumpulan(new PenggunaDAOMySQL(), new ProdukDAOMySQL(),
                    new PesananDAOMySQL());
            case MEMORI -> {
                ProdukDAOMemori produk = new ProdukDAOMemori();
                yield new Kumpulan(new PenggunaDAOMemori(), produk, new PesananDAOMemori(produk));
            }
        };
    }
}

package basisdata;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.util.List;
import eksepsi.KesalahanBasisDataException;
import model.Produk;

/** Pola DAO: kontrak penyimpanan produk. */
public interface ProdukDAO {

    /** Menyimpan produk baru dan mengisi id-nya. */
    void simpan(Produk produk) throws KesalahanBasisDataException;

    /** Memperbarui produk yang idnya sama. */
    void perbarui(Produk produk) throws KesalahanBasisDataException;

    void hapus(int id) throws KesalahanBasisDataException;

    /** @return produk dengan id itu, atau null bila tidak ada */
    Produk cariId(int id) throws KesalahanBasisDataException;

    /** @return seluruh produk, termasuk yang stoknya habis */
    List<Produk> semua() throws KesalahanBasisDataException;

    /** @return produk milik satu penjual */
    List<Produk> milikPenjual(int idPenjual) throws KesalahanBasisDataException;
}

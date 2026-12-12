package basisdata;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import eksepsi.KesalahanBasisDataException;
import model.Pengguna;

/** Pola DAO: kontrak penyimpanan akun, tanpa menyebut MySQL atau memori. */
public interface PenggunaDAO {

    /** Menyimpan akun baru dan mengisi id-nya. */
    void simpan(Pengguna pengguna) throws KesalahanBasisDataException;

    /** @return akun dengan username itu, atau null bila tidak ada */
    Pengguna cariUsername(String username) throws KesalahanBasisDataException;
}

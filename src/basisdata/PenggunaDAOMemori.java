package basisdata;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.util.ArrayList;
import java.util.List;
import model.Pengguna;

/** Penyimpanan akun di memori. Dipakai untuk pengujian dan sebagai cadangan bila MySQL tidak menyala. */
public class PenggunaDAOMemori implements PenggunaDAO {
    private final List<Pengguna> data = new ArrayList<>();
    private int idBerikut = 1;

    @Override
    public synchronized void simpan(Pengguna pengguna) {
        pengguna.setId(idBerikut++);
        data.add(pengguna);
    }

    @Override
    public synchronized Pengguna cariUsername(String username) {
        for (Pengguna p : data) {
            if (p.getUsername().equalsIgnoreCase(username)) {
                return p;
            }
        }
        return null;
    }
}

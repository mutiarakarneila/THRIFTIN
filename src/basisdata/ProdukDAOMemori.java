package basisdata;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.util.ArrayList;
import java.util.List;
import model.Produk;

/** Penyimpanan produk di memori. Dipakai untuk pengujian dan sebagai cadangan bila MySQL tidak menyala. */
public class ProdukDAOMemori implements ProdukDAO {
    private final List<Produk> data = new ArrayList<>();
    private int idBerikut = 1;

    @Override
    public synchronized void simpan(Produk produk) {
        produk.setId(idBerikut++);
        data.add(produk);
    }

    @Override
    public synchronized void perbarui(Produk produk) {
        for (int i = 0; i < data.size(); i++) {
            if (data.get(i).getId() == produk.getId()) {
                data.set(i, produk);
                return;
            }
        }
    }

    @Override
    public synchronized void hapus(int id) {
        data.removeIf(p -> p.getId() == id);
    }

    @Override
    public synchronized Produk cariId(int id) {
        for (Produk p : data) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    @Override
    public synchronized List<Produk> semua() {
        return new ArrayList<>(data);
    }

    @Override
    public synchronized List<Produk> milikPenjual(int idPenjual) {
        List<Produk> hasil = new ArrayList<>();
        for (Produk p : data) {
            if (p.getIdPenjual() == idPenjual) {
                hasil.add(p);
            }
        }
        return hasil;
    }
}

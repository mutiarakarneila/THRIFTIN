package gui;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.util.ArrayList;
import java.util.List;
import javax.swing.Icon;
import javax.swing.table.AbstractTableModel;
import model.Produk;

/** Model tabel (view) untuk daftar produk. Hanya menampilkan, tanpa aturan bisnis. */
class ModelTabelProduk extends AbstractTableModel {
    private static final String[] KOLOM = {"Foto", "Nama", "Kategori", "Ukuran", "Kondisi", "Harga", "Stok"};
    /** Sisi kotak foto kecil di tabel; tinggi baris tabel perlu sedikit lebih besar dari ini. */
    static final int UKURAN_KECIL = 56;
    private List<Produk> data = new ArrayList<>();

    void muat(List<Produk> baru) {
        this.data = new ArrayList<>(baru);
        fireTableDataChanged();
    }

    Produk barisKe(int baris) {
        return data.get(baris);
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return KOLOM.length;
    }

    @Override
    public String getColumnName(int kolom) {
        return KOLOM[kolom];
    }

    @Override
    public Class<?> getColumnClass(int kolom) {
        return kolom == 0 ? Icon.class : Object.class;
    }

    @Override
    public Object getValueAt(int baris, int kolom) {
        Produk p = data.get(baris);
        return switch (kolom) {
            case 0 -> PemuatFoto.BAWAAN.ikon(p.getFoto(), UKURAN_KECIL, UKURAN_KECIL);
            case 1 -> p.getNama();
            case 2 -> p.getKategori();
            case 3 -> p.getUkuran();
            case 4 -> p.getKondisi().getLabel();
            case 5 -> Tampilan.rupiah(p.getHarga());
            default -> p.getStok();
        };
    }
}

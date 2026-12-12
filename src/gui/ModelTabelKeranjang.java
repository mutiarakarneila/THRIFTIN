package gui;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import model.ItemKeranjang;

/** Model tabel (view) untuk isi keranjang. */
class ModelTabelKeranjang extends AbstractTableModel {
    private static final String[] KOLOM = {"Barang", "Harga", "Jumlah", "Subtotal"};
    private List<ItemKeranjang> data = new ArrayList<>();

    void muat(List<ItemKeranjang> baru) {
        this.data = new ArrayList<>(baru);
        fireTableDataChanged();
    }

    ItemKeranjang barisKe(int baris) {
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
    public Object getValueAt(int baris, int kolom) {
        ItemKeranjang i = data.get(baris);
        return switch (kolom) {
            case 0 -> i.getProduk().getNama();
            case 1 -> Tampilan.rupiah(i.getProduk().getHarga());
            case 2 -> i.getJumlah();
            default -> Tampilan.rupiah(i.subtotal());
        };
    }
}

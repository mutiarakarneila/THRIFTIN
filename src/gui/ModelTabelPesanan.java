package gui;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import model.DetailPesanan;
import model.Pesanan;

/** Model tabel (view) untuk riwayat pesanan. */
class ModelTabelPesanan extends AbstractTableModel {
    private static final String[] KOLOM = {"No", "Tanggal", "Barang", "Metode", "Total"};
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    private List<Pesanan> data = new ArrayList<>();

    void muat(List<Pesanan> baru) {
        this.data = new ArrayList<>(baru);
        fireTableDataChanged();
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
        Pesanan p = data.get(baris);
        return switch (kolom) {
            case 0 -> String.format("TH-%04d", p.getId());
            case 1 -> p.getTanggal().format(FORMAT);
            case 2 -> ringkasBarang(p);
            case 3 -> p.getNamaMetode();
            default -> Tampilan.rupiah(p.total());
        };
    }

    private String ringkasBarang(Pesanan p) {
        StringBuilder sb = new StringBuilder();
        for (DetailPesanan d : p.getDetail()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(d.getNamaProduk());
            if (d.getJumlah() > 1) {
                sb.append(" x").append(d.getJumlah());
            }
        }
        return sb.toString();
    }
}

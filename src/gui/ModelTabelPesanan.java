package gui;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import model.DetailPesanan;
import model.Pesanan;

/** Model tabel (view) untuk riwayat pesanan. */
class ModelTabelPesanan extends AbstractTableModel {
    private static final String[] KOLOM_PEMBELI = {"No", "Tanggal", "Barang", "Metode", "Kurir", "Total", "Status"};
    private static final String[] KOLOM_PENJUAL = {"No", "Tanggal", "Penerima", "Barang", "Kurir", "Total", "Status"};
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    private final String[] kolom;
    private List<Pesanan> data = new ArrayList<>();

    /** sudutPenjual true: tampilkan penerima (untuk penjual); false: tampilkan metode (untuk pembeli). */
    ModelTabelPesanan(boolean sudutPenjual) {
        this.kolom = sudutPenjual ? KOLOM_PENJUAL : KOLOM_PEMBELI;
    }

    Pesanan barisKe(int baris) {
        return data.get(baris);
    }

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
        return kolom.length;
    }

    @Override
    public String getColumnName(int indeks) {
        return kolom[indeks];
    }

    @Override
    public Object getValueAt(int baris, int indeks) {
        Pesanan p = data.get(baris);
        return switch (kolom[indeks]) {
            case "No" -> String.format("TH-%04d", p.getId());
            case "Tanggal" -> p.getTanggal().format(FORMAT);
            case "Penerima" -> p.getPenerima();
            case "Barang" -> ringkasBarang(p);
            case "Metode" -> p.getNamaMetode();
            case "Kurir" -> p.getKurir();
            case "Total" -> Tampilan.rupiah(p.total());
            default -> p.getStatus().getLabel();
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

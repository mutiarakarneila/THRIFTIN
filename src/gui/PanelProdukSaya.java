package gui;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import eksepsi.KesalahanBasisDataException;
import model.Produk;

/** Tab untuk penjual: melihat, menambah, mengubah, dan menghapus barang dagangannya. */
class PanelProdukSaya extends JPanel implements Segarkan {
    private final KontrolToko kontrol;
    private final ModelTabelProduk modelTabel = new ModelTabelProduk();
    private final JTable tabel = new JTable(modelTabel);

    PanelProdukSaya(KontrolToko kontrol) {
        this.kontrol = kontrol;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(Tampilan.LATAR);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Tampilan.aturTabelProduk(tabel);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        JButton tambah = Tampilan.tombolUtama("Tambah barang");
        JButton ubah = new JButton("Ubah");
        JButton hapus = new JButton("Hapus");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        tombol.setOpaque(false);
        tombol.add(tambah);
        tombol.add(ubah);
        tombol.add(hapus);
        add(tombol, BorderLayout.NORTH);

        tambah.addActionListener(e -> bukaForm(null));
        ubah.addActionListener(e -> {
            Produk p = terpilih();
            if (p != null) {
                bukaForm(p);
            }
        });
        hapus.addActionListener(e -> hapusTerpilih());
    }

    @Override
    public void segarkan() {
        try {
            modelTabel.muat(kontrol.produkSaya());
        } catch (KesalahanBasisDataException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Basis data", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Produk terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih barang dulu.");
            return null;
        }
        return modelTabel.barisKe(baris);
    }

    private void bukaForm(Produk awal) {
        DialogProduk dialog = new DialogProduk(SwingUtilities.getWindowAncestor(this), kontrol, awal);
        dialog.setVisible(true);
        if (dialog.tersimpan()) {
            segarkan();
        }
    }

    private void hapusTerpilih() {
        Produk p = terpilih();
        if (p == null) {
            return;
        }
        int ya = JOptionPane.showConfirmDialog(this, "Hapus \"" + p.getNama() + "\"?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (ya != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            kontrol.hapusProduk(p);
            segarkan();
        } catch (KesalahanBasisDataException e) {
            // produk yang sudah pernah dibeli tidak bisa dihapus karena masih dirujuk riwayat pesanan
            JOptionPane.showMessageDialog(this, "Barang ini tidak dapat dihapus, mungkin sudah pernah dipesan.\n"
                    + "Ubah stoknya menjadi 0 sebagai gantinya.", "Gagal menghapus", JOptionPane.WARNING_MESSAGE);
        }
    }
}

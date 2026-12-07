package gui;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import eksepsi.KesalahanBasisDataException;

/** Tab riwayat pesanan milik pembeli yang sedang masuk. */
class PanelRiwayat extends JPanel implements Segarkan {
    private final KontrolToko kontrol;
    private final ModelTabelPesanan modelTabel = new ModelTabelPesanan();

    PanelRiwayat(KontrolToko kontrol) {
        this.kontrol = kontrol;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(Tampilan.LATAR);
        JTable tabel = new JTable(modelTabel);
        tabel.setRowHeight(24);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
    }

    @Override
    public void segarkan() {
        try {
            modelTabel.muat(kontrol.riwayatPesanan());
        } catch (KesalahanBasisDataException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Basis data", JOptionPane.ERROR_MESSAGE);
        }
    }
}

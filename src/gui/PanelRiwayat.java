package gui;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import model.Pesanan;
import model.StatusPesanan;

/** Tab riwayat pesanan pembeli: melihat status pengiriman dan menandai pesanan diterima. */
class PanelRiwayat extends JPanel implements Segarkan {
    private final KontrolToko kontrol;
    private final ModelTabelPesanan modelTabel = new ModelTabelPesanan(false);
    private final JTable tabel = new JTable(modelTabel);
    private final JLabel labelDetail = new JLabel("Pilih pesanan untuk melihat status pengirimannya.");
    private final JButton diterima = Tampilan.tombolUtama("Pesanan diterima");

    PanelRiwayat(KontrolToko kontrol) {
        this.kontrol = kontrol;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(Tampilan.LATAR);
        tabel.setRowHeight(24);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout(8, 4));
        bawah.setOpaque(false);
        bawah.add(labelDetail, BorderLayout.CENTER);
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);
        aksi.add(diterima);
        bawah.add(aksi, BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);

        diterima.setEnabled(false);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanDetail();
            }
        });
        diterima.addActionListener(e -> tandaiDiterima());
    }

    @Override
    public void segarkan() {
        try {
            modelTabel.muat(kontrol.riwayatPesanan());
            tampilkanDetail();
        } catch (KesalahanBasisDataException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Basis data", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Pesanan terpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? null : modelTabel.barisKe(baris);
    }

    private void tampilkanDetail() {
        Pesanan p = terpilih();
        if (p == null) {
            labelDetail.setText("Pilih pesanan untuk melihat status pengirimannya.");
            diterima.setEnabled(false);
            return;
        }
        String pengiriman = switch (p.getStatus()) {
            case DIPROSES -> "Menunggu penjual mengirim barang lewat " + p.getKurir() + ".";
            case DIKIRIM -> "Dikirim lewat " + p.getKurir() + ", resi " + p.getNoResi() + ".";
            case SELESAI -> "Selesai. Dikirim lewat " + p.getKurir() + ", resi " + p.getNoResi() + ".";
        };
        labelDetail.setText("<html><b>" + p.getStatus().getLabel() + "</b>: " + pengiriman
                + "<br>Ongkos kirim " + Tampilan.rupiah(p.getOngkir()) + " (" + p.getKurir() + ", perkiraan "
                + String.format("%.1f", p.getBeratGram() / 1000.0) + " kg)"
                + "<br>Alamat tujuan: " + p.getAlamat() + "</html>");
        diterima.setEnabled(p.getStatus() == StatusPesanan.DIKIRIM);
    }

    private void tandaiDiterima() {
        Pesanan p = terpilih();
        if (p == null) {
            return;
        }
        try {
            kontrol.terimaPesanan(p);
            segarkan();
        } catch (DataTidakValidException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Tidak bisa diproses", JOptionPane.WARNING_MESSAGE);
        } catch (KesalahanBasisDataException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Basis data", JOptionPane.ERROR_MESSAGE);
        }
    }
}

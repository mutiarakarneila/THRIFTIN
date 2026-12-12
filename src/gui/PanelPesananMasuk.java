package gui;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import model.DetailPesanan;
import model.Pesanan;
import model.StatusPesanan;

/** Tab untuk penjual: pesanan yang masuk, siapa penerimanya, ke mana dikirim, dan tombol kirim. */
class PanelPesananMasuk extends JPanel implements Segarkan {
    private final KontrolToko kontrol;
    private final ModelTabelPesanan modelTabel = new ModelTabelPesanan(true);
    private final JTable tabel = new JTable(modelTabel);
    private final JLabel labelDetail = new JLabel("Pilih pesanan untuk melihat rinciannya.");
    private final JButton kirim = Tampilan.tombolUtama("Kirim pesanan...");

    PanelPesananMasuk(KontrolToko kontrol) {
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
        aksi.add(kirim);
        bawah.add(aksi, BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);

        kirim.setEnabled(false);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanDetail();
            }
        });
        kirim.addActionListener(e -> kirimTerpilih());
    }

    @Override
    public void segarkan() {
        try {
            modelTabel.muat(kontrol.pesananMasuk());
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
            labelDetail.setText(modelTabel.getRowCount() == 0
                    ? "Belum ada pesanan masuk." : "Pilih pesanan untuk melihat rinciannya.");
            kirim.setEnabled(false);
            return;
        }
        StringBuilder rincian = new StringBuilder();
        for (DetailPesanan d : p.getDetail()) {
            rincian.append(d.getNamaProduk()).append(" x").append(d.getJumlah()).append("; ");
        }
        String pilihan = String.format("Kurir pilihan pembeli: %s (ongkir %s, perkiraan %.1f kg).",
                p.getKurir(), Tampilan.rupiah(p.getOngkir()), p.getBeratGram() / 1000.0);
        String pengiriman = p.getStatus() == StatusPesanan.DIPROSES
                ? "Belum dikirim. " + pilihan
                : "Dikirim lewat " + p.getKurir() + ", resi " + p.getNoResi() + ".";
        labelDetail.setText("<html><b>" + p.getPenerima() + "</b> - " + p.getAlamat()
                + "<br>" + rincian + "Pembayaran: " + p.getNamaMetode()
                + "<br>" + pengiriman + "</html>");
        kirim.setEnabled(p.getStatus() == StatusPesanan.DIPROSES);
    }

    private void kirimTerpilih() {
        Pesanan p = terpilih();
        if (p == null) {
            return;
        }
        JTextField isiResi = new JTextField(16);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Kurir (pilihan pembeli)"));
        form.add(new JLabel(p.getKurir()));
        form.add(new JLabel("Nomor resi"));
        form.add(isiResi);
        int ya = JOptionPane.showConfirmDialog(this, form,
                String.format("Kirim pesanan TH-%04d", p.getId()), JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (ya != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            kontrol.kirimPesanan(p, isiResi.getText());
            segarkan();
        } catch (DataTidakValidException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Isian belum benar", JOptionPane.WARNING_MESSAGE);
        } catch (KesalahanBasisDataException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Basis data", JOptionPane.ERROR_MESSAGE);
        }
    }
}

package gui;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import eksepsi.StokTidakCukupException;
import model.Pesanan;
import pembayaran.DaftarMetode;
import pembayaran.MetodePembayaran;

/** Tab keranjang: isi keranjang, pilih metode pembayaran, lihat rincian biaya, lalu bayar. */
class PanelKeranjang extends JPanel implements Segarkan {
    private final KontrolToko kontrol;
    private final ModelTabelKeranjang modelTabel = new ModelTabelKeranjang();
    private final JTable tabel = new JTable(modelTabel);
    private final JComboBox<MetodePembayaran> pilihMetode = new JComboBox<>();
    private final JLabel labelKeterangan = new JLabel(" ");
    private final JLabel labelSubtotal = new JLabel();
    private final JLabel labelBiaya = new JLabel();
    private final JLabel labelTotal = new JLabel();

    PanelKeranjang(KontrolToko kontrol) {
        this.kontrol = kontrol;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(Tampilan.LATAR);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(24);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        for (MetodePembayaran m : DaftarMetode.semua()) {
            pilihMetode.addItem(m);
        }
        // tampilkan nama metode, bukan alamat objeknya
        pilihMetode.setRenderer((daftar, nilai, indeks, dipilih, fokus) -> {
            JLabel l = new JLabel(nilai == null ? "" : nilai.nama());
            l.setOpaque(true);
            l.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            if (dipilih) {
                l.setBackground(daftar.getSelectionBackground());
                l.setForeground(daftar.getSelectionForeground());
            }
            return l;
        });

        JPanel kanan = new JPanel(new GridLayout(0, 1, 4, 4));
        kanan.setOpaque(false);
        JButton hapus = new JButton("Hapus dari keranjang");
        JButton bayar = Tampilan.tombolUtama("Bayar sekarang");
        kanan.add(new JLabel("Metode pembayaran"));
        kanan.add(pilihMetode);
        kanan.add(labelKeterangan);
        kanan.add(labelSubtotal);
        kanan.add(labelBiaya);
        labelTotal.setFont(Tampilan.JUDUL.deriveFont(18f));
        kanan.add(labelTotal);
        kanan.add(bayar);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.setOpaque(false);
        bawah.add(hapus);

        JPanel samping = new JPanel(new BorderLayout());
        samping.setOpaque(false);
        samping.add(kanan, BorderLayout.NORTH);
        add(samping, BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);

        pilihMetode.addActionListener(e -> hitungUlang());
        hapus.addActionListener(e -> hapusTerpilih());
        bayar.addActionListener(e -> bayar());
    }

    @Override
    public void segarkan() {
        modelTabel.muat(kontrol.getKeranjang().daftar());
        hitungUlang();
    }

    // biaya tambahan dihitung oleh metode yang dipilih (Strategy), panel ini tidak tahu rumusnya
    private void hitungUlang() {
        MetodePembayaran metode = (MetodePembayaran) pilihMetode.getSelectedItem();
        long subtotal = kontrol.getKeranjang().subtotal();
        long biaya = metode == null ? 0 : metode.biayaTambahan(subtotal);
        labelKeterangan.setText(metode == null ? " " : metode.keterangan());
        labelSubtotal.setText("Subtotal barang: " + Tampilan.rupiah(subtotal));
        labelBiaya.setText("Biaya tambahan: " + Tampilan.rupiah(biaya));
        labelTotal.setText("Total: " + Tampilan.rupiah(subtotal + biaya));
    }

    private void hapusTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih barang di keranjang dulu.");
            return;
        }
        kontrol.hapusDariKeranjang(modelTabel.barisKe(baris).getProduk().getId());
        segarkan();
    }

    private void bayar() {
        try {
            Pesanan p = kontrol.bayar((MetodePembayaran) pilihMetode.getSelectedItem());
            JOptionPane.showMessageDialog(this, String.format(
                    "Pesanan TH-%04d berhasil.%nTotal dibayar %s lewat %s.", p.getId(),
                    Tampilan.rupiah(p.total()), p.getNamaMetode()), "Terima kasih",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (DataTidakValidException | StokTidakCukupException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Pesanan gagal",
                    JOptionPane.WARNING_MESSAGE);
        } catch (KesalahanBasisDataException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Basis data", JOptionPane.ERROR_MESSAGE);
        }
        segarkan();
    }
}

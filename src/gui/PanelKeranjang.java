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
import javax.swing.JTextArea;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import eksepsi.StokTidakCukupException;
import model.Pesanan;
import pembayaran.DaftarMetode;
import pembayaran.MetodePembayaran;
import pengiriman.BeratBarang;
import pengiriman.DaftarJasaPengiriman;
import pengiriman.JasaPengiriman;

/** Tab keranjang: isi keranjang, pilih metode pembayaran, lihat rincian biaya, lalu bayar. */
class PanelKeranjang extends JPanel implements Segarkan {
    private final KontrolToko kontrol;
    private final ModelTabelKeranjang modelTabel = new ModelTabelKeranjang();
    private final JTable tabel = new JTable(modelTabel);
    private final JComboBox<MetodePembayaran> pilihMetode = new JComboBox<>();
    private final JLabel labelKeterangan = new JLabel(" ");
    private final JComboBox<JasaPengiriman> pilihJasa = new JComboBox<>();
    private final JLabel labelKeteranganJasa = new JLabel(" ");
    private final JLabel labelSubtotal = new JLabel();
    private final JLabel labelBiaya = new JLabel();
    private final JLabel labelOngkir = new JLabel();
    private final JLabel labelTotal = new JLabel();
    private final JTextArea isiAlamat = new JTextArea(2, 18);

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

        for (JasaPengiriman j : DaftarJasaPengiriman.semua()) {
            pilihJasa.addItem(j);
        }
        pilihJasa.setRenderer((daftar, nilai, indeks, dipilih, fokus) -> {
            JLabel l = new JLabel(nilai == null ? "" : nilai.nama() + " (" + nilai.estimasi() + ")");
            l.setOpaque(true);
            l.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            if (dipilih) {
                l.setBackground(daftar.getSelectionBackground());
                l.setForeground(daftar.getSelectionForeground());
            }
            return l;
        });

        JPanel kanan = new JPanel(new GridLayout(0, 1, 2, 2));
        kanan.setOpaque(false);
        JButton hapus = new JButton("Hapus dari keranjang");
        JButton bayar = Tampilan.tombolUtama("Bayar sekarang");
        kanan.add(new JLabel("Metode pembayaran"));
        kanan.add(pilihMetode);
        kanan.add(labelKeterangan);
        kanan.add(new JLabel("Jasa pengiriman"));
        kanan.add(pilihJasa);
        kanan.add(labelKeteranganJasa);
        kanan.add(labelSubtotal);
        kanan.add(labelBiaya);
        kanan.add(labelOngkir);
        labelTotal.setFont(Tampilan.JUDUL.deriveFont(18f));
        kanan.add(labelTotal);

        isiAlamat.setLineWrap(true);
        isiAlamat.setWrapStyleWord(true);
        JPanel alamat = new JPanel(new BorderLayout(0, 4));
        alamat.setOpaque(false);
        alamat.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        alamat.add(new JLabel("Alamat pengiriman"), BorderLayout.NORTH);
        alamat.add(new JScrollPane(isiAlamat), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.setOpaque(false);
        bawah.add(hapus);

        JPanel samping = new JPanel(new BorderLayout());
        samping.setOpaque(false);
        alamat.add(bayar, BorderLayout.SOUTH);
        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(kanan, BorderLayout.NORTH);
        atas.add(alamat, BorderLayout.CENTER);
        samping.add(atas, BorderLayout.NORTH);
        add(samping, BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);

        pilihMetode.addActionListener(e -> hitungUlang());
        pilihJasa.addActionListener(e -> hitungUlang());
        hapus.addActionListener(e -> hapusTerpilih());
        bayar.addActionListener(e -> bayar());
    }

    @Override
    public void segarkan() {
        modelTabel.muat(kontrol.getKeranjang().daftar());
        hitungUlang();
    }

    // biaya tambahan dan ongkir dihitung oleh metode dan jasa yang dipilih (Strategy),
    // panel ini tidak tahu rumusnya
    private void hitungUlang() {
        MetodePembayaran metode = (MetodePembayaran) pilihMetode.getSelectedItem();
        JasaPengiriman jasa = (JasaPengiriman) pilihJasa.getSelectedItem();
        long subtotal = kontrol.getKeranjang().subtotal();
        int berat = BeratBarang.total(kontrol.getKeranjang());
        long biaya = metode == null ? 0 : metode.biayaTambahan(subtotal);
        long ongkir = jasa == null ? 0 : jasa.tarif(berat);
        labelKeterangan.setText(metode == null ? " " : metode.keterangan());
        labelKeteranganJasa.setText(jasa == null ? " " : jasa.keterangan());
        labelSubtotal.setText("Subtotal barang: " + Tampilan.rupiah(subtotal));
        labelBiaya.setText("Biaya tambahan: " + Tampilan.rupiah(biaya));
        labelOngkir.setText(String.format("Ongkos kirim (%.1f kg): %s", berat / 1000.0, Tampilan.rupiah(ongkir)));
        labelTotal.setText("Total: " + Tampilan.rupiah(subtotal + biaya + ongkir));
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
            Pesanan p = kontrol.bayar((MetodePembayaran) pilihMetode.getSelectedItem(),
                    (JasaPengiriman) pilihJasa.getSelectedItem(), isiAlamat.getText());
            isiAlamat.setText("");
            JOptionPane.showMessageDialog(this, String.format(
                    "Pesanan TH-%04d berhasil.%nTotal %s (ongkir %s) lewat %s.%nDikirim via %s ke: %s",
                    p.getId(), Tampilan.rupiah(p.total()), Tampilan.rupiah(p.getOngkir()),
                    p.getNamaMetode(), p.getKurir(), p.getAlamat()), "Terima kasih",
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

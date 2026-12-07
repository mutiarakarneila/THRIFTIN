package gui;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import eksepsi.StokTidakCukupException;
import model.Produk;

/** Tab katalog untuk pembeli: cari, saring kategori, urutkan, lihat detail, dan masukkan ke keranjang. */
class PanelKatalog extends JPanel implements Segarkan {
    private final KontrolToko kontrol;
    private final ModelTabelProduk modelTabel = new ModelTabelProduk();
    private final JTable tabel = new JTable(modelTabel);
    private final JTextField isiCari = new JTextField(16);
    private final JComboBox<String> pilihKategori = new JComboBox<>();
    private final JComboBox<KontrolToko.Urutan> pilihUrutan = new JComboBox<>(KontrolToko.Urutan.values());
    private final JLabel labelDetail = new JLabel(" ");
    private final JLabel fotoBesar = new JLabel();
    private final JLabel teksDetail = new JLabel();
    private final JSpinner jumlah = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));

    private static final int UKURAN_BESAR = 220;

    PanelKatalog(KontrolToko kontrol) {
        this.kontrol = kontrol;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(Tampilan.LATAR);

        pilihKategori.addItem(KontrolToko.SEMUA_KATEGORI);
        for (String k : KontrolToko.KATEGORI) {
            pilihKategori.addItem(k);
        }

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        atas.setOpaque(false);
        JButton cari = Tampilan.tombolUtama("Cari");
        atas.add(new JLabel("Cari barang"));
        atas.add(isiCari);
        atas.add(pilihKategori);
        atas.add(new JLabel("Urutkan"));
        atas.add(pilihUrutan);
        atas.add(cari);
        add(atas, BorderLayout.NORTH);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Tampilan.aturTabelProduk(tabel);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        JPanel samping = new JPanel(new BorderLayout(0, 8));
        samping.setBackground(java.awt.Color.WHITE);
        samping.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new java.awt.Color(0xD9D3C5)),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        samping.setPreferredSize(new java.awt.Dimension(UKURAN_BESAR + 24, 10));
        fotoBesar.setHorizontalAlignment(JLabel.CENTER);
        teksDetail.setVerticalAlignment(JLabel.TOP);
        samping.add(fotoBesar, BorderLayout.NORTH);
        samping.add(teksDetail, BorderLayout.CENTER);
        add(samping, BorderLayout.EAST);
        kosongkanDetail();

        JPanel bawah = new JPanel(new BorderLayout(8, 4));
        bawah.setOpaque(false);
        bawah.add(labelDetail, BorderLayout.CENTER);
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);
        JButton tambah = Tampilan.tombolUtama("Masukkan ke keranjang");
        aksi.add(new JLabel("Jumlah"));
        aksi.add(jumlah);
        aksi.add(tambah);
        bawah.add(aksi, BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);

        cari.addActionListener(e -> segarkan());
        isiCari.addActionListener(e -> segarkan());
        pilihKategori.addActionListener(e -> segarkan());
        pilihUrutan.addActionListener(e -> segarkan());
        tambah.addActionListener(e -> tambahKeKeranjang());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanDetail();
            }
        });
    }

    @Override
    public void segarkan() {
        try {
            modelTabel.muat(kontrol.katalog(isiCari.getText(), (String) pilihKategori.getSelectedItem(),
                    (KontrolToko.Urutan) pilihUrutan.getSelectedItem()));
            labelDetail.setText(modelTabel.getRowCount() + " barang ditemukan.");
            kosongkanDetail();
        } catch (KesalahanBasisDataException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Basis data", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tampilkanDetail() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            kosongkanDetail();
            return;
        }
        Produk p = modelTabel.barisKe(baris);
        fotoBesar.setIcon(PemuatFoto.BAWAAN.ikon(p.getFoto(), UKURAN_BESAR, UKURAN_BESAR));
        teksDetail.setText("<html><div style='width:" + (UKURAN_BESAR - 10) + "px'><b>" + p.getNama()
                + "</b><br>" + Tampilan.rupiah(p.getHarga()) + "<br>Ukuran " + p.getUkuran()
                + " - " + p.getKondisi().getLabel() + "<br><br>" + p.getDeskripsi() + "</div></html>");
    }

    private void kosongkanDetail() {
        fotoBesar.setIcon(PemuatFoto.BAWAAN.ikon("", UKURAN_BESAR, UKURAN_BESAR));
        teksDetail.setText("<html><i>Pilih barang untuk melihat fotonya.</i></html>");
    }

    private void tambahKeKeranjang() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih barang dulu.");
            return;
        }
        try {
            kontrol.tambahKeKeranjang(modelTabel.barisKe(baris), (Integer) jumlah.getValue());
            JOptionPane.showMessageDialog(this, "Barang masuk ke keranjang.");
        } catch (DataTidakValidException | StokTidakCukupException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Tidak bisa ditambahkan",
                    JOptionPane.WARNING_MESSAGE);
        }
    }
}

package gui;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import layanan.PenyimpanFoto;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import model.KondisiBarang;
import model.Produk;

/** Form tambah atau ubah produk untuk penjual. Bila awal null berarti tambah, bila terisi berarti ubah. */
class DialogProduk extends JDialog {
    private final KontrolToko kontrol;
    private final Produk awal;
    private boolean tersimpan = false;

    private final JTextField isiNama = new JTextField(22);
    private final JComboBox<String> pilihKategori = new JComboBox<>(KontrolToko.KATEGORI.toArray(new String[0]));
    private final JTextField isiUkuran = new JTextField("All", 8);
    private final JComboBox<KondisiBarang> pilihKondisi = new JComboBox<>(KondisiBarang.values());
    private final JTextField isiHarga = new JTextField(10);
    private final JTextField isiStok = new JTextField("1", 5);
    private final JTextField isiDeskripsi = new JTextField(22);
    private final JLabel pratinjau = new JLabel();
    private final JLabel namaFoto = new JLabel("Belum ada foto");
    private File fotoBaru;   // berkas yang dipilih pengguna; baru disalin ke foto/ saat Simpan
    private String fotoLama = "";

    DialogProduk(Window pemilik, KontrolToko kontrol, Produk awal) {
        super(pemilik, awal == null ? "Tambah barang" : "Ubah barang", ModalityType.APPLICATION_MODAL);
        this.kontrol = kontrol;
        this.awal = awal;

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        form.add(new JLabel("Nama barang"));
        form.add(isiNama);
        form.add(new JLabel("Kategori"));
        form.add(pilihKategori);
        form.add(new JLabel("Ukuran"));
        form.add(isiUkuran);
        form.add(new JLabel("Kondisi"));
        form.add(pilihKondisi);
        form.add(new JLabel("Harga (Rp)"));
        form.add(isiHarga);
        form.add(new JLabel("Stok"));
        form.add(isiStok);
        form.add(new JLabel("Deskripsi"));
        form.add(isiDeskripsi);
        JButton pilihFoto = new JButton("Pilih foto...");
        form.add(pilihFoto);
        form.add(namaFoto);

        pratinjau.setHorizontalAlignment(JLabel.CENTER);
        pratinjau.setBorder(BorderFactory.createEmptyBorder(8, 12, 0, 12));

        JButton simpan = Tampilan.tombolUtama("Simpan");
        JButton batal = new JButton("Batal");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.add(batal);
        tombol.add(simpan);

        add(pratinjau, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
        isiDariProduk();
        tampilkanPratinjau();
        pack();
        setLocationRelativeTo(pemilik);

        simpan.addActionListener(e -> prosesSimpan());
        batal.addActionListener(e -> dispose());
        pilihFoto.addActionListener(e -> pilihBerkasFoto());
        getRootPane().setDefaultButton(simpan);
    }

    boolean tersimpan() {
        return tersimpan;
    }

    private void isiDariProduk() {
        if (awal == null) {
            return;
        }
        isiNama.setText(awal.getNama());
        pilihKategori.setSelectedItem(awal.getKategori());
        isiUkuran.setText(awal.getUkuran());
        pilihKondisi.setSelectedItem(awal.getKondisi());
        isiHarga.setText(String.valueOf(awal.getHarga()));
        isiStok.setText(String.valueOf(awal.getStok()));
        isiDeskripsi.setText(awal.getDeskripsi());
        fotoLama = awal.getFoto();
        if (awal.punyaFoto()) {
            namaFoto.setText("Foto saat ini (pilih lagi untuk mengganti)");
        }
    }

    private void pilihBerkasFoto() {
        JFileChooser pemilih = new JFileChooser();
        pemilih.setDialogTitle("Pilih foto barang");
        pemilih.setFileFilter(new FileNameExtensionFilter("Gambar (jpg, png, gif)", "jpg", "jpeg", "png", "gif"));
        if (pemilih.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            fotoBaru = pemilih.getSelectedFile();
            namaFoto.setText(fotoBaru.getName());
            tampilkanPratinjau();
        }
    }

    private void tampilkanPratinjau() {
        if (fotoBaru != null) {
            pratinjau.setIcon(PemuatFoto.dariBerkas(fotoBaru, 160, 160));
        } else {
            pratinjau.setIcon(PemuatFoto.BAWAAN.ikon(fotoLama, 160, 160));
        }
    }

    private void prosesSimpan() {
        try {
            // foto disalin paling akhir, setelah isian lolos pemeriksaan, agar tidak ada salinan yatim
            Produk p = kontrol.bentukProduk(isiNama.getText(), (String) pilihKategori.getSelectedItem(),
                    isiUkuran.getText(), pilihKondisi.getSelectedItem().toString(), isiHarga.getText(),
                    isiStok.getText(), isiDeskripsi.getText(), fotoLama, awal);
            kontrol.periksaProduk(p);
            if (fotoBaru != null) {
                String nama = PenyimpanFoto.bawaan().salin(fotoBaru);
                p = kontrol.bentukProduk(isiNama.getText(), (String) pilihKategori.getSelectedItem(),
                        isiUkuran.getText(), pilihKondisi.getSelectedItem().toString(), isiHarga.getText(),
                        isiStok.getText(), isiDeskripsi.getText(), nama, awal);
            }
            kontrol.simpanProduk(p);
            tersimpan = true;
            dispose();
        } catch (IllegalArgumentException | DataTidakValidException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Isian belum benar", JOptionPane.WARNING_MESSAGE);
        } catch (KesalahanBasisDataException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Basis data", JOptionPane.ERROR_MESSAGE);
        }
    }
}

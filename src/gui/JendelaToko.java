package gui;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import model.Pengguna;

/** Jendela utama setelah login. Tab yang tampil bergantung pada peran: pembeli atau penjual. */
public class JendelaToko extends JFrame {
    private final KontrolToko kontrol;
    private final JTabbedPane tab = new JTabbedPane();

    public JendelaToko(KontrolToko kontrol, String keteranganSumber) {
        super("Thriftin, jual beli barang thrift");
        this.kontrol = kontrol;
        Pengguna p = kontrol.getAktif();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 600);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Tampilan.LATAR);

        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setBackground(Tampilan.UTAMA);
        kepala.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel judul = new JLabel("Thriftin");
        judul.setFont(Tampilan.JUDUL);
        judul.setForeground(java.awt.Color.WHITE);
        JLabel sapa = new JLabel("Halo, " + p.getNama() + " (" + p.getPeran().getLabel() + ")");
        sapa.setForeground(java.awt.Color.WHITE);
        JButton keluar = new JButton("Keluar");
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        kanan.setOpaque(false);
        kanan.add(sapa);
        kanan.add(keluar);
        kepala.add(judul, BorderLayout.WEST);
        kepala.add(kanan, BorderLayout.EAST);
        add(kepala, BorderLayout.NORTH);

        if (p.adalahPenjual()) {
            tab.addTab("Barang saya", new PanelProdukSaya(kontrol));
            tab.addTab("Pesanan masuk", new PanelPesananMasuk(kontrol));
        } else {
            tab.addTab("Katalog", new PanelKatalog(kontrol));
            tab.addTab("Keranjang", new PanelKeranjang(kontrol));
            tab.addTab("Pesanan saya", new PanelRiwayat(kontrol));
        }
        add(tab, BorderLayout.CENTER);

        JLabel status = new JLabel("  " + keteranganSumber);
        status.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(status, BorderLayout.SOUTH);

        // setiap kali tab dibuka, isinya dimuat ulang agar selalu mutakhir
        tab.addChangeListener(e -> segarkanTabAktif());
        keluar.addActionListener(e -> {
            kontrol.keluar();
            dispose();
            new JendelaLogin(kontrol, keteranganSumber).setVisible(true);
        });
        segarkanTabAktif();
    }

    private void segarkanTabAktif() {
        Component c = tab.getSelectedComponent();
        if (c instanceof Segarkan s) {
            s.segarkan();
        }
    }
}

package gui;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import eksepsi.KesalahanBasisDataException;
import eksepsi.LoginGagalException;

/** Jendela pertama yang tampil: login atau pendaftaran. */
public class JendelaLogin extends JFrame {
    private final KontrolToko kontrol;
    private final String keteranganSumber;
    private final JTextField isiUsername = new JTextField(16);
    private final JPasswordField isiSandi = new JPasswordField(16);

    public JendelaLogin(KontrolToko kontrol, String keteranganSumber) {
        super("Thriftin, masuk");
        this.kontrol = kontrol;
        this.keteranganSumber = keteranganSumber;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(Tampilan.LATAR);

        JLabel judul = new JLabel("Thriftin", JLabel.CENTER);
        judul.setFont(Tampilan.JUDUL.deriveFont(30f));
        judul.setForeground(Tampilan.UTAMA);
        JLabel semboyan = new JLabel("Pakaian bekas pilihan, harga bersahabat", JLabel.CENTER);

        JPanel atas = new JPanel(new GridLayout(2, 1));
        atas.setOpaque(false);
        atas.setBorder(BorderFactory.createEmptyBorder(18, 16, 6, 16));
        atas.add(judul);
        atas.add(semboyan);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(8, 24, 8, 24));
        form.add(new JLabel("Nama pengguna"));
        form.add(isiUsername);
        form.add(new JLabel("Sandi"));
        form.add(isiSandi);

        JButton masuk = Tampilan.tombolUtama("Masuk");
        JButton daftar = new JButton("Daftar akun baru");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        tombol.setOpaque(false);
        tombol.add(masuk);
        tombol.add(daftar);

        JLabel petunjuk = new JLabel("<html><center>" + keteranganSumber
                + "<br>Akun contoh: budi (pembeli) atau lala_thrift (penjual), sandi 123456</center></html>",
                JLabel.CENTER);
        petunjuk.setBorder(BorderFactory.createEmptyBorder(4, 12, 12, 12));

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setOpaque(false);
        tengah.add(form, BorderLayout.CENTER);
        tengah.add(tombol, BorderLayout.SOUTH);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        add(petunjuk, BorderLayout.SOUTH);
        pack();
        setSize(Math.max(getWidth(), 460), getHeight());
        setLocationRelativeTo(null);

        masuk.addActionListener(e -> proses());
        daftar.addActionListener(e -> bukaDaftar());
        getRootPane().setDefaultButton(masuk);
    }

    private void proses() {
        try {
            kontrol.masuk(isiUsername.getText(), new String(isiSandi.getPassword()));
            dispose();
            new JendelaToko(kontrol, keteranganSumber).setVisible(true);
        } catch (LoginGagalException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal masuk", JOptionPane.WARNING_MESSAGE);
        } catch (KesalahanBasisDataException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Basis data", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void bukaDaftar() {
        DialogDaftar dialog = new DialogDaftar(this, kontrol);
        dialog.setVisible(true);
        if (dialog.getUsernameBaru() != null) {
            isiUsername.setText(dialog.getUsernameBaru());
            isiSandi.setText("");
            isiSandi.requestFocus();
        }
    }
}

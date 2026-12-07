package gui;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import model.Peran;

/** Form pendaftaran akun baru, sebagai pembeli atau penjual. */
class DialogDaftar extends JDialog {
    private final KontrolToko kontrol;
    private final JTextField isiNama = new JTextField(18);
    private final JTextField isiUsername = new JTextField(18);
    private final JPasswordField isiSandi = new JPasswordField(18);
    private final JComboBox<Peran> pilihPeran = new JComboBox<>(Peran.values());
    private String usernameBaru;

    DialogDaftar(Window pemilik, KontrolToko kontrol) {
        super(pemilik, "Daftar akun baru", ModalityType.APPLICATION_MODAL);
        this.kontrol = kontrol;

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        form.add(new JLabel("Nama lengkap"));
        form.add(isiNama);
        form.add(new JLabel("Nama pengguna"));
        form.add(isiUsername);
        form.add(new JLabel("Sandi (min. 6 karakter)"));
        form.add(isiSandi);
        form.add(new JLabel("Daftar sebagai"));
        form.add(pilihPeran);

        JButton daftar = Tampilan.tombolUtama("Daftar");
        JButton batal = new JButton("Batal");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.add(batal);
        tombol.add(daftar);
        add(form, BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(pemilik);

        daftar.addActionListener(e -> proses());
        batal.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(daftar);
    }

    /** @return username yang baru didaftarkan, atau null bila dibatalkan */
    String getUsernameBaru() {
        return usernameBaru;
    }

    private void proses() {
        try {
            kontrol.daftar(isiUsername.getText(), isiNama.getText(), new String(isiSandi.getPassword()),
                    (Peran) pilihPeran.getSelectedItem());
            usernameBaru = isiUsername.getText().trim();
            JOptionPane.showMessageDialog(this, "Akun berhasil dibuat. Silakan masuk.");
            dispose();
        } catch (DataTidakValidException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Isian belum benar", JOptionPane.WARNING_MESSAGE);
        } catch (KesalahanBasisDataException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Basis data", JOptionPane.ERROR_MESSAGE);
        }
    }
}

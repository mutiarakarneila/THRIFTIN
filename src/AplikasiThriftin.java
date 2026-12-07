// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.
import basisdata.DAOFactory;
import basisdata.KoneksiDB;
import eksepsi.ThriftinException;
import gui.JendelaLogin;
import gui.KontrolToko;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import layanan.DataContoh;

/**
 * Titik masuk aplikasi Thriftin. Bila MySQL dapat dihubungi, data diambil dari sana.
 * Bila tidak, aplikasi memakai data contoh di memori supaya tetap bisa dicoba. Mode memori
 * tidak menyimpan apa pun setelah aplikasi ditutup, dan keterangannya selalu tampil di jendela.
 */
public class AplikasiThriftin {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Tema bawaan sistem tidak dapat dipakai");
        }

        DAOFactory.Kumpulan dao;
        String keterangan;
        if (KoneksiDB.getInstance().ujiKoneksi()) {
            dao = DAOFactory.buat(DAOFactory.Sumber.MYSQL);
            keterangan = "Terhubung ke MySQL (basis data thriftin)";
        } else {
            dao = DAOFactory.buat(DAOFactory.Sumber.MEMORI);
            try {
                DataContoh.isi(dao);
            } catch (ThriftinException e) {
                System.err.println("Data contoh gagal dimuat: " + e.getMessage());
            }
            keterangan = "MySQL tidak tersambung: memakai data contoh di memori (tidak tersimpan)";
        }

        KontrolToko kontrol = new KontrolToko(dao);
        String teks = keterangan;
        SwingUtilities.invokeLater(() -> new JendelaLogin(kontrol, teks).setVisible(true));
    }
}

package basisdata;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Pola Singleton: seluruh aplikasi memakai satu objek koneksi ke MySQL.
 * Konstruktor private mencegah kelas lain membuat koneksi sendiri, sehingga
 * pengaturan alamat basis data hanya ada di satu tempat.
 */
public class KoneksiDB {

    private static KoneksiDB instance;

    private String url = "jdbc:mysql://localhost:3306/thriftin?serverTimezone=Asia/Jakarta";
    private String pengguna = "root";
    private String sandi = "";
    private Connection koneksi;

    private KoneksiDB() { }

    public static synchronized KoneksiDB getInstance() {
        if (instance == null) {
            instance = new KoneksiDB();
        }
        return instance;
    }

    /** Mengganti alamat, pengguna, dan sandi basis data. Koneksi lama dilepas. */
    public void atur(String url, String pengguna, String sandi) {
        this.url = url;
        this.pengguna = pengguna;
        this.sandi = sandi;
        this.koneksi = null;
    }

    /**
     * Mengembalikan koneksi yang sedang terbuka, atau membuat yang baru bila belum ada
     * atau sudah tertutup.
     */
    public synchronized Connection getKoneksi() throws SQLException {
        if (koneksi == null || koneksi.isClosed()) {
            koneksi = DriverManager.getConnection(url, pengguna, sandi);
        }
        return koneksi;
    }

    /** Menguji apakah MySQL dapat dihubungi. Tidak melempar eksepsi, hanya mengembalikan true atau false. */
    public boolean ujiKoneksi() {
        try {
            return getKoneksi() != null && !getKoneksi().isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}

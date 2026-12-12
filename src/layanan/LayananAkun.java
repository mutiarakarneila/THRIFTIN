package layanan;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import basisdata.PenggunaDAO;
import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import eksepsi.LoginGagalException;
import model.Pengguna;
import model.Peran;

/** Pendaftaran dan login. Sandi disimpan sebagai hash SHA-256, bukan teks asli. */
public class LayananAkun {
    public static final int SANDI_MINIMAL = 6;
    public static final int USERNAME_MINIMAL = 4;

    private final PenggunaDAO penggunaDAO;

    public LayananAkun(PenggunaDAO penggunaDAO) {
        this.penggunaDAO = penggunaDAO;
    }

    /**
     * Mengubah sandi menjadi 64 karakter heksadesimal huruf kecil (SHA-256).
     * Sandi yang sama selalu menghasilkan hash yang sama, jadi login cukup membandingkan hash.
     */
    public static String hash(String sandi) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hasil = md.digest(sandi.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hasil) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia di JDK ini", e);
        }
    }

    /**
     * Mendaftarkan akun baru.
     *
     * Username minimal 4 karakter tanpa spasi dan tidak boleh sudah dipakai (huruf besar
     * dan kecil dianggap sama). Sandi minimal 6 karakter.
     *
     * @throws DataTidakValidException bila ada isian yang melanggar aturan di atas
     */
    public Pengguna daftar(String username, String nama, String sandi, Peran peran)
            throws DataTidakValidException, KesalahanBasisDataException {
        String user = username == null ? "" : username.trim();
        if (user.length() < USERNAME_MINIMAL || user.contains(" ")) {
            throw new DataTidakValidException("Nama pengguna",
                    "Nama pengguna minimal " + USERNAME_MINIMAL + " karakter dan tanpa spasi.");
        }
        if (nama == null || nama.isBlank()) {
            throw new DataTidakValidException("Nama", "Nama lengkap tidak boleh kosong.");
        }
        if (sandi == null || sandi.length() < SANDI_MINIMAL) {
            throw new DataTidakValidException("Sandi",
                    "Sandi minimal " + SANDI_MINIMAL + " karakter.");
        }
        if (penggunaDAO.cariUsername(user) != null) {
            throw new DataTidakValidException("Nama pengguna",
                    "Nama pengguna \"" + user + "\" sudah dipakai.");
        }
        Pengguna baru = new Pengguna(0, user, nama.trim(), peran, hash(sandi));
        penggunaDAO.simpan(baru);
        return baru;
    }

    /**
     * Memeriksa login.
     *
     * @throws LoginGagalException bila username tidak ada atau sandi salah. Pesannya sama untuk
     *         keduanya agar orang lain tidak bisa menebak username mana yang terdaftar.
     */
    public Pengguna masuk(String username, String sandi)
            throws LoginGagalException, KesalahanBasisDataException {
        if (username == null || sandi == null) {
            throw new LoginGagalException();
        }
        Pengguna p = penggunaDAO.cariUsername(username.trim());
        if (p == null || !p.getHashSandi().equals(hash(sandi))) {
            throw new LoginGagalException();
        }
        return p;
    }
}

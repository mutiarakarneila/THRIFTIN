package eksepsi;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

/** Dilempar ketika nama pengguna tidak ditemukan atau sandi salah. Pesannya sengaja tidak membedakan keduanya. */
public class LoginGagalException extends ThriftinException {
    private static final long serialVersionUID = 1L;

    public LoginGagalException() {
        super("Nama pengguna atau sandi salah.");
    }
}

package eksepsi;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

/** Dilempar DAO ketika perintah SQL gagal. Membawa penyebab aslinya (SQLException). */
public class KesalahanBasisDataException extends ThriftinException {
    private static final long serialVersionUID = 1L;

    public KesalahanBasisDataException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}

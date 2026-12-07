package eksepsi;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

/**
 * Induk semua eksepsi buatan sendiri pada Thriftin. Bersifat checked, sehingga pemanggil
 * dipaksa menangani kegagalan yang memang bisa terjadi (stok habis, login salah, data salah).
 */
public class ThriftinException extends Exception {
    private static final long serialVersionUID = 1L;

    public ThriftinException(String pesan) {
        super(pesan);
    }

    public ThriftinException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}

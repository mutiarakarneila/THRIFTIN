package eksepsi;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

/** Dilempar ketika isian pengguna tidak memenuhi aturan, misalnya harga nol atau sandi terlalu pendek. */
public class DataTidakValidException extends ThriftinException {
    private static final long serialVersionUID = 1L;
    private final String namaIsian;

    public DataTidakValidException(String namaIsian, String pesan) {
        super(pesan);
        this.namaIsian = namaIsian;
    }

    public String getNamaIsian() {
        return namaIsian;
    }
}

package layanan;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import eksepsi.DataTidakValidException;

/**
 * Menyalin foto barang ke folder foto/ milik aplikasi. Yang disimpan di basis data hanya nama
 * berkas hasil salinan, bukan lokasi aslinya, supaya foto tetap ada walau berkas asli dipindah.
 */
public class PenyimpanFoto {
    public static final long UKURAN_MAKS = 5L * 1024 * 1024;
    private static final List<String> EKSTENSI = List.of("jpg", "jpeg", "png", "gif");

    private final File folder;

    public PenyimpanFoto(File folder) {
        this.folder = folder;
    }

    /** Folder bawaan: foto/ di direktori tempat aplikasi dijalankan. */
    public static PenyimpanFoto bawaan() {
        return new PenyimpanFoto(new File("foto"));
    }

    /**
     * Menyalin berkas gambar dan mengembalikan nama berkas barunya.
     *
     * @throws DataTidakValidException bila berkas tidak ada, bukan jpg/png/gif, atau lebih dari 5 MB
     */
    public String salin(File sumber) throws DataTidakValidException {
        if (sumber == null || !sumber.isFile()) {
            throw new DataTidakValidException("foto", "Berkas foto tidak ditemukan.");
        }
        String ekstensi = ekstensiDari(sumber.getName());
        if (!EKSTENSI.contains(ekstensi)) {
            throw new DataTidakValidException("foto", "Foto harus berformat JPG, PNG, atau GIF.");
        }
        if (sumber.length() > UKURAN_MAKS) {
            throw new DataTidakValidException("foto", "Ukuran foto maksimal 5 MB.");
        }
        String nama = UUID.randomUUID() + "." + ekstensi;
        try {
            Files.createDirectories(folder.toPath());
            Files.copy(sumber.toPath(), new File(folder, nama).toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new DataTidakValidException("foto", "Foto gagal disalin: " + e.getMessage());
        }
        return nama;
    }

    /** Berkas foto berdasarkan nama yang tersimpan, atau null bila nama kosong atau berkasnya hilang. */
    public File berkas(String nama) {
        if (nama == null || nama.isEmpty()) {
            return null;
        }
        File f = new File(folder, nama);
        return f.isFile() ? f : null;
    }

    private static String ekstensiDari(String namaBerkas) {
        int titik = namaBerkas.lastIndexOf('.');
        return titik < 0 ? "" : namaBerkas.substring(titik + 1).toLowerCase(Locale.ROOT);
    }
}

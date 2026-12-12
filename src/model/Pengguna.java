package model;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

/**
 * Akun yang bisa masuk ke Thriftin. Sandi tidak pernah disimpan sebagai teks asli,
 * hanya hash SHA-256-nya (lihat LayananAkun.hash).
 */
public class Pengguna {
    private int id;
    private final String username;
    private final String nama;
    private final Peran peran;
    private final String hashSandi;

    public Pengguna(int id, String username, String nama, Peran peran, String hashSandi) {
        this.id = id;
        this.username = username;
        this.nama = nama;
        this.peran = peran;
        this.hashSandi = hashSandi;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public String getNama() {
        return nama;
    }

    public Peran getPeran() {
        return peran;
    }

    public String getHashSandi() {
        return hashSandi;
    }

    public boolean adalahPenjual() {
        return peran == Peran.PENJUAL;
    }
}

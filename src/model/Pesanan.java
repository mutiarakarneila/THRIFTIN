package model;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pesanan yang sudah dibayar. Total = subtotal barang + biaya tambahan dari metode pembayaran
 * + ongkos kirim. Kurir dipilih pembeli saat checkout; penjual hanya mengisi nomor resi.
 */
public class Pesanan {
    private int id;
    private final int idPembeli;
    private final int idPenjual;
    private final String penerima;
    private final String alamat;
    private final LocalDateTime tanggal;
    private final String namaMetode;
    private final long biayaTambahan;
    private final int beratGram;
    private final long ongkir;
    private StatusPesanan status;
    private final String kurir;
    private String noResi;
    private final List<DetailPesanan> detail = new ArrayList<>();

    /** Pesanan baru: statusnya DIPROSES dan belum ada nomor resi. */
    public Pesanan(int id, int idPembeli, int idPenjual, String penerima, String alamat,
                   LocalDateTime tanggal, String namaMetode, long biayaTambahan,
                   String kurir, int beratGram, long ongkir) {
        this(id, idPembeli, idPenjual, penerima, alamat, tanggal, namaMetode, biayaTambahan,
                kurir, beratGram, ongkir, StatusPesanan.DIPROSES, "");
    }

    /** Dipakai saat membaca pesanan yang sudah ada dari penyimpanan. */
    public Pesanan(int id, int idPembeli, int idPenjual, String penerima, String alamat,
                   LocalDateTime tanggal, String namaMetode, long biayaTambahan,
                   String kurir, int beratGram, long ongkir, StatusPesanan status, String noResi) {
        this.id = id;
        this.idPembeli = idPembeli;
        this.idPenjual = idPenjual;
        this.penerima = penerima;
        this.alamat = alamat;
        this.tanggal = tanggal;
        this.namaMetode = namaMetode;
        this.biayaTambahan = biayaTambahan;
        this.beratGram = beratGram;
        this.ongkir = ongkir;
        this.status = status;
        this.kurir = kurir == null ? "" : kurir;
        this.noResi = noResi == null ? "" : noResi;
    }

    /**
     * Penjual menyerahkan pesanan ke kurir pilihan pembeli. Hanya pesanan berstatus DIPROSES
     * yang bisa dikirim.
     *
     * @throws IllegalStateException bila pesanan sudah dikirim atau selesai
     */
    public void kirim(String noResi) {
        if (status != StatusPesanan.DIPROSES) {
            throw new IllegalStateException("Pesanan ini sudah " + status.getLabel().toLowerCase() + ".");
        }
        this.noResi = noResi;
        this.status = StatusPesanan.DIKIRIM;
    }

    /**
     * Pembeli menerima barang. Hanya pesanan berstatus DIKIRIM yang bisa diselesaikan.
     *
     * @throws IllegalStateException bila pesanan belum dikirim atau sudah selesai
     */
    public void terima() {
        if (status != StatusPesanan.DIKIRIM) {
            throw new IllegalStateException(status == StatusPesanan.DIPROSES
                    ? "Pesanan ini belum dikirim penjual." : "Pesanan ini sudah selesai.");
        }
        this.status = StatusPesanan.SELESAI;
    }

    public void tambahDetail(DetailPesanan d) {
        detail.add(d);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdPembeli() {
        return idPembeli;
    }

    public int getIdPenjual() {
        return idPenjual;
    }

    public String getPenerima() {
        return penerima;
    }

    public String getAlamat() {
        return alamat;
    }

    public StatusPesanan getStatus() {
        return status;
    }

    public String getKurir() {
        return kurir;
    }

    public String getNoResi() {
        return noResi;
    }

    /** Perkiraan berat paket dalam gram, dasar perhitungan ongkos kirim. */
    public int getBeratGram() {
        return beratGram;
    }

    public long getOngkir() {
        return ongkir;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public String getNamaMetode() {
        return namaMetode;
    }

    public long getBiayaTambahan() {
        return biayaTambahan;
    }

    public List<DetailPesanan> getDetail() {
        return Collections.unmodifiableList(detail);
    }

    public long subtotal() {
        long total = 0;
        for (DetailPesanan d : detail) {
            total += d.subtotal();
        }
        return total;
    }

    public long total() {
        return subtotal() + biayaTambahan + ongkir;
    }

    public int jumlahBarang() {
        int total = 0;
        for (DetailPesanan d : detail) {
            total += d.getJumlah();
        }
        return total;
    }
}

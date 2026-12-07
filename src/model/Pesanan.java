package model;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Pesanan yang sudah dibayar. Total = subtotal barang + biaya tambahan dari metode pembayaran. */
public class Pesanan {
    private int id;
    private final int idPembeli;
    private final LocalDateTime tanggal;
    private final String namaMetode;
    private final long biayaTambahan;
    private final List<DetailPesanan> detail = new ArrayList<>();

    public Pesanan(int id, int idPembeli, LocalDateTime tanggal, String namaMetode,
                   long biayaTambahan) {
        this.id = id;
        this.idPembeli = idPembeli;
        this.tanggal = tanggal;
        this.namaMetode = namaMetode;
        this.biayaTambahan = biayaTambahan;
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
        return subtotal() + biayaTambahan;
    }

    public int jumlahBarang() {
        int total = 0;
        for (DetailPesanan d : detail) {
            total += d.getJumlah();
        }
        return total;
    }
}

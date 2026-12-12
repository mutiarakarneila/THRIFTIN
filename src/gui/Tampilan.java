package gui;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import java.awt.Color;
import java.awt.Font;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.JButton;

/** Pengaturan tampilan yang dipakai bersama: warna, huruf, dan format rupiah. */
final class Tampilan {
    static final Color UTAMA = new Color(0x2F5D50);
    static final Color UTAMA_GELAP = new Color(0x1F3F36);
    static final Color LATAR = new Color(0xF6F3EC);
    static final Color AKSEN = new Color(0xC8553D);
    static final Font JUDUL = new Font("SansSerif", Font.BOLD, 22);
    static final Font BIASA = new Font("SansSerif", Font.PLAIN, 13);
    static final Font TEBAL = new Font("SansSerif", Font.BOLD, 13);

    private static final NumberFormat RUPIAH = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"));

    private Tampilan() { }

    /** Contoh: 185000 menjadi "Rp185.000". */
    static String rupiah(long nilai) {
        return "Rp" + RUPIAH.format(nilai);
    }

    /** Mengatur tabel produk agar kolom foto muat: baris lebih tinggi dan kolom pertama dipersempit. */
    static void aturTabelProduk(javax.swing.JTable tabel) {
        tabel.setRowHeight(ModelTabelProduk.UKURAN_KECIL + 8);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(ModelTabelProduk.UKURAN_KECIL + 16);
        tabel.getColumnModel().getColumn(0).setMaxWidth(ModelTabelProduk.UKURAN_KECIL + 24);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(260);
    }

    static JButton tombolUtama(String teks) {
        JButton b = new JButton(teks);
        b.setBackground(UTAMA);
        b.setForeground(Color.WHITE);
        b.setFont(TEBAL);
        b.setFocusPainted(false);
        return b;
    }
}

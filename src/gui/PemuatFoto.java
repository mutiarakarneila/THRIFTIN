package gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import layanan.PenyimpanFoto;

/** Memuat foto barang menjadi ikon dengan ukuran tertentu (terjaga rasio), dengan gambar pengganti bila belum ada. */
class PemuatFoto {
    /** Satu pemuat bersama untuk seluruh tampilan, memakai folder foto/ bawaan. */
    static final PemuatFoto BAWAAN = new PemuatFoto(PenyimpanFoto.bawaan());

    private final PenyimpanFoto penyimpan;
    private final Map<String, javax.swing.Icon> simpanan = new HashMap<>();

    PemuatFoto(PenyimpanFoto penyimpan) {
        this.penyimpan = penyimpan;
    }

    /** Ikon muat dalam kotak lebar x tinggi. nama kosong atau berkas hilang menghasilkan gambar pengganti. */
    javax.swing.Icon ikon(String nama, int lebar, int tinggi) {
        String kunci = nama + "|" + lebar + "x" + tinggi;
        javax.swing.Icon ada = simpanan.get(kunci);
        if (ada != null) {
            return ada;
        }
        javax.swing.Icon baru = buat(nama, lebar, tinggi);
        simpanan.put(kunci, baru);
        return baru;
    }

    /** Ikon dari berkas sembarang, dipakai untuk pratinjau sebelum foto disalin. */
    static javax.swing.Icon dariBerkas(File berkas, int lebar, int tinggi) {
        BufferedImage gambar = baca(berkas);
        return gambar == null ? new ImageIcon(pengganti(lebar, tinggi)) : skalaIkon(gambar, lebar, tinggi);
    }

    private javax.swing.Icon buat(String nama, int lebar, int tinggi) {
        File berkas = penyimpan.berkas(nama);
        BufferedImage gambar = berkas == null ? null : baca(berkas);
        return gambar == null ? new ImageIcon(pengganti(lebar, tinggi)) : skalaIkon(gambar, lebar, tinggi);
    }

    private static BufferedImage baca(File berkas) {
        try {
            return ImageIO.read(berkas);
        } catch (IOException e) {
            return null;
        }
    }

    /** Faktor skala layar (mis. 1.25 / 1.5 / 2 pada Windows dengan pembesaran tampilan). */
    private static double faktorLayar() {
        try {
            return java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice().getDefaultConfiguration()
                    .getDefaultTransform().getScaleX();
        } catch (Exception e) {
            return 1.0;
        }
    }

    /**
     * Mengecilkan gambar dengan mutu tinggi: dibuat sebesar piksel fisik layar (lebar x faktor),
     * dikecilkan bertahap (maks. separuh tiap langkah) dengan interpolasi bikubik, lalu dibungkus
     * ikon yang ukuran logisnya tetap lebar x tinggi supaya tidak diperbesar ulang oleh Swing.
     */
    private static javax.swing.Icon skalaIkon(BufferedImage asal, int lebar, int tinggi) {
        double f = Math.max(1.0, faktorLayar());
        int pl = (int) Math.round(lebar * f);
        int pt = (int) Math.round(tinggi * f);
        double rasio = Math.min((double) pl / asal.getWidth(), (double) pt / asal.getHeight());
        int w = Math.max(1, (int) Math.round(asal.getWidth() * rasio));
        int h = Math.max(1, (int) Math.round(asal.getHeight() * rasio));
        BufferedImage kecil = turunBertahap(asal, w, h);
        BufferedImage kanvas = new BufferedImage(pl, pt, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = kanvas.createGraphics();
        g.drawImage(kecil, (pl - w) / 2, (pt - h) / 2, null);
        g.dispose();
        return new javax.swing.Icon() {
            @Override public void paintIcon(java.awt.Component c, java.awt.Graphics gr, int x, int y) {
                Graphics2D g2 = (Graphics2D) gr.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g2.drawImage(kanvas, x, y, lebar, tinggi, null);
                g2.dispose();
            }
            @Override public int getIconWidth() { return lebar; }
            @Override public int getIconHeight() { return tinggi; }
        };
    }

    private static BufferedImage turunBertahap(BufferedImage asal, int w, int h) {
        BufferedImage hasil = asal;
        int cw = asal.getWidth();
        int ch = asal.getHeight();
        while (cw > w || ch > h) {
            cw = Math.max(w, cw / 2);
            ch = Math.max(h, ch / 2);
            BufferedImage langkah = new BufferedImage(cw, ch, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = langkah.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(hasil, 0, 0, cw, ch, null);
            g.dispose();
            hasil = langkah;
        }
        return hasil;
    }

    private static BufferedImage pengganti(int lebar, int tinggi) {
        BufferedImage hasil = new BufferedImage(lebar, tinggi, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = hasil.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(0xE6E1D6));
        g.fillRect(0, 0, lebar, tinggi);
        g.setColor(new Color(0x8A8577));
        g.setFont(new Font("SansSerif", Font.PLAIN, Math.max(9, Math.min(13, lebar / 8))));
        FontMetrics fm = g.getFontMetrics();
        String teks = "Tanpa foto";
        g.drawString(teks, (lebar - fm.stringWidth(teks)) / 2, (tinggi + fm.getAscent()) / 2 - 2);
        g.dispose();
        return hasil;
    }
}
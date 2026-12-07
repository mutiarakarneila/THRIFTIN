package model;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

/** Peran pengguna. Pembeli berbelanja, penjual mengelola barang dagangannya. */
public enum Peran {
    PEMBELI("Pembeli"),
    PENJUAL("Penjual");

    private final String label;

    Peran(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}

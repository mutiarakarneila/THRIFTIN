package layanan;
// Atribusi AI: kelas ini dibuat dengan bantuan AI generatif (Claude) untuk proyek mandiri Thriftin.

import basisdata.DAOFactory;
import eksepsi.ThriftinException;
import model.KondisiBarang;
import model.Pengguna;
import model.Peran;
import model.Produk;

/**
 * Data awal untuk mode cadangan (tanpa MySQL). Isinya sama dengan sql/thriftin.sql,
 * sehingga tampilan aplikasi sama di kedua mode.
 */
public final class DataContoh {

    private DataContoh() { }

    public static void isi(DAOFactory.Kumpulan dao) throws ThriftinException {
        Pengguna penjual = new Pengguna(0, "lala_thrift", "Lala Preloved", Peran.PENJUAL,
                LayananAkun.hash("123456"));
        Pengguna pembeli = new Pengguna(0, "budi", "Budi Santoso", Peran.PEMBELI,
                LayananAkun.hash("123456"));
        dao.pengguna().simpan(penjual);
        dao.pengguna().simpan(pembeli);

        int p = penjual.getId();
        Object[][] data = {
            {"Jaket denim vintage Levis", "Jaket", "L", KondisiBarang.SANGAT_BAIK, 185000L, 1, "Denim tebal, kancing lengkap, warna pudar alami.", "contoh_jaket_denim.jpg"},
            {"Kemeja flanel kotak merah", "Atasan", "M", KondisiBarang.BAIK, 65000L, 1, "Flanel lembut, tanpa sobek.", "contoh_kemeja_flanel.jpg"},
            {"Celana cargo army", "Bawahan", "L", KondisiBarang.BAIK, 90000L, 1, "Saku enam, ukuran pinggang 33.", "contoh_celana_cargo.jpg"},
            {"Kaos band Nirvana 90an", "Atasan", "L", KondisiBarang.CUKUP, 120000L, 1, "Sablon retak halus, kain masih tebal.", "contoh_kaos_nirvana.jpg"},
            {"Sepatu Converse Chuck Taylor", "Sepatu", "42", KondisiBarang.BAIK, 210000L, 1, "Sol masih tebal, tali baru.", "contoh_sepatu_converse.jpg"},
            {"Tas selempang kulit sintetis", "Tas", "All", KondisiBarang.SANGAT_BAIK, 75000L, 1, "Resleting lancar, dua sekat.", "contoh_tas_selempang.jpg"},
            {"Sweater rajut krem", "Atasan", "M", KondisiBarang.BARU_DENGAN_LABEL, 95000L, 2, "Belum pernah dipakai, label masih ada.", "contoh_sweater_rajut.jpg"},
            {"Topi baseball hitam polos", "Aksesori", "All", KondisiBarang.BAIK, 35000L, 3, "Tali belakang bisa diatur.", "contoh_topi_baseball.jpg"},
            {"Rok plisket hijau sage", "Bawahan", "S", KondisiBarang.SANGAT_BAIK, 70000L, 1, "Panjang selutut, karet pinggang.", "contoh_rok_plisket.jpg"},
            {"Jaket bomber olive", "Jaket", "M", KondisiBarang.BAIK, 150000L, 1, "Lapisan dalam oranye, zipper lancar.", "contoh_jaket_bomber.jpg"},
        };
        for (Object[] d : data) {
            dao.produk().simpan(new Produk(0, p, (String) d[0], (String) d[1], (String) d[2],
                    (KondisiBarang) d[3], (Long) d[4], (Integer) d[5], (String) d[6], (String) d[7]));
        }
    }
}

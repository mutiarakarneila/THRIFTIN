# Thriftin - Jual Beli Barang Thrift

## Nama dan ringkasan

Thriftin adalah aplikasi desktop Java untuk jual beli pakaian dan barang bekas (thrift) secara lokal. Penjual memasang barang dagangannya lengkap dengan ukuran, kondisi, dan harga. Pembeli mencari barang, memasukkannya ke keranjang, memilih metode pembayaran, lalu menyelesaikan pesanan. Aplikasi ini dibuat untuk proyek mandiri mata kuliah Praktik Pemrograman Berorientasi Objek II (PLMKK308), Prodi D-4 TRPL, Politeknik Negeri Medan, kategori Sistem Informasi.

## Masalah yang diselesaikan

Penjual barang thrift kecil biasanya berjualan lewat chat atau unggahan media sosial. Stok dicatat manual, satu barang bisa terjual dua kali karena pembeli memesan bersamaan, dan pembeli sulit membandingkan harga serta kondisi barang karena informasinya tersebar di banyak unggahan. Thriftin memusatkan semuanya: katalog yang dapat dicari dan disaring, stok yang berkurang otomatis saat dibayar, dan riwayat pesanan yang tersimpan di basis data.

## Teknologi yang dipakai

- Java 17 atau lebih baru
- Swing untuk antarmuka (JFrame, JTabbedPane, JTable, JDialog)
- MySQL (lewat XAMPP) dan JDBC dengan MySQL Connector/J
- JUnit 4 dan Hamcrest untuk pengujian
- Apache NetBeans (proyek Ant) dan Git/GitHub
- Design pattern: Strategy (metode pembayaran), Singleton (KoneksiDB), Factory Method (DAOFactory), DAO (akses basis data), dan arsitektur MVC

## Cara memasang

1. Pasang JDK 17 atau lebih baru dan XAMPP, lalu jalankan modul MySQL.
2. Buka phpMyAdmin (http://localhost/phpmyadmin), pilih tab SQL atau Import, lalu jalankan berkas `sql/thriftin.sql`. Skrip ini membuat basis data `thriftin`, empat tabel, dua akun contoh, dan sepuluh barang contoh.
3. Pastikan pengaturan koneksi pada `src/basisdata/KoneksiDB.java` sesuai: `jdbc:mysql://localhost:3306/thriftin`, pengguna `root`, tanpa kata sandi (bawaan XAMPP).
4. Pustaka penghubung MySQL sudah disertakan di folder `lib/` (`mysql-connector-j-26.10.0.jar`).

Bila MySQL tidak menyala, aplikasi tetap bisa dicoba dengan data contoh di memori. Keterangan mode yang dipakai selalu tampil di jendela, dan data mode ini tidak tersimpan setelah aplikasi ditutup.

## Cara menjalankan

Lewat berkas JAR (unduh dari halaman Releases; `Thriftin.jar` dan folder `lib` harus berada di folder yang sama, MySQL harus sedang berjalan):

```
java -jar Thriftin.jar
```

Lewat IDE: buka folder proyek di NetBeans, klik kanan proyek, lalu pilih Run. Kelas utamanya `AplikasiThriftin`.

Akun contoh (sandi keduanya `123456`):

| Peran | Nama pengguna |
|---|---|
| Pembeli | budi |
| Penjual | lala_thrift |

Foto barang: penjual bisa memilih foto (JPG, PNG, atau GIF, maksimal 5 MB) saat menambah atau mengubah barang. Foto disalin ke folder `foto/` di tempat aplikasi dijalankan, sedangkan basis data hanya menyimpan nama berkasnya. Jika pindah komputer, bawa folder `foto/` bersama aplikasi.

Menjalankan pengujian: klik kanan proyek di NetBeans, lalu pilih Test.

## Dokumentasi lain

- `docs/erd_thriftin.png`: ERD empat tabel.
- `docs/class_diagram_1_domain.png` dan `docs/class_diagram_2_arsitektur.png`: class diagram yang dibuat dari kelas hasil kompilasi.
- `sql/thriftin.sql`: skrip basis data.
